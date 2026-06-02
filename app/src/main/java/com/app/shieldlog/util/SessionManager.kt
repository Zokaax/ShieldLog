package com.app.shieldlog.util

import android.content.Context
import android.content.SharedPreferences
import java.util.UUID

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("shieldlog_session", Context.MODE_PRIVATE)

    var localUserId: String
        get() = prefs.getString(KEY_USER_ID, null) ?: createLocalUser()
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var localUserName: String
        get() = prefs.getString(KEY_USER_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var localUserEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var activeBusinessId: String
        get() = prefs.getString(KEY_ACTIVE_BUSINESS, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ACTIVE_BUSINESS, value).apply()

    var activeBusinessName: String
        get() = prefs.getString(KEY_ACTIVE_BUSINESS_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ACTIVE_BUSINESS_NAME, value).apply()

    val isLoggedIn: Boolean
        get() = prefs.contains(KEY_USER_ID)

    val hasActiveBusiness: Boolean
        get() = activeBusinessId.isNotBlank()

    private fun createLocalUser(): String {
        val id = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_USER_ID, id).apply()
        return id
    }

    fun setActiveBusiness(id: String, name: String) {
        activeBusinessId = id
        activeBusinessName = name
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun clearActiveBusiness() {
        activeBusinessId = ""
        activeBusinessName = ""
    }

    companion object {
        private const val KEY_USER_ID = "local_user_id"
        private const val KEY_USER_NAME = "local_user_name"
        private const val KEY_USER_EMAIL = "local_user_email"
        private const val KEY_ACTIVE_BUSINESS = "active_business_id"
        private const val KEY_ACTIVE_BUSINESS_NAME = "active_business_name"
    }
}
