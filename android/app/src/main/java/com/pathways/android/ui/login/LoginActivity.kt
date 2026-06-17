package com.pathways.android.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.textfield.TextInputEditText
import com.pathways.android.R
import com.pathways.android.model.LoginRequest
import com.pathways.android.network.NetworkClient
import com.pathways.android.network.SessionCookieBridge
import com.pathways.android.storage.SessionStore
import com.pathways.android.ui.main.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var identifierInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var loginButton: MaterialButton
    private lateinit var loginProgress: CircularProgressIndicator
    private lateinit var loginMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        identifierInput = findViewById(R.id.identifierInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        loginProgress = findViewById(R.id.loginProgress)
        loginMessage = findViewById(R.id.loginMessage)

        loginButton.setOnClickListener { attemptLogin() }
    }

    private fun attemptLogin() {
        val identifier = identifierInput.text?.toString()?.trim().orEmpty()
        val password = passwordInput.text?.toString().orEmpty()

        if (identifier.isBlank() || password.isBlank()) {
            showError("Enter both email/username and password.")
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            runCatching {
                NetworkClient.apiService.login(LoginRequest(identifier = identifier, password = password))
            }.onSuccess { response ->
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    SessionStore(this@LoginActivity).markLoggedIn(true)
                    SessionCookieBridge.syncToWebView()
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    showError(body?.message ?: body?.error ?: "Login failed.")
                }
            }.onFailure {
                showError("Could not reach the Flask server. Check API base URL and backend status.")
            }
            setLoading(false)
        }
    }

    private fun setLoading(loading: Boolean) {
        loginButton.isEnabled = !loading
        loginProgress.visibility = if (loading) View.VISIBLE else View.GONE
        loginMessage.visibility = View.GONE
    }

    private fun showError(message: String) {
        loginMessage.text = message
        loginMessage.visibility = View.VISIBLE
    }
}
