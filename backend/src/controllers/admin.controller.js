import * as adminService from '../services/admin.service.js';

const handler = (fn) => async (req, res, next) => {
  try {
    const data = await fn(req);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const listFaculty = handler(() => adminService.listFaculty());
export const createFaculty = handler((req) => adminService.createFaculty(req.validated.body));
export const updateFaculty = handler((req) => adminService.updateFaculty(req.params.id, req.validated.body));
export const deleteFaculty = handler((req) => adminService.deleteFaculty(req.params.id));

export const listDepartments = handler(() => adminService.listDepartments());
export const createDepartment = handler((req) => adminService.createDepartment(req.validated.body));
export const updateDepartment = handler((req) => adminService.updateDepartment(req.params.id, req.validated.body));
export const deleteDepartment = handler((req) => adminService.deleteDepartment(req.params.id));

export const listLeaveTypes = handler(() => adminService.listLeaveTypes());
export const createLeaveType = handler((req) => adminService.createLeaveType(req.validated.body));
export const updateLeaveType = handler((req) => adminService.updateLeaveType(req.params.id, req.validated.body));
export const deleteLeaveType = handler((req) => adminService.deleteLeaveType(req.params.id));
