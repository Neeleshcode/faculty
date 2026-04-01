import { Router } from 'express';
import * as leaveController from '../controllers/leave.controller.js';
import { authMiddleware, roleMiddleware } from '../middlewares/auth.middleware.js';
import { validate } from '../middlewares/validate.middleware.js';
import { applyLeaveSchema, decisionSchema } from '../validators/leave.validator.js';

const router = Router();

router.use(authMiddleware);
router.post('/apply', roleMiddleware('FACULTY'), validate(applyLeaveSchema), leaveController.applyLeave);
router.get('/my', roleMiddleware('FACULTY'), leaveController.myLeaves);
router.get('/all', roleMiddleware('ADMIN', 'HOD', 'DEAN'), leaveController.allLeaves);
router.put('/:id/hod-approve', roleMiddleware('HOD'), validate(decisionSchema), leaveController.hodApprove);
router.put('/:id/hod-reject', roleMiddleware('HOD'), validate(decisionSchema), leaveController.hodReject);
router.put('/:id/dean-approve', roleMiddleware('DEAN'), validate(decisionSchema), leaveController.deanApprove);
router.put('/:id/dean-reject', roleMiddleware('DEAN'), validate(decisionSchema), leaveController.deanReject);

export { router as leaveRouter };
