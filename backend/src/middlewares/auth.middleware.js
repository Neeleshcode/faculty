import { StatusCodes } from 'http-status-codes';
import { ApiError } from '../utils/apiError.js';
import { verifyJwt } from '../utils/jwt.js';
import { UserModel } from '../models/user.model.js';

export const authMiddleware = async (req, _res, next) => {
  try {
    const header = req.headers.authorization || '';
    const token = header.startsWith('Bearer ') ? header.substring(7) : null;
    if (!token) throw new ApiError(StatusCodes.UNAUTHORIZED, 'Missing access token');

    const payload = verifyJwt(token);
    const user = await UserModel.findById(payload.sub).lean();
    if (!user) throw new ApiError(StatusCodes.UNAUTHORIZED, 'Invalid token user');
    req.user = user;
    next();
  } catch (error) {
    next(new ApiError(StatusCodes.UNAUTHORIZED, 'Unauthorized'));
  }
};

export const roleMiddleware = (...allowedRoles) => (req, _res, next) => {
  if (!req.user || !allowedRoles.includes(req.user.role)) {
    return next(new ApiError(StatusCodes.FORBIDDEN, 'Forbidden'));
  }
  return next();
};
