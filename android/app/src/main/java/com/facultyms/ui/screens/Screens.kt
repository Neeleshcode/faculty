package com.facultyms.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facultyms.ui.components.AppTextField
import com.facultyms.ui.components.ConfirmDeleteButton
import com.facultyms.ui.components.FullScreenLoading
import com.facultyms.ui.components.LeaveCard
import com.facultyms.ui.components.SectionCard
import com.facultyms.utils.UiMessageBus
import com.facultyms.viewmodel.AdminViewModel
import com.facultyms.viewmodel.AuthViewModel
import com.facultyms.viewmodel.LeaveViewModel

@Composable
fun LoginScreen(onDone: (String) -> Unit, vm: AuthViewModel = hiltViewModel()) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  val state by vm.state.collectAsStateWithLifecycle()
  val snack = remember { SnackbarHostState() }
  LaunchedEffect(state.role) { state.role?.let { onDone(it) } }
  LaunchedEffect(state.error) { state.error?.let { snack.showSnackbar(it) } }
  Scaffold(snackbarHost = { SnackbarHost(snack) }) { p ->
    Column(Modifier.fillMaxSize().padding(p).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      AppTextField(email, { email = it }, "Email")
      AppTextField(password, { password = it }, "Password")
      Button(
        onClick = {
          if (email.isBlank() || password.isBlank()) UiMessageBus.show("Email and password are required")
          else vm.login(email, password)
        },
        enabled = !state.loading,
        modifier = Modifier.fillMaxWidth()
      ) { Text("Login") }
      if (state.loading) FullScreenLoading()
    }
  }
}

@Composable
fun SignupScreen(onDone: () -> Unit, vm: AuthViewModel = hiltViewModel()) {
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    AppTextField(name, { name = it }, "Full Name")
    AppTextField(email, { email = it }, "Email")
    AppTextField(password, { password = it }, "Password")
    Button(
      onClick = {
        if (name.isBlank() || email.isBlank() || password.length < 8) UiMessageBus.show("Enter valid signup details")
        else {
          vm.signup(name, email, password)
          onDone()
        }
      },
      modifier = Modifier.fillMaxWidth()
    ) { Text("Create account") }
  }
}

@Composable
fun ForgotPasswordScreen(vm: AuthViewModel = hiltViewModel()) {
  var email by remember { mutableStateOf("") }
  Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    AppTextField(email, { email = it }, "Email")
    Button(onClick = { if (email.isBlank()) UiMessageBus.show("Email is required") else vm.forgotPassword(email) }, modifier = Modifier.fillMaxWidth()) {
      Text("Send reset link")
    }
  }
}

@Composable
fun ResetPasswordScreen(vm: AuthViewModel = hiltViewModel()) {
  var token by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }
  Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    AppTextField(token, { token = it }, "Reset token")
    AppTextField(newPassword, { newPassword = it }, "New password")
    Button(
      onClick = {
        if (token.isBlank() || newPassword.length < 8) UiMessageBus.show("Token and strong password are required")
        else vm.resetPassword(token, newPassword)
      },
      modifier = Modifier.fillMaxWidth()
    ) { Text("Reset password") }
  }
}

@Composable
fun FacultyScreen(vm: LeaveViewModel = hiltViewModel()) {
  val state by vm.state.collectAsStateWithLifecycle()
  val snack = remember { SnackbarHostState() }
  var reason by remember { mutableStateOf("") }
  LaunchedEffect(Unit) { vm.loadMyLeaves(refresh = true) }
  LaunchedEffect(Unit) {
    UiMessageBus.messages.collect { snack.showSnackbar(it) }
  }
  Scaffold(snackbarHost = { SnackbarHost(snack) }) { p ->
    val pull = rememberPullRefreshState(refreshing = state.loading, onRefresh = { vm.loadMyLeaves(refresh = true) })
    Box(Modifier.fillMaxSize().padding(p).pullRefresh(pull)) {
      Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Apply Leave")
        AppTextField(reason, { reason = it }, "Reason")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              if (reason.length < 5) UiMessageBus.show("Reason must be at least 5 characters")
              else vm.apply("DEFAULT", reason, "2026-01-01T00:00:00Z", "2026-01-02T00:00:00Z")
            },
            enabled = !state.actionLoading
          ) { Text("Apply") }
        }
        if (state.loading && state.leaves.isEmpty()) FullScreenLoading()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(state.leaves) { LeaveCard(it) }
          item {
            if (state.hasNext) Button(onClick = { vm.loadMoreMyLeaves() }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) { Text("Load more") }
          }
        }
      }
      PullRefreshIndicator(state.loading, pull, Modifier.padding(16.dp))
    }
  }
}

