import { UserModel } from '../models/user.model.js';
import { DepartmentModel } from '../models/department.model.js';
import { LeaveTypeModel } from '../models/leaveType.model.js';
import bcrypt from 'bcryptjs';

export const listFaculty = () => UserModel.find({ role: 'FACULTY' }).sort({ createdAt: -1 });
export const createFaculty = async (payload) =>
  UserModel.create({
    fullName: payload.fullName,
    email: payload.email,
    passwordHash: await bcrypt.hash(payload.password, 10),
    role: 'FACULTY',
    departmentId: payload.departmentId
  });
export const updateFaculty = (id, payload) => UserModel.findByIdAndUpdate(id, payload, { new: true });
export const deleteFaculty = (id) => UserModel.findByIdAndDelete(id);

export const listDepartments = () => DepartmentModel.find().sort({ createdAt: -1 });
export const createDepartment = (payload) => DepartmentModel.create(payload);
export const updateDepartment = (id, payload) => DepartmentModel.findByIdAndUpdate(id, payload, { new: true });
export const deleteDepartment = (id) => DepartmentModel.findByIdAndDelete(id);

export const listLeaveTypes = () => LeaveTypeModel.find().sort({ createdAt: -1 });
export const createLeaveType = (payload) => LeaveTypeModel.create(payload);
export const updateLeaveType = (id, payload) => LeaveTypeModel.findByIdAndUpdate(id, payload, { new: true });
export const deleteLeaveType = (id) => LeaveTypeModel.findByIdAndDelete(id);
