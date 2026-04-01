import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import morgan from 'morgan';
import { router } from './routes/index.js';
import { errorHandler, notFoundHandler } from './middlewares/error.middleware.js';
import { rateLimitMiddleware, requestContextMiddleware } from './middlewares/request.middleware.js';

export const app = express();

app.use(helmet());
app.use(requestContextMiddleware);
app.use(rateLimitMiddleware);
app.use(
  cors({
    origin: '*',
    credentials: false
  })
);
app.use(express.json({ limit: '1mb' }));
app.use(morgan('dev'));

app.get('/health', (_req, res) => {
  res.status(200).json({ success: true, message: 'OK' });
});

app.use('/api', router);
app.use(notFoundHandler);
app.use(errorHandler);
