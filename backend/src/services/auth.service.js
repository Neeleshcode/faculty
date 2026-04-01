import bcrypt from 'bcryptjs';
import crypto from 'node:crypto';
import { StatusCodes } from 'http-status-codes';
import { ApiError } from '../utils/apiError.js';
import { UserModel } from '../models/user.model.js';
import { signJwt } from '../utils/jwt.js';
import { env } from '../utils/env.js';
import { RefreshTokenModel } from '../models/refreshToken.model.js';
import { generateRefreshToken, hashToken } from '../utils/refreshToken.js';

const issueTokens = async (user) => {
  const accessToken = signJwt({ sub: user.id, role: user.role });
  const refreshToken = generateRefreshToken();
  const tokenHash = hashToken(refreshToken);
  const expiresAt = new Date(Date.now() + env.refreshTokenExpiresDays * 24 * 60 * 60 * 1000);
  await RefreshTokenModel.create({ userId: user._id, tokenHash, expiresAt });
  return { accessToken, refreshToken };
};

export const signup = async (payload) => {
  const exists = await UserModel.findOne({ email: payload.email });
  if (exists) throw new ApiError(StatusCodes.CONFLICT, 'Email already in use');

  const passwordHash = await bcrypt.hash(payload.password, 10);
  const user = await UserModel.create({
    fullName: payload.fullName,
    email: payload.email,
    passwordHash,
    role: payload.role || 'FACULTY',
    departmentId: payload.departmentId
  });
  const tokens = await issueTokens(user);
  return {
    user,
    ...tokens
  };
};

export const login = async ({ email, password }) => {
  const user = await UserModel.findOne({ email });
  if (!user) throw new ApiError(StatusCodes.UNAUTHORIZED, 'Invalid credentials');
  const ok = await bcrypt.compare(password, user.passwordHash);
  if (!ok) throw new ApiError(StatusCodes.UNAUTHORIZED, 'Invalid credentials');
  const tokens = await issueTokens(user);
  return { user, ...tokens };
};

export const refresh = async ({ refreshToken }) => {
  const tokenHash = hashToken(refreshToken);
  const tokenDoc = await RefreshTokenModel.findOne({ tokenHash });
  if (!tokenDoc || tokenDoc.revokedAt || tokenDoc.expiresAt <= new Date()) {
    throw new ApiError(StatusCodes.UNAUTHORIZED, 'Invalid refresh token');
  }

  const user = await UserModel.findById(tokenDoc.userId);
  if (!user) throw new ApiError(StatusCodes.UNAUTHORIZED, 'Invalid refresh token');

  const newRefreshToken = generateRefreshToken();
  const newHash = hashToken(newRefreshToken);
  const expiresAt = new Date(Date.now() + env.refreshTokenExpiresDays * 24 * 60 * 60 * 1000);
  await RefreshTokenModel.create({ userId: user._id, tokenHash: newHash, expiresAt });

  tokenDoc.revokedAt = new Date();
  tokenDoc.replacedByTokenHash = newHash;
  await tokenDoc.save();

  return { user, accessToken: signJwt({ sub: user.id, role: user.role }), refreshToken: newRefreshToken };
};

export const logout = async ({ refreshToken }) => {
  const tokenHash = hashToken(refreshToken);
  await RefreshTokenModel.updateOne({ tokenHash }, { $set: { revokedAt: new Date() } });
  return { success: true };
};

export const forgotPassword = async ({ email }) => {
  const user = await UserModel.findOne({ email });
  if (!user) return { success: true };
  const token = crypto.randomBytes(24).toString('hex');
  user.resetPasswordToken = token;
  user.resetPasswordExpiresAt = new Date(Date.now() + env.resetTokenExpiresMinutes * 60 * 1000);
  await user.save();
  return { success: true, resetToken: token };
};

export const resetPassword = async ({ token, newPassword }) => {
  const user = await UserModel.findOne({
    resetPasswordToken: token,
    resetPasswordExpiresAt: { $gt: new Date() }
  });
  if (!user) throw new ApiError(StatusCodes.BAD_REQUEST, 'Invalid or expired token');
  user.passwordHash = await bcrypt.hash(newPassword, 10);
  user.resetPasswordToken = undefined;
  user.resetPasswordExpiresAt = undefined;
  await user.save();
  return { success: true };
};
