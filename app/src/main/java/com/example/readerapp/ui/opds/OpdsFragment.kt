package com.example.readerapp.ui.opds

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.domain.model.OpdsUiState
import com.example.readerapp.ui.adapter.OpdsAdapter
import com.example.readerapp.ui.library.LibraryFragment
import com.example.readerapp.ui.reader.ReaderActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OpdsFragment : Fragment() {

    companion object {
        fun newInstance() = OpdsFragment()
    }

    private val viewModel: OpdsViewModel by viewModels()

    // url for tests: "https://m.gutenberg.org"
    private var baseUrl: String? = null
    private lateinit var adapter: OpdsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        baseUrl = arguments?.getString("opds_url")
        if (baseUrl == null) {
            baseUrl = ""
        }
        Log.d("base url: ", baseUrl!!)
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_opds, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (savedInstanceState == null) { // Загружаем только при первом запуске фрагмента
            val startUrl = arguments?.getString("opds_url") ?: ""
            if (startUrl.isNotEmpty()) {
                Log.d("URL_DEBUG", startUrl)
            }
        }

        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val errorText = view.findViewById<TextView>(R.id.errorText)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)

        adapter = OpdsAdapter { entry ->
            Log.d("log from fragment", "Клик по: ${entry.title}")
            Log.d("log from fragment", "  → navigationLink: ${entry.navigationLink}")
            Log.d("log from fragment", "  → downloadLink:   ${entry.downloadLink}")
            when {
                entry.navigationLink != null -> {
                    val rawLink = entry.navigationLink

                    val nextUrl = when {
                        rawLink.startsWith("http") -> rawLink

                        else -> {
                            val uri = java.net.URI(baseUrl!!)
                            val host = "${uri.scheme}://${uri.host}${if (uri.port != -1) ":${uri.port}" else ""}"

                            if (rawLink.startsWith("/")) {
                                "$host$rawLink"
                            } else {
                                "$host/$rawLink"
                            }
                        }
                    }

                    Log.d("Navigation", "Переход по ссылке: $nextUrl")
                    viewModel.loadCatalog(nextUrl)


                    Log.d("Navigation", "Переход по ссылке: $nextUrl")
                    viewModel.loadCatalog(nextUrl)
                }
                entry.downloadLink != null -> {
                    viewModel.downloadAndImportBook(entry, baseUrl!!)
                    Toast.makeText(context, "Скачивание: ${entry.title}", Toast.LENGTH_SHORT).show()

                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, LibraryFragment())
                        .addToBackStack(null)
                        .commit()
                }
                else -> {
                    Toast.makeText(context, "Недоступный элемент", Toast.LENGTH_SHORT).show()
                }
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        viewModel.loadCatalog("$baseUrl/ebooks.opds/")

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state: OpdsUiState ->
                    when (state) {
                        is OpdsUiState.Loading -> {
                            progressBar.visibility = View.VISIBLE
                            recyclerView.visibility = View.GONE
                            errorText.visibility = View.GONE
                        }
                        is OpdsUiState.Success -> {
                            progressBar.visibility = View.GONE
                            recyclerView.visibility = View.VISIBLE
                            errorText.visibility = View.GONE
                            adapter.submitList(state.feed.entries)
                        }
                        is OpdsUiState.Error -> {
                            progressBar.visibility = View.GONE
                            recyclerView.visibility = View.GONE
                            errorText.visibility = View.VISIBLE
                            errorText.text = state.message
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                        }
                        is OpdsUiState.BookImported -> {
                            // TODO write something really smart
                        }
                    }
                }
            }
        }

    }


}