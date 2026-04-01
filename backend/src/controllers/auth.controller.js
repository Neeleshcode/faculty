import * as authService from '../services/auth.service.js';

const sanitize = (user) => ({
  id: user._id,
  fullName: user.fullName,
  email: user.email,
  role: user.role,
  departmentId: user.departmentId
});

export const signup = async (req, res, next) => {
  try {
    const result = await authService.signup(req.validated.body);
    res.status(201).json({
      success: true,
      data: { user: sanitize(result.user), accessToken: result.accessToken, refreshToken: result.refreshToken }
    });
  } catch (e) {
    next(e);
  }
};

export const login = async (req, res, next) => {
  try {
    const result = await authService.login(req.validated.body);
    res.status(200).json({
      success: true,
      data: { user: sanitize(result.user), accessToken: result.accessToken, refreshToken: result.refreshToken }
    });
  } catch (e) {
    next(e);
  }
};

export const refresh = async (req, res, next) => {
  try {
    const result = await authService.refresh(req.validated.body);
    res.status(200).json({
      success: true,
      data: { user: sanitize(result.user), accessToken: result.accessToken, refreshToken: result.refreshToken }
    });
  } catch (e) {
    next(e);
  }
};

export const logout = async (req, res, next) => {
  try {
    const data = await authService.logout(req.validated.body);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const forgotPassword = async (req, res, next) => {
  try {
    const data = await authService.forgotPassword(req.validated.body);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const resetPassword = async (req, res, next) => {
  try {
    const data = await authService.resetPassword(req.validated.body);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};
