package com.example.readerapp.ui.book

import android.graphics.BitmapFactory
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.FullBookWithSession
import com.example.readerapp.data.repository.BookRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class BookFragment : Fragment() {

    companion object {
        fun newInstance() = BookFragment()
    }
    private val viewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val bookId = requireArguments().getLong("bookId")

        val titleTV = view.findViewById<TextView>(R.id.textTitle)
        val authorsTV = view.findViewById<TextView>(R.id.textAuthors)
        val descriptionTV = view.findViewById<TextView>(R.id.textDescription)
        val bookCover = view.findViewById<ImageView>(R.id.imageCover)

        lifecycleScope.launch {
            val book = viewModel.getBook(bookId)
            titleTV.text = book.title

            authorsTV.text = "Пока без авторов" // TODO implement bookFullInfo

            if (book.description.isNullOrEmpty()) {
                descriptionTV.text = "Описание отсутствует"
            } else {
                descriptionTV.text = book.description
            }


            if (!book.coverPath.isNullOrEmpty()) {
                val coverFile = viewModel.getCoverFullPath(book.coverPath!!)
                val bitmap = BitmapFactory.decodeFile(coverFile) // TODO You need to use Glide here(probably)
                bookCover.setImageBitmap(bitmap)
            } else {
                bookCover.setImageResource(R.drawable.book)
            }

            setupCollectionsDropDown(view, book)
        }



    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_book, container, false)
    }

    fun setupCollectionsDropDown(view: View, book: Book) {
        val dropdown = view.findViewById<AutoCompleteTextView>(R.id.dropdownCollections)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.collections.collect { collections ->
                val names = mutableListOf("Без коллекции")
                names.addAll(collections.map { it.name })

                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    names
                )

                dropdown.setAdapter(adapter)

                val currentCollectionId =
                    viewModel.getCollectionIdByBookId(book.bookId)

                val selectedIndex = collections.indexOfFirst {
                    it.collectionId == currentCollectionId
                }

                dropdown.setText(
                    if (selectedIndex == -1) names[0]
                    else names[selectedIndex + 1],
                    false
                )

                dropdown.setOnItemClickListener { _, _, position, _ ->
                    if (position == 0) {
                        viewModel.removeBookFromCollection(book.bookId)
                    } else {
                        val selected = collections[position - 1]
                        viewModel.updateBookCollection(book.bookId, selected.collectionId)
                    }
                }

            }
        }
    }
}