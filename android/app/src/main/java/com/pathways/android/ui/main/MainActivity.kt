package com.pathways.android.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.appbar.MaterialToolbar
import com.pathways.android.R
import com.pathways.android.model.Company
import com.pathways.android.model.LauncherItem
import com.pathways.android.model.SessionUpdateRequest
import com.pathways.android.network.NetworkClient
import com.pathways.android.network.SessionCookieBridge
import com.pathways.android.storage.SessionStore
import com.pathways.android.ui.company.CompanyPickerDialogFragment
import com.pathways.android.ui.login.LoginActivity
import com.pathways.android.ui.web.RouteWebViewActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var sessionStore: SessionStore
    private lateinit var welcomeText: TextView
    private lateinit var roleText: TextView
    private lateinit var selectedCompanyName: TextView
    private lateinit var selectedCompanyEmail: TextView
    private lateinit var selectCompanyButton: MaterialButton
    private lateinit var adminHeader: TextView
    private lateinit var productsRecycler: RecyclerView
    private lateinit var adminRecycler: RecyclerView

    private var companies: List<Company> = emptyList()
    private var role: String = "user"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionStore = SessionStore(this)
        SessionCookieBridge.syncToWebView()

        findViewById<MaterialToolbar>(R.id.mainToolbar).subtitle = getString(R.string.api_base_url)
        welcomeText = findViewById(R.id.welcomeText)
        roleText = findViewById(R.id.roleText)
        selectedCompanyName = findViewById(R.id.selectedCompanyName)
        selectedCompanyEmail = findViewById(R.id.selectedCompanyEmail)
        selectCompanyButton = findViewById(R.id.selectCompanyButton)
        adminHeader = findViewById(R.id.adminHeader)
        productsRecycler = findViewById(R.id.productsRecycler)
        adminRecycler = findViewById(R.id.adminRecycler)

        productsRecycler.layoutManager = LinearLayoutManager(this)
        adminRecycler.layoutManager = LinearLayoutManager(this)

        findViewById<MaterialButton>(R.id.cartButton).setOnClickListener {
            openFeature("Cart", "/cart")
        }
        findViewById<MaterialButton>(R.id.quoteButton).setOnClickListener {
            openFeature("Quotation Preview", "/quotation_preview")
        }
        findViewById<MaterialButton>(R.id.profileButton).setOnClickListener {
            openFeature("Profile", "/profile")
        }
        findViewById<MaterialButton>(R.id.logoutButton).setOnClickListener {
            logout()
        }

        selectCompanyButton.setOnClickListener {
            if (companies.isEmpty()) {
                Toast.makeText(this, "Companies are still loading.", Toast.LENGTH_SHORT).show()
            } else {
                CompanyPickerDialogFragment.newInstance(ArrayList(companies))
                    .show(supportFragmentManager, "company_picker")
            }
        }

        supportFragmentManager.setFragmentResultListener(
            CompanyPickerDialogFragment.REQUEST_KEY,
            this
        ) { _, bundle ->
            @Suppress("DEPRECATION")
            val company = bundle.getSerializable(CompanyPickerDialogFragment.RESULT_COMPANY) as? Company
            company?.let { updateSelectedCompany(it) }
        }

        bindLaunchers()
        updateSelectedCompanyUi(sessionStore.getSelectedCompany())
        loadProfile()
        loadCompanies()
    }

    private fun bindLaunchers() {
        val productItems = listOf(
            LauncherItem("Underpacking Materials", "Open the M-Packs flow.", "/mpacks"),
            LauncherItem("Blankets", "Use the blanket calculator and pricing flow.", "/blankets"),
            LauncherItem("Chemicals & Maintenance", "Browse the chemical catalogue.", "/chemicals"),
            LauncherItem("Spray Powder", "Open PX series spray powders.", "/spray-powder"),
            LauncherItem("Cutting & Creasing Rule", "Launch the rule workflow.", "/cutting-rule"),
            LauncherItem("Creasing Matrix", "Open the creasing matrix selector.", "/creasing-matrix"),
            LauncherItem("Litho Perforation", "Open the perforation rule page.", "/litho-perforation-rules"),
            LauncherItem("Ejection Rubbers", "Open the ejection rubbers page.", "/ejection-rubbers"),
            LauncherItem("Autowash Cloth", "Open the autowash cloth page.", "/autowash-cloth"),
            LauncherItem("Presspahn Boards", "Open the presspahn page.", "/presspahn"),
            LauncherItem("Plotters & Sample Makers", "Open plotters and sample makers.", "/plotters"),
            LauncherItem("Miscellaneous Products", "Open the miscellaneous products page.", "/misc-products")
        )

        val adminItems = listOf(
            LauncherItem("Admin Dashboard", "Review stats and recent activity.", "/admin/dashboard"),
            LauncherItem("Manage Users", "Open user management.", "/admin/manage-users"),
            LauncherItem("Quotations", "Open quotation history.", "/admin/quotations")
        )

        productsRecycler.adapter = LauncherCardAdapter(productItems) { openFeature(it.title, it.route) }
        adminRecycler.adapter = LauncherCardAdapter(adminItems) { openFeature(it.title, it.route) }
    }

    private fun loadProfile() {
        lifecycleScope.launch {
            runCatching { NetworkClient.apiService.getProfile() }
                .onSuccess { response ->
                    val profile = response.body()
                    if (response.isSuccessful && profile != null) {
                        welcomeText.text = "Welcome, ${profile.username.orEmpty()}"
                        role = profile.role.orEmpty().ifBlank { "user" }
                        roleText.text = "Role: $role"
                        val isAdmin = role.contains("admin", ignoreCase = true)
                        adminHeader.visibility = if (isAdmin) android.view.View.VISIBLE else android.view.View.GONE
                        adminRecycler.visibility = if (isAdmin) android.view.View.VISIBLE else android.view.View.GONE
                    }
                }
                .onFailure {
                    Toast.makeText(this@MainActivity, "Could not load profile.", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun loadCompanies() {
        lifecycleScope.launch {
            runCatching { NetworkClient.apiService.getCompanies() }
                .onSuccess { response ->
                    if (response.isSuccessful) {
                        companies = response.body().orEmpty()
                    } else if (response.code() == 401) {
                        redirectToLogin()
                    }
                }
                .onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        "Could not load companies from backend.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun updateSelectedCompany(company: Company) {
        lifecycleScope.launch {
            runCatching {
                NetworkClient.apiService.updateSession(
                    SessionUpdateRequest(
                        selected_company = company,
                        company_id = company.id,
                        company_name = company.name,
                        company_email = company.email
                    )
                )
            }.onSuccess { response ->
                if (response.isSuccessful) {
                    sessionStore.saveSelectedCompany(company)
                    updateSelectedCompanyUi(company)
                    SessionCookieBridge.syncToWebView()
                    Toast.makeText(this@MainActivity, "Company selected.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Failed to update server session.", Toast.LENGTH_SHORT).show()
                }
            }.onFailure {
                Toast.makeText(this@MainActivity, "Failed to select company.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateSelectedCompanyUi(company: Company?) {
        selectedCompanyName.text = company?.name?.ifBlank { "No company selected" } ?: "No company selected"
        selectedCompanyEmail.text = company?.email.orEmpty()
    }

    private fun logout() {
        lifecycleScope.launch {
            runCatching { NetworkClient.apiService.logout() }
            sessionStore.clearAll()
            redirectToLogin()
        }
    }

    private fun redirectToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun openFeature(title: String, route: String) {
        startActivity(RouteWebViewActivity.intent(this, title, route))
    }
}
