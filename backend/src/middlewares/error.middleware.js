import { StatusCodes } from 'http-status-codes';
import { ApiError } from '../utils/apiError.js';

export const notFoundHandler = (_req, _res, next) => {
  next(new ApiError(StatusCodes.NOT_FOUND, 'Route not found'));
};

export const errorHandler = (error, _req, res, _next) => {
  const status = error instanceof ApiError ? error.statusCode : StatusCodes.INTERNAL_SERVER_ERROR;
  const message = error instanceof ApiError ? error.message : 'Internal server error';
  res.status(status).json({
    success: false,
    message,
    details: error.details || null
  });
};
