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
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.BookUtils
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BookFragment : Fragment() {

    companion object {
        fun newInstance() = BookFragment()
    }
    private val viewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            titleTV.text = book.book.title

            if (book.authors.isEmpty()) {
                authorsTV.text = getString(R.string.no_authors)
            } else {
                authorsTV.text = book.authors.joinToString(separator = ", ") { author ->
                    author.fullName
                }
            }

            if (book.book.description.isNullOrEmpty()) {
                descriptionTV.text = getString(R.string.no_description)
            } else {
                descriptionTV.text = book.book.description
            }


            if (!book.book.coverPath.isNullOrEmpty()) {
                val coverFile = viewModel.getCoverFullPath(book.book.coverPath)
                val bitmap = BitmapFactory.decodeFile(coverFile) // TODO You need to use Glide here(probably)
                bookCover.setImageBitmap(bitmap)
            } else {
                bookCover.setImageResource(R.drawable.book_cover)
            }

            view.findViewById<View>(R.id.btnRead).setOnClickListener {
                BookUtils.openBookInReader(requireContext(), bookId)
            }

            setupCollectionsDropDown(view, book.book)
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
        val dropdownText = view.findViewById<TextView>(R.id.dropdownCollections)
        val collectionContainer = view.findViewById<View>(R.id.collectionDropdownLayout)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.collections.collect { collections ->
                val names = mutableListOf(getString(R.string.without_collection))
                names.addAll(collections.map { it.name })

                val currentCollectionId = viewModel.getCollectionIdByBookId(book.bookId)
                val selectedIndex = collections.indexOfFirst { it.collectionId == currentCollectionId }

                dropdownText.text = if (selectedIndex == -1) names[0] else collections[selectedIndex].name

                collectionContainer.setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setTitle(getString(R.string.select_collection))
                        .setItems(names.toTypedArray()) { _, which ->
                            dropdownText.text = names[which]

                            if (which == 0) {
                                viewModel.removeBookFromCollection(book.bookId)
                            } else {
                                val selected = collections[which - 1]
                                viewModel.updateBookCollection(book.bookId, selected.collectionId)
                            }
                        }
                        .show()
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
                        setCloseIconTintResource(R.color.purple_500)

                        shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                            .setAllCornerSizes(24f)
                            .build()

                        updateChipStyle(this, isChecked = true)

                        setOnCloseIconClickListener {
                            viewModel.removeTagFromBook(bookId, tag.tagId)
                        }
                    }
                    chipGroup.addView(chip)
                }

                val addChip = Chip(requireContext()).apply {
                    text = context.getString(R.string.plus_tag)
                    isCheckable = false

                    val isNight = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                            android.content.res.Configuration.UI_MODE_NIGHT_YES

                    closeIconTint = android.content.res.ColorStateList.valueOf(
                        if (isNight) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    )
                    shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                        .setAllCornerSizes(24f)
                        .build()

                    updateChipStyle(this, isChecked = false)

                    setOnClickListener {
                        showAddTagDialog(bookId)
                    }
                }
                chipGroup.addView(addChip)
            }
        }
    }

    private fun updateChipStyle(chip: Chip, isChecked: Boolean) {
        val context = chip.context
        val isNight = (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        if (isChecked) {
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.purple_500)
            )
            chip.setTextColor(if (isNight) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            chip.chipStrokeWidth = 0f
        } else {
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_background)
            )
            chip.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.secondary_text))
            chip.chipStrokeColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_stroke)
            )
            chip.chipStrokeWidth = 3f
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
                val tagNames = mutableListOf(getString(R.string.create_new_tag))
                tagNames.addAll(availableTags.map { it.name })

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.select_tag))
                    .setItems(tagNames.toTypedArray()) { _, which ->
                        if (which == 0) {
                            showCreateNewTagDialog(bookId)
                        } else {
                            val selectedTag = availableTags[which - 1]
                            viewModel.addTagToBook(bookId, selectedTag.tagId)
                        }
                    }
                    .show()
            }
        }
    }

    private fun showCreateNewTagDialog(bookId: Long) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_update_two_parameters, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etFirstArg)
        val etDescription = dialogView.findViewById<EditText>(R.id.etSecondArg)
        val errText = dialogView.findViewById<TextView>(R.id.errorText)

        etTitle.hint = getString(R.string.tag_hint_name)
        etDescription.hint = getString(R.string.tag_hing_description)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.new_tag))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.create), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()

        dialog.show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isEmpty()) {
                errText.visibility = View.VISIBLE
                errText.text = getString(R.string.input_tag_name)
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val tagId = viewModel.createTag(name, description)
                    viewModel.addTagToBook(bookId, tagId)
                    dialog.dismiss()
                } catch (e: Exception) {
                    errText.visibility = View.VISIBLE
                    errText.text = getString(R.string.tag_is_already_exist)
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

                startActivity(Intent.createChooser(intent, getString(R.string.send_book_via)))
            }
        }
    }
}