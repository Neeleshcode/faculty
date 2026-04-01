package com.facultyms.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facultyms.data.repository.LeaveRepository
import com.facultyms.domain.model.LeaveRequest
import com.facultyms.utils.UiMessageBus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LeaveUiState(
  val loading: Boolean = false,
  val actionLoading: Boolean = false,
  val leaves: List<LeaveRequest> = emptyList(),
  val error: String? = null,
  val page: Int = 1,
  val hasNext: Boolean = true
)

@HiltViewModel
class LeaveViewModel @Inject constructor(private val repo: LeaveRepository) : ViewModel() {
  private val _state = MutableStateFlow(LeaveUiState())
  val state: StateFlow<LeaveUiState> = _state.asStateFlow()

  fun loadMyLeaves(refresh: Boolean = true) = load(isMy = true, refresh = refresh)
  fun loadAllLeaves(refresh: Boolean = true) = load(isMy = false, refresh = refresh)
  fun loadMoreMyLeaves() = load(isMy = true, refresh = false)
  fun loadMoreAllLeaves() = load(isMy = false, refresh = false)

  private fun load(isMy: Boolean, refresh: Boolean) = viewModelScope.launch {
    val nextPage = if (refresh) 1 else _state.value.page + 1
    if (!refresh && !_state.value.hasNext) return@launch
    runCatching {
      _state.value = _state.value.copy(loading = true, error = null)
      if (isMy) repo.myLeaves(nextPage, 20) else repo.allLeaves(nextPage, 20)
    }.onSuccess {
      val merged = if (refresh) it else _state.value.leaves + it
      _state.value = _state.value.copy(
        loading = false,
        leaves = merged,
        page = nextPage,
        hasNext = it.isNotEmpty(),
        error = null
      )
    }.onFailure {
      _state.value = _state.value.copy(loading = false, error = it.message ?: "Unable to load")
    }
  }

  fun apply(leaveTypeId: String, reason: String, fromDate: String, toDate: String) = viewModelScope.launch {
    _state.value = _state.value.copy(actionLoading = true)
    runCatching { repo.applyLeave(leaveTypeId, reason, fromDate, toDate) }
      .onSuccess { UiMessageBus.show("Leave request submitted") }
      .onFailure {
        _state.value = _state.value.copy(error = it.message ?: "Apply failed")
        UiMessageBus.show(it.message ?: "Apply failed")
      }
    loadMyLeaves(refresh = true)
    _state.value = _state.value.copy(actionLoading = false)
  }

  fun hodDecision(id: String, approve: Boolean, remark: String) = viewModelScope.launch {
    _state.value = _state.value.copy(actionLoading = true)
    runCatching { if (approve) repo.approveAsHod(id, remark) else repo.rejectAsHod(id, remark) }
      .onSuccess { UiMessageBus.show(if (approve) "Approved by HOD" else "Rejected by HOD") }
      .onFailure { UiMessageBus.show(it.message ?: "Decision failed") }
    loadAllLeaves(refresh = true)
    _state.value = _state.value.copy(actionLoading = false)
  }

  fun deanDecision(id: String, approve: Boolean, remark: String) = viewModelScope.launch {
    _state.value = _state.value.copy(actionLoading = true)
    runCatching { if (approve) repo.approveAsDean(id, remark) else repo.rejectAsDean(id, remark) }
      .onSuccess { UiMessageBus.show(if (approve) "Final approval completed" else "Rejected by Dean") }
      .onFailure { UiMessageBus.show(it.message ?: "Decision failed") }
    loadAllLeaves(refresh = true)
    _state.value = _state.value.copy(actionLoading = false)
  }
}
