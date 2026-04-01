import { Router } from 'express';
import { authRouter } from './auth.routes.js';
import { leaveRouter } from './leave.routes.js';
import { adminRouter } from './admin.routes.js';

const router = Router();

router.use('/auth', authRouter);
router.use('/leaves', leaveRouter);
router.use('/admin', adminRouter);

export { router };
