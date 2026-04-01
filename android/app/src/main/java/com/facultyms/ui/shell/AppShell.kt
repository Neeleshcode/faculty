package com.facultyms.ui.shell

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.facultyms.ui.screens.AdminScreen
import com.facultyms.ui.screens.DeanScreen
import com.facultyms.ui.screens.FacultyScreen
import com.facultyms.ui.screens.HodScreen
import com.facultyms.viewmodel.AuthViewModel

private enum class Tab(val title: String) { Dashboard("Dashboard"), Profile("Profile") }

@Composable
fun AppShell(role: String, onLoggedOut: () -> Unit, authVm: AuthViewModel = hiltViewModel()) {
  var selected by remember { mutableStateOf(Tab.Dashboard) }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

  val content: @Composable () -> Unit = {
    when (role) {
      "ADMIN" -> AdminScreen()
      "HOD" -> HodScreen()
      "DEAN" -> DeanScreen()
      else -> FacultyScreen()
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      if (role == "ADMIN") {
        Text("Admin")
        Text("Faculty Management")
        Text("Department Management")
        Text("Leave Type Management")
        Text("Applications")
      }
    }
  ) {
    Scaffold(
      bottomBar = {
        NavigationBar {
          NavigationBarItem(
            selected = selected == Tab.Dashboard,
            onClick = { selected = Tab.Dashboard },
            label = { Text("Home") },
            icon = {}
          )
          NavigationBarItem(
            selected = selected == Tab.Profile,
            onClick = { selected = Tab.Profile },
            label = { Text("Profile") },
            icon = {}
          )
        }
      }
    ) { padding ->
      androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
        if (selected == Tab.Profile) {
          androidx.compose.foundation.layout.Column {
            Text("Profile")
            Text("Role: $role")
            Button(onClick = {
              authVm.logout()
              onLoggedOut()
            }) {
              Text("Logout")
            }
          }
        } else {
          content()
        }
      }
    }
  }
}

