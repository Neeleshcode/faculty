package com.facultyms.data.repository

import com.facultyms.data.remote.ApiService
import com.facultyms.data.remote.DepartmentDto
import com.facultyms.data.remote.DepartmentReq
import com.facultyms.data.remote.FacultyCreateReq
import com.facultyms.data.remote.FacultyDto
import com.facultyms.data.remote.FacultyUpdateReq
import com.facultyms.data.remote.LeaveTypeDto
import com.facultyms.data.remote.LeaveTypeReq
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepository @Inject constructor(private val api: ApiService) {
  suspend fun listFaculty(): List<FacultyDto> = api.listFaculty().data ?: emptyList()
  suspend fun createFaculty(fullName: String, email: String, password: String, departmentId: String?) =
    api.createFaculty(FacultyCreateReq(fullName, email, password, departmentId))
  suspend fun deleteFaculty(id: String) = api.deleteFaculty(id)
  suspend fun updateFaculty(id: String, fullName: String?, departmentId: String?) =
    api.updateFaculty(id, FacultyUpdateReq(fullName = fullName, departmentId = departmentId))

  suspend fun listDepartments(): List<DepartmentDto> = api.listDepartments().data ?: emptyList()
  suspend fun createDepartment(name: String, code: String) = api.createDepartment(DepartmentReq(name, code))
  suspend fun deleteDepartment(id: String) = api.deleteDepartment(id)
  suspend fun updateDepartment(id: String, name: String, code: String) = api.updateDepartment(id, DepartmentReq(name, code))

  suspend fun listLeaveTypes(): List<LeaveTypeDto> = api.listLeaveTypes().data ?: emptyList()
  suspend fun createLeaveType(name: String, maxDays: Int) = api.createLeaveType(LeaveTypeReq(name, maxDays))
  suspend fun deleteLeaveType(id: String) = api.deleteLeaveType(id)
  suspend fun updateLeaveType(id: String, name: String, maxDays: Int) = api.updateLeaveType(id, LeaveTypeReq(name, maxDays))
}

