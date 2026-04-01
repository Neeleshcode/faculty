package com.facultyms.data.repository

import com.facultyms.data.remote.ApiService
import com.facultyms.data.remote.ForgotReq
import com.facultyms.data.remote.LoginReq
import com.facultyms.data.remote.LogoutReq
import com.facultyms.data.remote.RefreshReq
import com.facultyms.data.remote.ResetReq
import com.facultyms.data.remote.SignupReq
import com.facultyms.domain.model.AuthResult
import com.facultyms.domain.model.User
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class AuthRepository @Inject constructor(
  private val api: ApiService,
  private val sessionManager: SessionManager
) {
  suspend fun login(email: String, password: String): AuthResult {
    val response = api.login(LoginReq(email, password))
    val data = requireNotNull(response.data)
    sessionManager.save(data.accessToken, data.refreshToken, data.user.role)
    return AuthResult(User(data.user.id, data.user.fullName, data.user.email, data.user.role), data.accessToken)
  }

  suspend fun signup(fullName: String, email: String, password: String): AuthResult {
    val response = api.signup(SignupReq(fullName, email, password))
    val data = requireNotNull(response.data)
    sessionManager.save(data.accessToken, data.refreshToken, data.user.role)
    return AuthResult(User(data.user.id, data.user.fullName, data.user.email, data.user.role), data.accessToken)
  }

  suspend fun forgotPassword(email: String) { api.forgotPassword(ForgotReq(email)) }
  suspend fun resetPassword(token: String, newPassword: String) { api.resetPassword(ResetReq(token, newPassword)) }

  suspend fun refreshSession(): Boolean {
    val rt = sessionManager.refreshTokenFlow.first() ?: return false
    val res = api.refresh(RefreshReq(rt))
    val data = res.data ?: return false
    sessionManager.save(data.accessToken, data.refreshToken, data.user.role)
    return true
  }

  suspend fun logout() {
    val rt = sessionManager.refreshTokenFlow.first()
    if (!rt.isNullOrBlank()) runCatching { api.logout(LogoutReq(rt)) }
    sessionManager.clear()
  }
}
