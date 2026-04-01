import mongoose from 'mongoose';

export const LEAVE_STATUS = {
  PENDING_HOD: 'PENDING_HOD',
  PENDING_DEAN: 'PENDING_DEAN',
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED'
};

const leaveSchema = new mongoose.Schema(
  {
    facultyId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    leaveTypeId: { type: mongoose.Schema.Types.ObjectId, ref: 'LeaveType', required: true },
    reason: { type: String, required: true, trim: true },
    fromDate: { type: Date, required: true },
    toDate: { type: Date, required: true },
    status: { type: String, enum: Object.values(LEAVE_STATUS), default: LEAVE_STATUS.PENDING_HOD },
    hodDecision: {
      by: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },
      at: Date,
      remark: String,
      approved: Boolean
    },
    deanDecision: {
      by: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },
      at: Date,
      remark: String,
      approved: Boolean
    }
  },
  { timestamps: true }
);

export const LeaveModel = mongoose.model('Leave', leaveSchema);
