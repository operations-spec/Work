package com.pathways.android.ui.company

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.pathways.android.R
import com.pathways.android.model.Company

class CompanyPickerDialogFragment : DialogFragment() {
    private lateinit var allCompanies: List<Company>
    private lateinit var adapter: CompanyAdapter

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        @Suppress("DEPRECATION")
        allCompanies = (arguments?.getSerializable(ARG_COMPANIES) as? ArrayList<Company>).orEmpty()

        val view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_company_picker, null)
        val searchInput = view.findViewById<TextInputEditText>(R.id.companySearchInput)
        val recyclerView = view.findViewById<RecyclerView>(R.id.companyRecycler)

        adapter = CompanyAdapter(allCompanies) { company ->
            parentFragmentManager.setFragmentResult(
                REQUEST_KEY,
                bundleOf(RESULT_COMPANY to company)
            )
            dismiss()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim().orEmpty().lowercase()
                val filtered = if (query.isBlank()) {
                    allCompanies
                } else {
                    allCompanies.filter {
                        it.name.orEmpty().lowercase().contains(query) ||
                            it.email.orEmpty().lowercase().contains(query)
                    }
                }
                adapter.updateData(filtered)
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        return AlertDialog.Builder(requireContext())
            .setTitle("Select company")
            .setView(view)
            .setNegativeButton(android.R.string.cancel, null)
            .create()
    }

    companion object {
        const val REQUEST_KEY = "company_picker_request"
        const val RESULT_COMPANY = "company_picker_result"
        private const val ARG_COMPANIES = "arg_companies"

        fun newInstance(companies: ArrayList<Company>): CompanyPickerDialogFragment {
            return CompanyPickerDialogFragment().apply {
                arguments = bundleOf(ARG_COMPANIES to companies)
            }
        }
    }
}
