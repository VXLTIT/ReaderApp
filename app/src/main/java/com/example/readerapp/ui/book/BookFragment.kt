package com.example.readerapp.ui.book

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.FullBookWithSession
import com.example.readerapp.data.repository.BookRepository
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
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
            setupTags(view, bookId)
            setupShareBtn(view, bookId)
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

    private fun setupTags(view: View, bookId: Long) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipTags)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.observeBookTags(bookId).collect { tags ->
                chipGroup.removeAllViews()

                tags.forEach { tag ->
                    val chip = Chip(requireContext()).apply {
                        text = tag.name
                        isCloseIconVisible = true
                        setOnCloseIconClickListener {
                            viewModel.removeTagFromBook(bookId, tag.tagId)
                        }
                    }
                    chipGroup.addView(chip)
                }

                val addChip = Chip(requireContext()).apply {
                    text = "+"
                    setOnClickListener {
                        showAddTagDialog(bookId)
                    }
                }
                chipGroup.addView(addChip)
            }
        }
    }

    private fun showAddTagDialog(bookId: Long) {
        viewLifecycleOwner.lifecycleScope.launch {
            combine(
                viewModel.allTags,
                viewModel.observeBookTags(bookId)
            ) { all, current ->
                all to current
            }.first { (all, _) ->
                true
            }.let { (allTags, currentTags) ->
                val currentTagIds = currentTags.map { it.tagId }.toSet()
                val availableTags = allTags.filter { it.tagId !in currentTagIds }
                val tagNames = availableTags.map { it.name }.toMutableList()

                tagNames.add(0, "+")

                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Добавить тег")
                    .setItems(tagNames.toTypedArray()) { _, which ->
                        if (which == 0) {
                            showCreateNewTagDialog(bookId)
                        } else {
                            val selectedTag = availableTags[which - 1]
                            viewModel.addTagToBook(bookId, selectedTag.tagId)
                        }
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }
        }
    }

    private fun showCreateNewTagDialog(bookId: Long) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_update_two_parameters, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etFirstArg)
        val etDescription = dialogView.findViewById<EditText>(R.id.etSecondArg)
        val errText = dialogView.findViewById<TextView>(R.id.errorText)

        etTitle.hint = "Название тега"

        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Новый тег")
            .setView(dialogView)
            .setPositiveButton("Добавить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = etTitle.text.toString()
            val description = etDescription.text.toString()

            if (name.isEmpty()) {
                errText.visibility = View.VISIBLE
                errText.text = "Название не может быть пустым"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val tagId = viewModel.createTag(name, description)
                    viewModel.addTagToBook(bookId, tagId)
                    dialog.dismiss()
                } catch (e: Exception) {
                    errText.visibility = View.VISIBLE
                    errText.text = "Тег с таким названием уже существует"
                }
            }
        }

    }

    private fun setupShareBtn(view: View, bookId: Long) {
        val shareBtn = view.findViewById<ImageView>(R.id.btnShare)

        shareBtn.setOnClickListener {
            lifecycleScope.launch {
                val bookFile = viewModel.getBookFile(bookId)

                val uri: Uri = FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.fileprovider",
                    bookFile
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/octet-stream"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(Intent.createChooser(intent, "Отправить книгу через..."))
            }
        }
    }
}