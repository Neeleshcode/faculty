package com.facultyms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("session_store")

@Singleton
class SessionManager @Inject constructor(@ApplicationContext private val context: Context) {
  private val tokenKey = stringPreferencesKey("access_token")
  private val refreshTokenKey = stringPreferencesKey("refresh_token")
  private val roleKey = stringPreferencesKey("role")
  private val lastActiveAtKey = longPreferencesKey("last_active_at")
  private val sessionTimeoutMs = 30 * 60 * 1000L

  val tokenFlow: Flow<String?> = context.dataStore.data.map { it[tokenKey] }
  val refreshTokenFlow: Flow<String?> = context.dataStore.data.map { it[refreshTokenKey] }
  val roleFlow: Flow<String?> = context.dataStore.data.map { it[roleKey] }
  val lastActiveAtFlow: Flow<Long?> = context.dataStore.data.map { it[lastActiveAtKey] }

  suspend fun save(token: String, refreshToken: String, role: String) {
    context.dataStore.edit {
      it[tokenKey] = token
      it[refreshTokenKey] = refreshToken
      it[roleKey] = role
      it[lastActiveAtKey] = System.currentTimeMillis()
    }
  }

  suspend fun touchSession() {
    context.dataStore.edit { it[lastActiveAtKey] = System.currentTimeMillis() }
  }

  suspend fun isSessionExpired(now: Long = System.currentTimeMillis()): Boolean {
    val lastActiveAt = context.dataStore.data.map { it[lastActiveAtKey] }.first()
    return lastActiveAt != null && now - (lastActiveAt ?: now) > sessionTimeoutMs
  }

  suspend fun clear() {
    context.dataStore.edit {
      it.remove(tokenKey)
      it.remove(refreshTokenKey)
      it.remove(roleKey)
      it.remove(lastActiveAtKey)
    }
  }
}
