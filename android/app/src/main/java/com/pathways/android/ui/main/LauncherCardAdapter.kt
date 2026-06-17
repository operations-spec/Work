package com.pathways.android.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pathways.android.R
import com.pathways.android.model.LauncherItem

class LauncherCardAdapter(
    private val items: List<LauncherItem>,
    private val onClick: (LauncherItem) -> Unit
) : RecyclerView.Adapter<LauncherCardAdapter.LauncherViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LauncherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_launcher_card, parent, false)
        return LauncherViewHolder(view)
    }

    override fun onBindViewHolder(holder: LauncherViewHolder, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount(): Int = items.size

    class LauncherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.titleText)
        private val subtitleText: TextView = itemView.findViewById(R.id.subtitleText)

        fun bind(item: LauncherItem, onClick: (LauncherItem) -> Unit) {
            titleText.text = item.title
            subtitleText.text = item.subtitle
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
