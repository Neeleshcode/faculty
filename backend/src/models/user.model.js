import mongoose from 'mongoose';

export const ROLES = {
  ADMIN: 'ADMIN',
  FACULTY: 'FACULTY',
  HOD: 'HOD',
  DEAN: 'DEAN'
};

const userSchema = new mongoose.Schema(
  {
    fullName: { type: String, required: true, trim: true },
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    passwordHash: { type: String, required: true },
    role: { type: String, enum: Object.values(ROLES), required: true, default: ROLES.FACULTY },
    departmentId: { type: mongoose.Schema.Types.ObjectId, ref: 'Department' },
    resetPasswordToken: { type: String },
    resetPasswordExpiresAt: { type: Date }
  },
  { timestamps: true }
);

export const UserModel = mongoose.model('User', userSchema);
