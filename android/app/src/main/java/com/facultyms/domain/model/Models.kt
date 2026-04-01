package com.facultyms.domain.model

data class User(val id: String, val fullName: String, val email: String, val role: String)
data class AuthResult(val user: User, val token: String)
data class LeaveRequest(
  val id: String,
  val reason: String,
  val fromDate: String,
  val toDate: String,
  val status: String,
  val facultyName: String? = null
)
