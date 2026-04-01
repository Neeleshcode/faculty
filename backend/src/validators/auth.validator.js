import { z } from 'zod';

export const signupSchema = z.object({
  body: z.object({
    fullName: z.string().min(2),
    email: z.string().email(),
    password: z.string().min(8),
    role: z.enum(['ADMIN', 'FACULTY', 'HOD', 'DEAN']).optional(),
    departmentId: z.string().optional()
  }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});

export const loginSchema = z.object({
  body: z.object({ email: z.string().email(), password: z.string().min(8) }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});

export const forgotPasswordSchema = z.object({
  body: z.object({ email: z.string().email() }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});

export const resetPasswordSchema = z.object({
  body: z.object({ token: z.string().min(8), newPassword: z.string().min(8) }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});

export const refreshSchema = z.object({
  body: z.object({ refreshToken: z.string().min(20) }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});

export const logoutSchema = z.object({
  body: z.object({ refreshToken: z.string().min(20) }),
  query: z.object({}).optional(),
  params: z.object({}).optional()
});
