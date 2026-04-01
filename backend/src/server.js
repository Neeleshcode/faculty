import 'dotenv/config';
import mongoose from 'mongoose';
import { app } from './app.js';
import { env } from './utils/env.js';
import { logger } from './utils/logger.js';

const start = async () => {
  try {
    await mongoose.connect(env.mongoUri);
    logger.info('MongoDB connected');
    app.listen(env.port, () => logger.info(`Server running on port ${env.port}`));
  } catch (error) {
    logger.error('Startup failure', error);
    process.exit(1);
  }
};

start();
