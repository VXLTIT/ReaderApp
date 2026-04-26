package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.OpdsCatalog

class OpdsCatalogAdapter(
    private val onClick: (OpdsCatalog) -> Unit,
    private val onDelete: (OpdsCatalog) -> Unit,
    private val onEdit: (OpdsCatalog) -> Unit
) : ListAdapter<OpdsCatalog, OpdsCatalogAdapter.OpdsCatalogViewHolder>(DiffCallback()) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OpdsCatalogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_opds_catalog, parent, false)
        return OpdsCatalogViewHolder(view)
    }

    override fun onBindViewHolder(holder: OpdsCatalogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OpdsCatalogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val title: TextView = itemView.findViewById(R.id.title)
        private val url: TextView = itemView.findViewById(R.id.url)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.deleteBtn)
        private val editBtn: ImageView = itemView.findViewById(R.id.editBtn)

        fun bind(item: OpdsCatalog) {
            title.text = item.title
            url.text = item.url

            itemView.setOnClickListener {
                onClick(item)
            }

            deleteBtn.setOnClickListener {
                onDelete(item)
            }

            editBtn.setOnClickListener {
                onEdit(item)
            }

        }
    }

    class DiffCallback : DiffUtil.ItemCallback<OpdsCatalog>() {

        override fun areItemsTheSame(
            oldItem: OpdsCatalog,
            newItem: OpdsCatalog
        ): Boolean = oldItem.opdsId == newItem.opdsId

        override fun areContentsTheSame(
            oldItem: OpdsCatalog,
            newItem: OpdsCatalog
        ): Boolean = oldItem == newItem
    }


}