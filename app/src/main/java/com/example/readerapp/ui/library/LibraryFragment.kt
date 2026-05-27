package com.example.readerapp.ui.library

import BookListAdapter
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.transition.ChangeBounds
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.registerForActivityResult
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.BookUtils
import com.example.readerapp.R
import com.example.readerapp.data.model.Book
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.ui.book.BookFragment
import com.example.readerapp.ui.library.settings.CollectionsBottomSheet
import com.example.readerapp.ui.library.settings.LibraryBottomSettingsFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BookListAdapter
    private val viewModel: LibraryViewModel by activityViewModels()

    private lateinit var pickFolderLauncher: ActivityResultLauncher<Uri?>
    private lateinit var pickMultipleFilesLauncher: ActivityResultLauncher<Array<String>>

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
                BookUtils.openBookInReader(requireContext(), book.bookId)
            },
            onRename = { book ->
                showRenameDialog(book)
            },
            onDelete = { book ->
                showDeleteDialog(book.bookId, book.title)
            },
            onOpenBookDetails = { book ->

                val fragment = BookFragment().apply {
                    arguments = Bundle().apply {
                        putLong("bookId", book.bookId)
                    }
                }

                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@LibraryFragment.adapter
        }

        setupBookListObserver(view)
        setupAddButton(view)
        setupSearchField(view)
        setupBtnSettings(view)
        setupListViewMode()
        setupCollectionsField(view)
    }


    private fun showDeleteDialog(bookId: Long, title: String) {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_book))
            .setMessage(getString(R.string.you_sure_you_want_delete, title))
            .setPositiveButton(getString(R.string.remove)) { _, _ ->
                lifecycleScope.launch {
                    viewModel.deleteBookById(bookId)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun setupAddButton(view: View) {
        pickMultipleFilesLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                viewModel.importBooks(uris)
            }
        }

        pickFolderLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            uri?.let { viewModel.importFolder(it) }
        }

        val addBookButton = view.findViewById<ImageView>(R.id.addBookBtn)
        addBookButton.setOnClickListener {
            showImportOptionsDialog()
        }
    }

    private fun setupBookListObserver(view: View) {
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

    private fun showImportOptionsDialog() {
        val options = arrayOf(getString(R.string.select_files_or_zip),
            getString(R.string.select_directory))

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.add_books))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val mimeTypes = BookFormat.getAllMimeTypes()
                        pickMultipleFilesLauncher.launch(mimeTypes)
                    }
                    1 -> pickFolderLauncher.launch(null)
                }
            }
            .show()
    }

    private fun showRenameDialog(book: Book) {
        val container = android.widget.FrameLayout(requireContext())
        val layoutParams = android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val margin = (24 * resources.displayMetrics.density).toInt()
        layoutParams.setMargins(margin, (8 * resources.displayMetrics.density).toInt(), margin, 0)

        val inputLayout = com.google.android.material.textfield.TextInputLayout(
            requireContext(),
            null
        ).apply {
            boxBackgroundMode = com.google.android.material.textfield.TextInputLayout.BOX_BACKGROUND_OUTLINE
            setBoxCornerRadii(12f, 12f, 12f, 12f)
            hint = getString(R.string.book_name)
        }

        val editText = com.google.android.material.textfield.TextInputEditText(inputLayout.context).apply {
            setText(book.title)
            setSelectAllOnFocus(true)
        }

        inputLayout.addView(editText)
        container.addView(inputLayout, layoutParams)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.rename))
            .setView(container)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val newTitle = editText.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    lifecycleScope.launch {
                        viewModel.renameBook(book, newTitle)
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun setupSearchField(view: View) {
        val editText = view.findViewById<TextInputEditText>(R.id.searchEditText)
        editText.doOnTextChanged { text, _, _, _ ->
            viewModel.updateSearch(text.toString())
        }
    }

    fun setupBtnSettings(view: View) {
        val btnSettings = view.findViewById<ImageView>(R.id.btnLibrarySettings)
        btnSettings.setOnClickListener {
            LibraryBottomSettingsFragment().show(childFragmentManager, "library settings")
        }
    }

    fun setupListViewMode() {
        viewModel.viewMode.observe(viewLifecycleOwner) { mode ->

            val transition = ChangeBounds().apply {
                duration = 300
            }

            recyclerView.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction {
                    TransitionManager.beginDelayedTransition(recyclerView, transition)

                    recyclerView.layoutManager = when (mode) {
                        LibraryViewMode.GRID -> GridLayoutManager(requireContext(), calculateSpanCount())
                        LibraryViewMode.LIST -> LinearLayoutManager(requireContext())
                    }
                    adapter.viewMode = mode

                    recyclerView.animate()
                        .alpha(1f)
                        .setDuration(150)
                        .start()
                }
                .start()

        }

    }

    private fun calculateSpanCount(): Int {
        val displayMetrics = resources.displayMetrics
        val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
        val columnWidthDp = 120
        return (screenWidthDp / columnWidthDp).toInt().coerceAtLeast(2)
    }

    private fun setupCollectionsField(view: View) {
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.collections.collect { collections ->
                setupTabs(collections, view, tabLayout)

                val selectedId = viewModel.selectedCollectionId.firstOrNull()
                val index = collections.indexOfFirst { it.collectionId == selectedId }
                tabLayout.getTabAt(if (index == -1) 0 else index + 1)?.select()
            }
        }
        setupAddCollectionBtn(view)
    }

    fun setupTabs(collections: List<com.example.readerapp.data.model.Collection>,
                  view: View,
                  tabLayout: TabLayout) {

        tabLayout.clearOnTabSelectedListeners()
        tabLayout.removeAllTabs()

        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.All)))

        collections.forEach { collection ->
            tabLayout.addTab(
                tabLayout.newTab().setText(collection.name)
            )
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if (tab.position == 0) {
                    viewModel.selectCollection(null)
                } else {
                    val collection = collections[tab.position - 1]
                    viewModel.selectCollection((collection.collectionId))
                }
            }

            override fun onTabReselected(p0: TabLayout.Tab?) {}
            override fun onTabUnselected(p0: TabLayout.Tab?) {}
        })
    }

    private fun setupAddCollectionBtn(view: View) {
        val addCollectionBtn = view.findViewById<ImageView>(R.id.addCollectionBtn)
        addCollectionBtn.setOnClickListener {
            showCollectionDialog()
        }
    }

    private fun showCollectionDialog() {
        CollectionsBottomSheet().show(parentFragmentManager, "collections")
    }

// TODO you need this to move to some book in scroll
//    suspend fun getBookElementIndexByBookId(id: Long): Int {
//        return viewModel.getBookElementIndex(id)
//    }
}