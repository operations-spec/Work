package com.pathways.android.ui.company

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pathways.android.R
import com.pathways.android.model.Company

class CompanyAdapter(
    private var items: List<Company>,
    private val onClick: (Company) -> Unit
) : RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder>() {

    fun updateData(newItems: List<Company>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompanyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_company, parent, false)
        return CompanyViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompanyViewHolder, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount(): Int = items.size

    class CompanyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val companyNameText: TextView = itemView.findViewById(R.id.companyNameText)
        private val companyEmailText: TextView = itemView.findViewById(R.id.companyEmailText)

        fun bind(company: Company, onClick: (Company) -> Unit) {
            companyNameText.text = company.name.orEmpty()
            companyEmailText.text = company.email.orEmpty()
            itemView.setOnClickListener { onClick(company) }
        }
    }
}
