package com.facultyms.data.remote

data class ApiResponse<T>(val success: Boolean, val data: T?, val message: String? = null)
data class LoginReq(val email: String, val password: String)
data class SignupReq(val fullName: String, val email: String, val password: String, val role: String = "FACULTY")
data class ForgotReq(val email: String)
data class ResetReq(val token: String, val newPassword: String)
data class RefreshReq(val refreshToken: String)
data class LogoutReq(val refreshToken: String)
data class UserDto(val id: String, val fullName: String, val email: String, val role: String)
data class AuthData(val user: UserDto, val accessToken: String, val refreshToken: String)
data class ApplyLeaveReq(val leaveTypeId: String, val reason: String, val fromDate: String, val toDate: String)
data class PaginationDto(val page: Int, val limit: Int, val total: Int, val hasNext: Boolean)
data class LeaveListData(val items: List<LeaveDto>, val pagination: PaginationDto)
data class LeaveDto(
  val _id: String,
  val reason: String,
  val fromDate: String,
  val toDate: String,
  val status: String,
  val facultyId: FacultyInfo? = null
)
data class FacultyInfo(val fullName: String? = null)
data class FacultyDto(val _id: String, val fullName: String, val email: String, val departmentId: String? = null)
data class FacultyCreateReq(val fullName: String, val email: String, val password: String, val departmentId: String? = null)
data class FacultyUpdateReq(val fullName: String? = null, val departmentId: String? = null)
data class DepartmentDto(val _id: String, val name: String, val code: String)
data class DepartmentReq(val name: String, val code: String)
data class LeaveTypeDto(val _id: String, val name: String, val maxDays: Int)
data class LeaveTypeReq(val name: String, val maxDays: Int)
