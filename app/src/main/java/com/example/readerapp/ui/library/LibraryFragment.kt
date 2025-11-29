package com.example.readerapp.ui.library

import BookListAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.ui.library.LibraryViewModel
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookListAdapter
    private val viewModel: LibraryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_library, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewBooks)

        adapter = BookListAdapter { book ->
            // Обработка клика по книге
            openBook(book)
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@LibraryFragment.adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allBooks.collect { books ->
                    adapter.submitList(books)
                }
            }
        }
    }

    private fun openBook(book: Book) {
        // Например, открыть DetailFragment
        // findNavController().navigate(LibraryFragmentDirections.actionToBookDetail(book.bookId))
    }
}