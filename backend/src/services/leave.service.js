import { StatusCodes } from 'http-status-codes';
import { LeaveModel, LEAVE_STATUS } from '../models/leave.model.js';
import { ApiError } from '../utils/apiError.js';

export const applyLeave = async (facultyId, payload) => {
  return LeaveModel.create({
    facultyId,
    leaveTypeId: payload.leaveTypeId,
    reason: payload.reason,
    fromDate: payload.fromDate,
    toDate: payload.toDate
  });
};

export const getMyLeaves = async (facultyId, page = 1, limit = 10) => {
  const [items, total] = await Promise.all([
    LeaveModel.find({ facultyId })
    .sort({ createdAt: -1 })
    .skip((page - 1) * limit)
    .limit(limit)
    .populate('leaveTypeId'),
    LeaveModel.countDocuments({ facultyId })
  ]);
  return { items, pagination: { page, limit, total, hasNext: page * limit < total } };
};

export const getAllLeaves = async (page = 1, limit = 10) => {
  const [items, total] = await Promise.all([
    LeaveModel.find({})
    .sort({ createdAt: -1 })
    .skip((page - 1) * limit)
    .limit(limit)
    .populate('facultyId', 'fullName email role')
    .populate('leaveTypeId'),
    LeaveModel.countDocuments({})
  ]);
  return { items, pagination: { page, limit, total, hasNext: page * limit < total } };
};

const loadForDecision = async (id) => {
  const leave = await LeaveModel.findById(id);
  if (!leave) throw new ApiError(StatusCodes.NOT_FOUND, 'Leave not found');
  return leave;
};

export const hodApprove = async (id, hodId, remark) => {
  const leave = await loadForDecision(id);
  if (leave.status !== LEAVE_STATUS.PENDING_HOD) throw new ApiError(StatusCodes.BAD_REQUEST, 'Invalid state');
  leave.hodDecision = { by: hodId, at: new Date(), remark, approved: true };
  leave.status = LEAVE_STATUS.PENDING_DEAN;
  return leave.save();
};

export const hodReject = async (id, hodId, remark) => {
  const leave = await loadForDecision(id);
  if (leave.status !== LEAVE_STATUS.PENDING_HOD) throw new ApiError(StatusCodes.BAD_REQUEST, 'Invalid state');
  leave.hodDecision = { by: hodId, at: new Date(), remark, approved: false };
  leave.status = LEAVE_STATUS.REJECTED;
  return leave.save();
};

export const deanApprove = async (id, deanId, remark) => {
  const leave = await loadForDecision(id);
  if (leave.status !== LEAVE_STATUS.PENDING_DEAN) throw new ApiError(StatusCodes.BAD_REQUEST, 'Invalid state');
  leave.deanDecision = { by: deanId, at: new Date(), remark, approved: true };
  leave.status = LEAVE_STATUS.APPROVED;
  return leave.save();
};

export const deanReject = async (id, deanId, remark) => {
  const leave = await loadForDecision(id);
  if (leave.status !== LEAVE_STATUS.PENDING_DEAN) throw new ApiError(StatusCodes.BAD_REQUEST, 'Invalid state');
  leave.deanDecision = { by: deanId, at: new Date(), remark, approved: false };
  leave.status = LEAVE_STATUS.REJECTED;
  return leave.save();
};
