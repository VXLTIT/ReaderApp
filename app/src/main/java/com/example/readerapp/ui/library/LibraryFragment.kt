package com.example.readerapp.ui.library

import BookListAdapter
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.example.readerapp.ui.library.LibraryViewModel
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.data.repository.BookRepository
import com.example.readerapp.domain.manager.FileSystemManager
import com.example.readerapp.ui.reader.ReaderActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.onEmpty
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookListAdapter
    private val viewModel: LibraryViewModel by viewModels()

    private lateinit var pickFileLauncher: ActivityResultLauncher<Array<String>>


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

        adapter = BookListAdapter(
            onClick = { book ->
                openBook(book)
            },
            onRename = { book ->
                showRenameDialog(book)
            },
            onDelete = { book ->
                showDeleteDialog(book)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@LibraryFragment.adapter
        }

        setupViewModel(view)

        createPickFileButton(view)




    }
    private fun openBook(book: Book) {
        // Например, открыть DetailFragment
        // findNavController().navigate(LibraryFragmentDirections.actionToBookDetail(book.bookId))
        val intent = Intent(context, ReaderActivity::class.java)
        intent.putExtra("bookId", book.bookId)
        startActivity(intent)
    }


    private fun showDeleteDialog(book: Book) {

        AlertDialog.Builder(requireContext())
            .setTitle("Удалить книгу")
            .setMessage("Вы уверены, что хотите удалить эту книгу?")
            .setPositiveButton("Удалить") { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteBook(book)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun createPickFileButton(view: View) {
        pickFileLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                viewModel.importBook(uri)
            }
        }

        val addBookButton = view.findViewById<Button>(R.id.addBookBtn)
        addBookButton.setOnClickListener {
            pickFileLauncher.launch(BookFormat.getAllMimeTypes())
        }
    }

    private fun setupViewModel(view: View) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.books.collect { books ->
                    adapter.submitList(books)
                    val tv = view.findViewById<TextView>(R.id.no_books_tv)
                    if (books.isEmpty()) {
                        tv.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tv.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun showRenameDialog(book: Book) {
        val editText = EditText(requireContext())
        editText.setText(book.title)

        AlertDialog.Builder(requireContext())
            .setTitle("Переименовать")
            .setView(editText)
            .setPositiveButton("Сохранить") { _, _ ->
                lifecycleScope.launch() {
                    val newTitle = editText.text.toString()
                    viewModel.renameBook(book, newTitle)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()


    }
}