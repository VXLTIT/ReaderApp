package com.example.readerapp.ui.storageinfo

import BookListAdapter
import android.graphics.Color
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.domain.model.BookMemoryItem
import com.example.readerapp.ui.adapter.BooksStorageAdapter
import com.example.readerapp.ui.library.LibraryViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.collections.drop
import kotlin.collections.take

@AndroidEntryPoint
class StorageInfoFragment : Fragment() {

    companion object {
        fun newInstance() = StorageInfoFragment()
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BooksStorageAdapter
    private lateinit var memoryBar: MemoryBarView
    private lateinit var totalText: TextView

    private val viewModel: StorageInfoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        memoryBar= view.findViewById<MemoryBarView>(R.id.memoryBar)
        recyclerView = view.findViewById(R.id.recyclerView)
        totalText = view.findViewById(R.id.totalText)

        adapter = BooksStorageAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        observeData()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.memoryItems.collect { list ->
                val finalList = groupSmallItems(list)

                memoryBar.setItems(finalList)
                adapter.submitList(finalList)

                val total = list.sumOf { it.sizeBytes }
                totalText.text = getString(R.string.total_occupied_value, formatSize(total))
            }
        }
    }

    private fun groupSmallItems(list: List<BookMemoryItem>): List<BookMemoryItem> {
        if (list.size <= 30) return list

        val top = list.take(30)
        val others = list.drop(30)
        val othersSize = others.sumOf { it.sizeBytes }

        return top + BookMemoryItem(
            bookId = -1,
            title = "Others",
            sizeBytes = othersSize,
            color = Color.GRAY
        )
    }

    private fun formatSize(bytes: Long): String {
        val kb = bytes / 1024
        val mb = kb / 1024
        return if (mb > 0) getString(R.string.num_num_mb, mb, (kb / 100).toInt()) else getString(
            R.string.num_kb,
            kb
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_storage_info, container, false)
    }
}