@Composable
fun HodScreen(vm: LeaveViewModel = hiltViewModel()) {
  val state by vm.state.collectAsStateWithLifecycle()
  val snack = remember { SnackbarHostState() }
  LaunchedEffect(Unit) { vm.loadAllLeaves(refresh = true) }
  LaunchedEffect(Unit) {
    UiMessageBus.messages.collect { snack.showSnackbar(it) }
  }
  Scaffold(snackbarHost = { SnackbarHost(snack) }) { p ->
    val pull = rememberPullRefreshState(refreshing = state.loading, onRefresh = { vm.loadAllLeaves(refresh = true) })
    Box(Modifier.fillMaxSize().padding(p).pullRefresh(pull)) {
      LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(state.leaves.filter { it.status == "PENDING_HOD" }) {
          LeaveCard(
            it,
            onApprove = { if (!state.actionLoading) vm.hodDecision(it.id, true, "Approved") },
            onReject = { if (!state.actionLoading) vm.hodDecision(it.id, false, "Rejected") }
          )
        }
        item {
          if (state.hasNext) Button(onClick = { vm.loadMoreAllLeaves() }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) { Text("Load more") }
        }
      }
      PullRefreshIndicator(state.loading, pull, Modifier.padding(16.dp))
    }
  }
}

@Composable
fun DeanScreen(vm: LeaveViewModel = hiltViewModel()) {
  val state by vm.state.collectAsStateWithLifecycle()
  val snack = remember { SnackbarHostState() }
  LaunchedEffect(Unit) { vm.loadAllLeaves(refresh = true) }
  LaunchedEffect(Unit) {
    UiMessageBus.messages.collect { snack.showSnackbar(it) }
  }
  Scaffold(snackbarHost = { SnackbarHost(snack) }) { p ->
    val pull = rememberPullRefreshState(refreshing = state.loading, onRefresh = { vm.loadAllLeaves(refresh = true) })
    Box(Modifier.fillMaxSize().padding(p).pullRefresh(pull)) {
      LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(state.leaves.filter { it.status == "PENDING_DEAN" }) {
          LeaveCard(
            it,
            onApprove = { if (!state.actionLoading) vm.deanDecision(it.id, true, "Approved") },
            onReject = { if (!state.actionLoading) vm.deanDecision(it.id, false, "Rejected") }
          )
        }
        item {
          if (state.hasNext) Button(onClick = { vm.loadMoreAllLeaves() }, enabled = !state.loading, modifier = Modifier.fillMaxWidth()) { Text("Load more") }
        }
      }
      PullRefreshIndicator(state.loading, pull, Modifier.padding(16.dp))
    }
  }
}

