package com.example.readerapp.ui.opds

import android.app.AlertDialog
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.OpdsCatalog
import com.example.readerapp.ui.adapter.OpdsCatalogAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OpdsCatalogFragment : Fragment() {

    companion object {
        fun newInstance() = OpdsCatalogFragment()
    }

    private val viewModel: OpdsCatalogViewModel by viewModels()
    private lateinit var adapter: OpdsCatalogAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = OpdsCatalogAdapter(
            onClick = { catalog ->
                val fragment = OpdsFragment().apply {
                    arguments = Bundle().apply {
                        putString("opds_url", catalog.url)
                    }
                }
                Log.d("Catalog url:", catalog.url)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onDelete = { catalog ->
                viewModel.deleteCatalog(catalog)
            },
            onEdit = { catalog ->
                showCatalogDialog(catalog)
            }
        )
        val emptyView = view.findViewById<LinearLayout>(R.id.emptyView)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        lifecycleScope.launchWhenStarted {
            viewModel.opdsList.collect { list ->
                adapter.submitList(list)

                if (list.isEmpty()) {
                    showEmpty(true, emptyView, recyclerView)
                } else {
                    showEmpty(false, emptyView, recyclerView)
                }
            }
        }

        val btnAdd = view.findViewById<Button>(R.id.btnAdd)
        btnAdd.setOnClickListener {
            showCatalogDialog(null)
        }

    }

    private fun showCatalogDialog(catalog: OpdsCatalog? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_opds, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etUrl = dialogView.findViewById<EditText>(R.id.etUrl)

        if (catalog != null) {
            etTitle.setText(catalog.title)
            etUrl.setText(catalog.url)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (catalog == null) "Добавление каталога" else "Редактирование каталога")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val title = etTitle.text.toString()
                val url = etUrl.text.toString()

                if (catalog == null) {
                    viewModel.addCatalog(title, url)
                } else {
                    viewModel.updateCatalog(
                        catalog.copy(
                            title = title,
                            url = url
                        )
                    )
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEmpty(show: Boolean, emptyView: LinearLayout, recyclerView: RecyclerView) {
        emptyView.animate().alpha(if (show) 1f else 0f).setDuration(200).start()
        recyclerView.animate().alpha(if (show) 0f else 1f).setDuration(200).start()

        emptyView.visibility = if (show) View.VISIBLE else View.GONE
        recyclerView.visibility = if (show) View.GONE else View.VISIBLE
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_opds_catalog, container, false)
    }
}