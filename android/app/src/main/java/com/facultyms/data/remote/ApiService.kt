package com.facultyms.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
  @POST("api/auth/login")
  suspend fun login(@Body body: LoginReq): ApiResponse<AuthData>

  @POST("api/auth/signup")
  suspend fun signup(@Body body: SignupReq): ApiResponse<AuthData>

  @POST("api/auth/forgot-password")
  suspend fun forgotPassword(@Body body: ForgotReq): ApiResponse<Map<String, Any>>

  @POST("api/auth/reset-password")
  suspend fun resetPassword(@Body body: ResetReq): ApiResponse<Map<String, Any>>

  @POST("api/auth/refresh")
  suspend fun refresh(@Body body: RefreshReq): ApiResponse<AuthData>

  @POST("api/auth/logout")
  suspend fun logout(@Body body: LogoutReq): ApiResponse<Map<String, Any>>

  @POST("api/leaves/apply")
  suspend fun applyLeave(@Body body: ApplyLeaveReq): ApiResponse<LeaveDto>

  @GET("api/leaves/my")
  suspend fun myLeaves(@Query("page") page: Int, @Query("limit") limit: Int): ApiResponse<LeaveListData>

  @GET("api/leaves/all")
  suspend fun allLeaves(@Query("page") page: Int, @Query("limit") limit: Int): ApiResponse<LeaveListData>

  @PUT("api/leaves/{id}/hod-approve")
  suspend fun hodApprove(@Path("id") id: String, @Body body: Map<String, String>): ApiResponse<LeaveDto>

  @PUT("api/leaves/{id}/hod-reject")
  suspend fun hodReject(@Path("id") id: String, @Body body: Map<String, String>): ApiResponse<LeaveDto>

  @PUT("api/leaves/{id}/dean-approve")
  suspend fun deanApprove(@Path("id") id: String, @Body body: Map<String, String>): ApiResponse<LeaveDto>

  @PUT("api/leaves/{id}/dean-reject")
  suspend fun deanReject(@Path("id") id: String, @Body body: Map<String, String>): ApiResponse<LeaveDto>

  @GET("api/admin/faculty")
  suspend fun listFaculty(): ApiResponse<List<FacultyDto>>

  @POST("api/admin/faculty")
  suspend fun createFaculty(@Body body: FacultyCreateReq): ApiResponse<FacultyDto>

  @DELETE("api/admin/faculty/{id}")
  suspend fun deleteFaculty(@Path("id") id: String): ApiResponse<Map<String, Any>>

  @PUT("api/admin/faculty/{id}")
  suspend fun updateFaculty(@Path("id") id: String, @Body body: FacultyUpdateReq): ApiResponse<FacultyDto>

  @GET("api/admin/department")
  suspend fun listDepartments(): ApiResponse<List<DepartmentDto>>

  @POST("api/admin/department")
  suspend fun createDepartment(@Body body: DepartmentReq): ApiResponse<DepartmentDto>

  @DELETE("api/admin/department/{id}")
  suspend fun deleteDepartment(@Path("id") id: String): ApiResponse<Map<String, Any>>

  @PUT("api/admin/department/{id}")
  suspend fun updateDepartment(@Path("id") id: String, @Body body: DepartmentReq): ApiResponse<DepartmentDto>

  @GET("api/admin/leave-types")
  suspend fun listLeaveTypes(): ApiResponse<List<LeaveTypeDto>>

  @POST("api/admin/leave-types")
  suspend fun createLeaveType(@Body body: LeaveTypeReq): ApiResponse<LeaveTypeDto>

  @DELETE("api/admin/leave-types/{id}")
  suspend fun deleteLeaveType(@Path("id") id: String): ApiResponse<Map<String, Any>>

  @PUT("api/admin/leave-types/{id}")
  suspend fun updateLeaveType(@Path("id") id: String, @Body body: LeaveTypeReq): ApiResponse<LeaveTypeDto>
}
