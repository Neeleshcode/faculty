import { z } from 'zod';

const emptyObj = z.object({}).optional();

export const idParamSchema = z.object({
  params: z.object({ id: z.string().min(1) }),
  body: emptyObj,
  query: emptyObj
});

export const createFacultySchema = z.object({
  body: z.object({
    fullName: z.string().min(2),
    email: z.string().email(),
    password: z.string().min(8),
    departmentId: z.string().optional()
  }),
  params: emptyObj,
  query: emptyObj
});

export const updateFacultySchema = z.object({
  body: z.object({
    fullName: z.string().min(2).optional(),
    departmentId: z.string().optional()
  }),
  params: z.object({ id: z.string().min(1) }),
  query: emptyObj
});

export const departmentSchema = z.object({
  body: z.object({
    name: z.string().min(2),
    code: z.string().min(2)
  }),
  params: emptyObj,
  query: emptyObj
});

export const leaveTypeSchema = z.object({
  body: z.object({
    name: z.string().min(2),
    maxDays: z.number().int().positive()
  }),
  params: emptyObj,
  query: emptyObj
});

export const updateDepartmentSchema = z.object({
  body: z.object({
    name: z.string().min(2).optional(),
    code: z.string().min(2).optional()
  }),
  params: z.object({ id: z.string().min(1) }),
  query: emptyObj
});

export const updateLeaveTypeSchema = z.object({
  body: z.object({
    name: z.string().min(2).optional(),
    maxDays: z.number().int().positive().optional()
  }),
  params: z.object({ id: z.string().min(1) }),
  query: emptyObj
});