@Composable
fun AdminScreen(vm: AdminViewModel = hiltViewModel()) {
  val state by vm.state.collectAsStateWithLifecycle()
  val snack = remember { SnackbarHostState() }
  var facultyName by remember { mutableStateOf("") }
  var facultyEmail by remember { mutableStateOf("") }
  var facultyPassword by remember { mutableStateOf("") }
  var facultyEditId by remember { mutableStateOf("") }
  var facultyEditName by remember { mutableStateOf("") }
  var facultyEditDept by remember { mutableStateOf("") }
  var deptName by remember { mutableStateOf("") }
  var deptCode by remember { mutableStateOf("") }
  var deptEditId by remember { mutableStateOf("") }
  var deptEditName by remember { mutableStateOf("") }
  var deptEditCode by remember { mutableStateOf("") }
  var leaveTypeName by remember { mutableStateOf("") }
  var leaveTypeDays by remember { mutableStateOf("1") }
  var leaveTypeEditId by remember { mutableStateOf("") }
  var leaveTypeEditName by remember { mutableStateOf("") }
  var leaveTypeEditDays by remember { mutableStateOf("1") }

  LaunchedEffect(Unit) { vm.refreshAll() }
  LaunchedEffect(Unit) {
    UiMessageBus.messages.collect { snack.showSnackbar(it) }
  }
  Scaffold(snackbarHost = { SnackbarHost(snack) }) { p ->
  val pull = rememberPullRefreshState(refreshing = state.loading, onRefresh = { vm.refreshAll() })
  Box(Modifier.fillMaxSize().padding(p).pullRefresh(pull)) {
  Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(onClick = { vm.refreshAll() }) { Text("Refresh") }
    }
    if (state.loading) FullScreenLoading()
    state.error?.let { Text(it) }

    SectionCard("Faculty Management") {
        AppTextField(facultyName, { facultyName = it }, "Name")
        AppTextField(facultyEmail, { facultyEmail = it }, "Email")
        AppTextField(facultyPassword, { facultyPassword = it }, "Password")
        Button(
          onClick = {
            if (facultyName.isBlank() || facultyEmail.isBlank() || facultyPassword.length < 8) UiMessageBus.show("Enter valid faculty details")
            else vm.addFaculty(facultyName, facultyEmail, facultyPassword, null)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) { Text("Add Faculty") }
        AppTextField(facultyEditId, { facultyEditId = it }, "Faculty ID to edit")
        AppTextField(facultyEditName, { facultyEditName = it }, "Updated name")
        AppTextField(facultyEditDept, { facultyEditDept = it }, "Updated departmentId (optional)")
        Button(
          onClick = {
            if (facultyEditId.isBlank()) UiMessageBus.show("Faculty ID is required")
            else vm.editFaculty(facultyEditId, facultyEditName, facultyEditDept)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) { Text("Update Faculty") }
        state.faculty.forEach {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${it.fullName} (${it.email})")
            ConfirmDeleteButton(enabled = !state.submitting, onConfirm = { vm.removeFaculty(it._id) })
          }
        }
    }

    SectionCard("Department Management") {
        AppTextField(deptName, { deptName = it }, "Department name")
        AppTextField(deptCode, { deptCode = it }, "Code")
        Button(
          onClick = {
            if (deptName.isBlank() || deptCode.isBlank()) UiMessageBus.show("Department name and code are required")
            else vm.addDepartment(deptName, deptCode)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) { Text("Add Department") }
        AppTextField(deptEditId, { deptEditId = it }, "Department ID to edit")
        AppTextField(deptEditName, { deptEditName = it }, "Updated department name")
        AppTextField(deptEditCode, { deptEditCode = it }, "Updated code")
        Button(
          onClick = {
            if (deptEditId.isBlank() || deptEditName.isBlank() || deptEditCode.isBlank()) UiMessageBus.show("Edit fields cannot be empty")
            else vm.editDepartment(deptEditId, deptEditName, deptEditCode)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) { Text("Update Department") }
        state.departments.forEach {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${it.name} (${it.code})")
            ConfirmDeleteButton(enabled = !state.submitting, onConfirm = { vm.removeDepartment(it._id) })
          }
        }
    }

    SectionCard("Leave Type Management") {
        AppTextField(leaveTypeName, { leaveTypeName = it }, "Leave type")
        AppTextField(leaveTypeDays, { leaveTypeDays = it }, "Max days")
        Button(
          onClick = {
            val days = leaveTypeDays.toIntOrNull()
            if (leaveTypeName.isBlank() || days == null || days <= 0) UiMessageBus.show("Enter valid leave type and max days")
            else vm.addLeaveType(leaveTypeName, days)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Add Leave Type")
        }
        AppTextField(leaveTypeEditId, { leaveTypeEditId = it }, "Leave type ID to edit")
        AppTextField(leaveTypeEditName, { leaveTypeEditName = it }, "Updated leave type")
        AppTextField(leaveTypeEditDays, { leaveTypeEditDays = it }, "Updated max days")
        Button(
          onClick = {
            val days = leaveTypeEditDays.toIntOrNull()
            if (leaveTypeEditId.isBlank() || leaveTypeEditName.isBlank() || days == null || days <= 0) UiMessageBus.show("Enter valid edit leave type details")
            else vm.editLeaveType(leaveTypeEditId, leaveTypeEditName, days)
          },
          enabled = !state.submitting,
          modifier = Modifier.fillMaxWidth()
        ) { Text("Update Leave Type") }
        state.leaveTypes.forEach {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${it.name} (${it.maxDays}d)")
            ConfirmDeleteButton(enabled = !state.submitting, onConfirm = { vm.removeLeaveType(it._id) })
          }
        }
    }
  }
  PullRefreshIndicator(state.loading, pull, Modifier.padding(16.dp))
  }
  }
}
