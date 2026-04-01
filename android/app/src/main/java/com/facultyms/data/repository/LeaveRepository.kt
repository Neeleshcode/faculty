package com.facultyms.data.repository

import com.facultyms.data.remote.ApiService
import com.facultyms.data.remote.ApplyLeaveReq
import com.facultyms.domain.model.LeaveRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeaveRepository @Inject constructor(private val api: ApiService) {
  suspend fun applyLeave(leaveTypeId: String, reason: String, fromDate: String, toDate: String) {
    api.applyLeave(ApplyLeaveReq(leaveTypeId, reason, fromDate, toDate))
  }

  suspend fun myLeaves(page: Int, limit: Int): List<LeaveRequest> =
    (api.myLeaves(page, limit).data?.items ?: emptyList()).map {
      LeaveRequest(it._id, it.reason, it.fromDate, it.toDate, it.status, it.facultyId?.fullName)
    }

  suspend fun allLeaves(page: Int, limit: Int): List<LeaveRequest> =
    (api.allLeaves(page, limit).data?.items ?: emptyList()).map {
      LeaveRequest(it._id, it.reason, it.fromDate, it.toDate, it.status, it.facultyId?.fullName)
    }

  suspend fun approveAsHod(id: String, remark: String) { api.hodApprove(id, mapOf("remark" to remark)) }
  suspend fun rejectAsHod(id: String, remark: String) { api.hodReject(id, mapOf("remark" to remark)) }
  suspend fun approveAsDean(id: String, remark: String) { api.deanApprove(id, mapOf("remark" to remark)) }
  suspend fun rejectAsDean(id: String, remark: String) { api.deanReject(id, mapOf("remark" to remark)) }
}
