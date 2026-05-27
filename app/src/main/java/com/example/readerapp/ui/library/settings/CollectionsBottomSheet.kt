package com.example.readerapp.ui.library.settings

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.ui.adapter.CollectionsAdapter
import com.example.readerapp.ui.library.LibraryViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class CollectionsBottomSheet : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = CollectionsBottomSheet()
    }

    private val viewModel: LibraryViewModel by activityViewModels()
    private lateinit var adapter: CollectionsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerCollections)
        val btnAdd = view.findViewById<View>(R.id.btnAddCollection)

        adapter = CollectionsAdapter(
            onMove = { from, to ->
                val list = adapter.currentList.toMutableList()
                val item = list.removeAt(from)
                list.add(to, item)

                adapter.submitList(list)

                viewModel.updateCollectionsOrder(list)
            },
            onDelete = { collection ->
                lifecycleScope.launch {
                    viewModel.deleteCollection(collection)
                }
            },
            onEdit = { collection ->
                lifecycleScope.launch {
                    showCollectionDialog(collection)
                }
            }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        setupDragAndDrop(recycler)

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.collections.collect {
                adapter.submitList(it.toMutableList())
            }
        }

        btnAdd.setOnClickListener {
            showCollectionDialog(null)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_collections_bottom_sheet, container, false)
    }

    private fun setupDragAndDrop(recycler: RecyclerView) {

        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {

                val from = vh.bindingAdapterPosition
                val to = target.bindingAdapterPosition

                adapter.onMove.invoke(from, to)
                return true
            }

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {}
        }

        ItemTouchHelper(callback).attachToRecyclerView(recycler)
    }

    private fun showCollectionDialog(collection: com.example.readerapp.data.model.Collection?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_update_two_parameters, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etFirstArg)
        val etDescription = dialogView.findViewById<EditText>(R.id.etSecondArg)
        val errText = dialogView.findViewById<TextView>(R.id.errorText)

        etTitle.hint = getString(R.string.collection_name_eg)
        etDescription.hint = getString(R.string.collection_description_option)

        val container = android.widget.FrameLayout(requireContext())
        val params = android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val margin = (24 * resources.displayMetrics.density).toInt()
        params.setMargins(margin, (8 * resources.displayMetrics.density).toInt(), margin, 0)
        container.addView(dialogView, params)

        if (collection != null) {
            etTitle.setText(collection.name)
            etDescription.setText(collection.description)
        }

        val dialogTitle = if (collection == null) getString(R.string.new_collection) else getString(
            R.string.edit
        )

        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(dialogTitle)
            .setView(container)
            .setPositiveButton(if (collection == null) getString(R.string.create) else getString(R.string.save), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isEmpty()) {
                errText.visibility = View.VISIBLE
                errText.text = getString(R.string.name_cannot_be_empty)
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    if (collection == null) {
                        viewModel.addCollection(name, description)
                    } else {
                        viewModel.updateCollection(
                            collection.copy(
                                name = name,
                                description = description
                            )
                        )
                    }
                    dialog.dismiss()
                } catch (e: Exception) {
                    errText.visibility = View.VISIBLE
                    errText.text = getString(R.string.collection_is_already_exist)
                }
            }
        }
    }
}