package com.facultyms.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.data.remote.DepartmentDto
import com.facultyms.data.remote.FacultyDto
import com.facultyms.data.remote.LeaveTypeDto
import com.facultyms.data.repository.AdminRepository
import com.facultyms.utils.UiMessageBus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminUiState(
  val loading: Boolean = false,
  val submitting: Boolean = false,
  val error: String? = null,
  val faculty: List<FacultyDto> = emptyList(),
  val departments: List<DepartmentDto> = emptyList(),
  val leaveTypes: List<LeaveTypeDto> = emptyList()
)

@HiltViewModel
class AdminViewModel @Inject constructor(private val repo: AdminRepository) : ViewModel() {
  private val _state = MutableStateFlow(AdminUiState())
  val state: StateFlow<AdminUiState> = _state.asStateFlow()

  fun refreshAll() = viewModelScope.launch {
    _state.value = _state.value.copy(loading = true, error = null)
    runCatching {
      Triple(repo.listFaculty(), repo.listDepartments(), repo.listLeaveTypes())
    }.onSuccess {
      _state.value = AdminUiState(faculty = it.first, departments = it.second, leaveTypes = it.third)
    }.onFailure {
      _state.value = _state.value.copy(loading = false, submitting = false, error = it.message ?: "Failed to load admin data")
    }
  }

  fun addFaculty(name: String, email: String, password: String, departmentId: String?) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.createFaculty(name, email, password, departmentId) }
      .onSuccess { UiMessageBus.show("Faculty created"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to create faculty") }
  }
  fun removeFaculty(id: String) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.deleteFaculty(id) }
      .onSuccess { UiMessageBus.show("Faculty deleted"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to delete faculty") }
  }
  fun editFaculty(id: String, name: String?, departmentId: String?) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.updateFaculty(id, name?.ifBlank { null }, departmentId?.ifBlank { null }) }
      .onSuccess { UiMessageBus.show("Faculty updated"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to update faculty") }
  }

  fun addDepartment(name: String, code: String) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.createDepartment(name, code) }
      .onSuccess { UiMessageBus.show("Department created"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to create department") }
  }
  fun editDepartment(id: String, name: String, code: String) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.updateDepartment(id, name, code) }
      .onSuccess { UiMessageBus.show("Department updated"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to update department") }
  }
  fun removeDepartment(id: String) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.deleteDepartment(id) }
      .onSuccess { UiMessageBus.show("Department deleted"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to delete department") }
  }

  fun addLeaveType(name: String, maxDays: Int) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.createLeaveType(name, maxDays) }
      .onSuccess { UiMessageBus.show("Leave type created"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to create leave type") }
  }
  fun editLeaveType(id: String, name: String, maxDays: Int) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.updateLeaveType(id, name, maxDays) }
      .onSuccess { UiMessageBus.show("Leave type updated"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to update leave type") }
  }
  fun removeLeaveType(id: String) = viewModelScope.launch {
    _state.value = _state.value.copy(submitting = true)
    runCatching { repo.deleteLeaveType(id) }
      .onSuccess { UiMessageBus.show("Leave type deleted"); refreshAll() }
      .onFailure { _state.value = _state.value.copy(submitting = false); UiMessageBus.show(it.message ?: "Failed to delete leave type") }
  }
}

