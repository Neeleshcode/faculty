import { z } from 'zod';

const emptyObj = z.object({}).optional();

export const applyLeaveSchema = z.object({
  body: z.object({
    leaveTypeId: z.string().min(1),
    reason: z.string().min(5),
    fromDate: z.string().datetime(),
    toDate: z.string().datetime()
  }),
  query: emptyObj,
  params: emptyObj
});

export const decisionSchema = z.object({
  body: z.object({ remark: z.string().max(500).optional() }),
  query: emptyObj,
  params: z.object({ id: z.string().min(1) })
});
