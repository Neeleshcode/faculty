import * as leaveService from '../services/leave.service.js';

export const applyLeave = async (req, res, next) => {
  try {
    const data = await leaveService.applyLeave(req.user._id, req.validated.body);
    res.status(201).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const myLeaves = async (req, res, next) => {
  try {
    const data = await leaveService.getMyLeaves(req.user._id, Number(req.query.page || 1), Number(req.query.limit || 10));
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const allLeaves = async (req, res, next) => {
  try {
    const data = await leaveService.getAllLeaves(Number(req.query.page || 1), Number(req.query.limit || 10));
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const hodApprove = async (req, res, next) => {
  try {
    const data = await leaveService.hodApprove(req.params.id, req.user._id, req.validated.body.remark);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const hodReject = async (req, res, next) => {
  try {
    const data = await leaveService.hodReject(req.params.id, req.user._id, req.validated.body.remark);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const deanApprove = async (req, res, next) => {
  try {
    const data = await leaveService.deanApprove(req.params.id, req.user._id, req.validated.body.remark);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};

export const deanReject = async (req, res, next) => {
  try {
    const data = await leaveService.deanReject(req.params.id, req.user._id, req.validated.body.remark);
    res.status(200).json({ success: true, data });
  } catch (e) {
    next(e);
  }
};
