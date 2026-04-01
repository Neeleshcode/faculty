import { Router } from 'express';
import * as adminController from '../controllers/admin.controller.js';
import { authMiddleware, roleMiddleware } from '../middlewares/auth.middleware.js';
import { validate } from '../middlewares/validate.middleware.js';
import {
  createFacultySchema,
  departmentSchema,
  idParamSchema,
  leaveTypeSchema,
  updateDepartmentSchema,
  updateFacultySchema,
  updateLeaveTypeSchema
} from '../validators/admin.validator.js';

const router = Router();
router.use(authMiddleware, roleMiddleware('ADMIN'));

router.get('/faculty', adminController.listFaculty);
router.post('/faculty', validate(createFacultySchema), adminController.createFaculty);
router.put('/faculty/:id', validate(updateFacultySchema), adminController.updateFaculty);
router.delete('/faculty/:id', validate(idParamSchema), adminController.deleteFaculty);

router.get('/department', adminController.listDepartments);
router.post('/department', validate(departmentSchema), adminController.createDepartment);
router.put('/department/:id', validate(updateDepartmentSchema), adminController.updateDepartment);
router.delete('/department/:id', validate(idParamSchema), adminController.deleteDepartment);

router.get('/leave-types', adminController.listLeaveTypes);
router.post('/leave-types', validate(leaveTypeSchema), adminController.createLeaveType);
router.put('/leave-types/:id', validate(updateLeaveTypeSchema), adminController.updateLeaveType);
router.delete('/leave-types/:id', validate(idParamSchema), adminController.deleteLeaveType);

export { router as adminRouter };
