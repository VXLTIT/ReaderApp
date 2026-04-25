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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainPageFragment : Fragment() {

    companion object {
        fun newInstance() = MainPageFragment()
    }

    private val viewModel: MainPageViewModel by viewModels()

    private lateinit var adapter: RecentBooksAdapter
    private var _binding: FragmentMainPageBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recentBooksRecycler)

        adapter = RecentBooksAdapter { book ->
            BookUtils.openBookInReader(requireContext(), book.bookId)
        }

        binding.recentBooksRecycler.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        recycler.adapter = adapter

        PagerSnapHelper().attachToRecyclerView(recycler)
        binding.recentBooksRecycler.addItemDecoration(HorizontalSpaceItemDecoration(16))
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.recentBooks.collect { books ->
                adapter.submitList(books)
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