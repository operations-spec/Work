package com.pathways.android.storage

import android.content.Context
import com.pathways.android.model.Company

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("pathways_session", Context.MODE_PRIVATE)

    fun saveSelectedCompany(company: Company) {
        prefs.edit()
            .putString("company_id", company.id.orEmpty())
            .putString("company_name", company.name.orEmpty())
            .putString("company_email", company.email.orEmpty())
            .apply()
    }

    fun getSelectedCompany(): Company? {
        val id = prefs.getString("company_id", null).orEmpty()
        val name = prefs.getString("company_name", null).orEmpty()
        val email = prefs.getString("company_email", null).orEmpty()
        if (id.isBlank() && name.isBlank() && email.isBlank()) {
            return null
        }
        return Company(id = id, name = name, email = email)
    }

    fun clearSelectedCompany() {
        prefs.edit()
            .remove("company_id")
            .remove("company_name")
            .remove("company_email")
            .apply()
    }

    fun markLoggedIn(loggedIn: Boolean) {
        prefs.edit().putBoolean("logged_in", loggedIn).apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("logged_in", false)

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
