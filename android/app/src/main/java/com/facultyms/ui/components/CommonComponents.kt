package com.facultyms.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.facultyms.domain.model.LeaveRequest

@Composable
fun AppTextField(value: String, onValueChange: (String) -> Unit, label: String) {
  OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth())
}

@Composable
fun LeaveCard(item: LeaveRequest, onApprove: (() -> Unit)? = null, onReject: (() -> Unit)? = null) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(item.facultyName ?: "Faculty", style = MaterialTheme.typography.titleMedium)
      Text(item.reason)
      StatusChip(item.status)
      if (onApprove != null && onReject != null) {
        Button(onClick = onApprove, modifier = Modifier.fillMaxWidth()) { Text("Approve") }
        Button(onClick = onReject, modifier = Modifier.fillMaxWidth()) { Text("Reject") }
      }
    }
  }
}

@Composable
fun StatusChip(status: String) {
  val color = when (status) {
    "APPROVED" -> Color(0xFF2E7D32)
    "REJECTED" -> Color(0xFFC62828)
    else -> Color(0xFFEF6C00)
  }
  AssistChip(
    onClick = {},
    label = { Text(status) },
    colors = AssistChipDefaults.assistChipColors(containerColor = color.copy(alpha = 0.15f), labelColor = color)
  )
}

@Composable
fun FullScreenLoading() {
  Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
    CircularProgressIndicator()
  }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium)
      content()
    }
  }
}

@Composable
fun ConfirmDeleteButton(enabled: Boolean = true, onConfirm: () -> Unit) {
  var open by remember { mutableStateOf(false) }
  Button(onClick = { open = true }, enabled = enabled) { Text("Delete") }
  if (open) {
    AlertDialog(
      onDismissRequest = { open = false },
      confirmButton = {
        Button(onClick = {
          open = false
          onConfirm()
        }) { Text("Confirm") }
      },
      dismissButton = { Button(onClick = { open = false }) { Text("Cancel") } },
      title = { Text("Delete item?") },
      text = { Text("This action cannot be undone.") }
    )
  }
}
