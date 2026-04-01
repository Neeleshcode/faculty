import mongoose from 'mongoose';

const leaveTypeSchema = new mongoose.Schema(
  {
    name: { type: String, required: true, unique: true, trim: true },
    maxDays: { type: Number, required: true, min: 1 }
  },
  { timestamps: true }
);

export const LeaveTypeModel = mongoose.model('LeaveType', leaveTypeSchema);
