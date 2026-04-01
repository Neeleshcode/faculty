import crypto from 'node:crypto';
import { logger } from '../utils/logger.js';

export const requestContextMiddleware = (req, res, next) => {
  const requestId = crypto.randomUUID();
  req.requestId = requestId;
  res.setHeader('x-request-id', requestId);
  logger.info(`[${requestId}] ${req.method} ${req.originalUrl}`);
  next();
};

const hits = new Map();
const WINDOW_MS = 60 * 1000;
const MAX_REQ_PER_WINDOW = 120;

export const rateLimitMiddleware = (req, res, next) => {
  const ip = req.ip || 'unknown';
  const now = Date.now();
  const slot = hits.get(ip) || { count: 0, start: now };
  if (now - slot.start > WINDOW_MS) {
    slot.count = 1;
    slot.start = now;
  } else {
    slot.count += 1;
  }
  hits.set(ip, slot);
  if (slot.count > MAX_REQ_PER_WINDOW) {
    return res.status(429).json({ success: false, message: 'Too many requests' });
  }
  return next();
};
