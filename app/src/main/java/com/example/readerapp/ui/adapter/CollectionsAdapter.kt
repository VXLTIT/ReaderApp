package com.example.readerapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.Collection

class CollectionsAdapter(
    val onMove: (Int, Int) -> Unit,
    private val onDelete: (Collection) -> Unit,
    private val onEdit: (Collection) -> Unit
) : ListAdapter<Collection, CollectionsAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_collection, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {

        private val title: TextView = itemView.findViewById(R.id.title)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.deleteBtn)
        private val editBtn: ImageView = itemView.findViewById(R.id.editBtn)

        fun bind(item: Collection) {
            title.text = item.name

            deleteBtn.setOnClickListener {
                onDelete(item)
            }

            editBtn.setOnClickListener {
                onEdit(item)
            }

        }
    }

    class Diff : DiffUtil.ItemCallback<Collection>() {
        override fun areItemsTheSame(a: Collection, b: Collection) =
            a.collectionId == b.collectionId

        override fun areContentsTheSame(a: Collection, b: Collection) = a == b
    }
}