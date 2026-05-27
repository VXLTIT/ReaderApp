package com.example.readerapp.ui.opds

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.OpdsCatalog
import com.example.readerapp.ui.adapter.OpdsCatalogAdapter
import dagger.hilt.android.AndroidEntryPoint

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
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_update_two_parameters, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etFirstArg)
        val etUrl = dialogView.findViewById<EditText>(R.id.etSecondArg)
        val errText = dialogView.findViewById<TextView>(R.id.errorText)

        etTitle.hint = getString(R.string.opds_hint_name)
        etUrl.hint = getString(R.string.opds_hint_url)

        if (catalog != null) {
            etTitle.setText(catalog.title)
            etUrl.setText(catalog.url)
        }

        val container = android.widget.FrameLayout(requireContext())
        val params = android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val margin = (24 * resources.displayMetrics.density).toInt()
        params.setMargins(margin, (8 * resources.displayMetrics.density).toInt(), margin, 0)
        container.addView(dialogView, params)

        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (catalog == null) getString(R.string.new_catalog) else getString(R.string.edit))
            .setView(container)
            .setPositiveButton(if (catalog == null) getString(R.string.add) else getString(R.string.save), null)
            .setNegativeButton(getString(R.string.save), null)
            .create()

        dialog.show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title = etTitle.text.toString().trim()
            val url = etUrl.text.toString().trim()

            if (title.isEmpty() || url.isEmpty()) {
                errText.visibility = View.VISIBLE
                errText.text = getString(R.string.fill_all_inputs)
                return@setOnClickListener
            }

            if (!url.startsWith("http")) {
                errText.visibility = View.VISIBLE
                errText.text = getString(R.string.url_must_start_with)
                return@setOnClickListener
            }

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
            dialog.dismiss()
        }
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