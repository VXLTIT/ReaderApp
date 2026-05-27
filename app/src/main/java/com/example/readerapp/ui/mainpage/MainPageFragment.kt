package com.example.readerapp.ui.mainpage

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.BookUtils
import com.example.readerapp.ui.mainpage.MainPageViewModel
import com.example.readerapp.R
import com.example.readerapp.databinding.FragmentMainPageBinding
import com.example.readerapp.ui.adapter.RecentBooksAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainPageFragment : Fragment() {

    companion object {
        fun newInstance() = MainPageFragment()
    }

    private val viewModel: MainPageViewModel by viewModels()

    private lateinit var adapter: RecentBooksAdapter
    private lateinit var collectionAdapter: RecentBooksAdapter

    private var _binding: FragmentMainPageBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecentBooks(view)
        setupCollectionBooks(view)
        observeViewModel()
    }

    private fun setupRecentBooks(view: View) {
        val recycler = view.findViewById<RecyclerView>(R.id.recentBooksRecycler)

        adapter = RecentBooksAdapter { book ->
            BookUtils.openBookInReader(requireContext(), book.bookId)
        }

        binding.recentBooksRecycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        recycler.adapter = adapter

        PagerSnapHelper().attachToRecyclerView(recycler)
        binding.recentBooksRecycler.addItemDecoration(HorizontalSpaceItemDecoration(16))
    }

    private fun setupCollectionBooks(view: View) {
        collectionAdapter = RecentBooksAdapter { book ->
            BookUtils.openBookInReader(requireContext(), book.bookId)
        }
        binding.collectionBooksRecycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.collectionBooksRecycler.adapter = collectionAdapter

        binding.textCollectionValue.setOnClickListener {
            val collections = viewModel.allCollections.value

            if (collections.isEmpty()) {
                val names = arrayOf(getString(R.string.dont_display),
                    getString(R.string.you_dont_have_collections))
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.select_collection))
                    .setItems(names) { _, which ->
                        if (which == 0) viewModel.setMainCollection(null)
                    }
                    .show()
            } else {
                val names = mutableListOf(getString(R.string.dont_display))
                names.addAll(collections.map { it.name })

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.select_collection))
                    .setItems(names.toTypedArray()) { _, which ->
                        if (which == 0) {
                            viewModel.setMainCollection(null)
                        } else {
                            viewModel.setMainCollection(collections[which - 1].collectionId)
                        }
                    }
                    .show()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            launch {
                viewModel.recentBooks.collect { books ->
                    adapter.submitList(books)
                    binding.recentBooksRecycler.visibility = if (books.isEmpty()) View.GONE else View.VISIBLE
                }
            }

            launch {
                viewModel.collectionBooks.collect { books ->
                    collectionAdapter.submitList(books)
                    binding.collectionBooksRecycler.visibility = if (books.isEmpty()) View.GONE else View.VISIBLE
                }
            }
            launch {
                viewModel.allCollections.collect { collections ->
                }
            }

            launch {
                viewModel.selectedCollectionId.collect { id ->
                    val collection = viewModel.allCollections.value.find { it.collectionId == id }
                    binding.textCollectionName.text = collection?.name ?: getString(R.string.collection)
                    binding.textCollectionValue.text = if (id == null) getString(R.string.select) else getString(
                        R.string.change
                    )
                }
            }

            launch {
                viewModel.readingTimeToday.collect { millis ->
                    val minutes = millis / (1000 * 60)
                    val hours = minutes / 60
                    val remainingMinutes = minutes % 60

                    binding.textReadingTimeToday.text = if (hours > 0) {
                        getString(R.string.num_h_num_mins, hours, remainingMinutes)
                    } else {
                        getString(R.string.num_mins, minutes)
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    class HorizontalSpaceItemDecoration(private val space: Int) : RecyclerView.ItemDecoration() {
        override fun getItemOffsets(
            outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State
        ) {
            outRect.right = space
        }
    }
}