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

        // TODO: Use the ViewModel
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

        if (collection != null) {
            etTitle.setText(collection.name)
            etDescription.setText(collection.description)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (collection == null) "Добавление каталога" else "Редактирование каталога")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val name = etTitle.text.toString()
                val description = etDescription.text.toString()
                lifecycleScope.launch {
                    try {
                        if (collection == null) {
                            viewModel.addCollection(name, description)
                        } else {
                            if (!name.isEmpty()) {
                                viewModel.updateCollection(
                                    collection.copy(
                                        name = name,
                                        description = description,
                                        order = collection.order
                                    )
                                )
                            } else {
                                errText.visibility = View.VISIBLE
                                errText.text = "Название не может быть пустым"
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        errText.visibility = View.VISIBLE
                        errText.text = "Коллекция с таким именем уже существует"
                    }

                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}