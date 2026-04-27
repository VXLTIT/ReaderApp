package com.example.readerapp.ui.library

import BookListAdapter
import android.app.AlertDialog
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
import com.example.readerapp.ui.library.settings.LibraryBottomSettingsFragment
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
                BookUtils.openBookInReader(requireContext(), book.bookId)
            },
            onRename = { book ->
                showRenameDialog(book)
            },
            onDelete = { book ->
                showDeleteDialog(book)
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

        setupBookList(view)
        createPickFileButton(view)
        setupSearchField(view)
        setupBtnSettings(view)
        setupListViewMode()
        setupCollectionsField(view)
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

        val addBookButton = view.findViewById<ImageView>(R.id.addBookBtn)
        addBookButton.setOnClickListener {
            pickFileLauncher.launch(BookFormat.getAllMimeTypes())
        }
    }

    private fun setupBookList(view: View) { // TODO why this fun called like that
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                setupAllBooksList(view)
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

    private fun setupSearchField(view: View) {
        val editText = view.findViewById<TextInputEditText>(R.id.searchEditText)
        editText.doOnTextChanged { text, _, _, _ ->
            onSearch(text.toString(), view)
        }
    }

    private fun onSearch(text: String, view: View) {
        lifecycleScope.launch {
            setupSearchedBookList(text, view)
        }
    }

    suspend fun setupSearchedBookList(text: String, view: View) {
        viewModel.updateSearch(text)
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

    suspend fun setupAllBooksList(view: View) {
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

    fun setupBtnSettings(view: View) {
        val btnSettings = view.findViewById<ImageView>(R.id.btnLibrarySettings)
        btnSettings.setOnClickListener {
            LibraryBottomSettingsFragment().show(childFragmentManager, "library settings")
        }
    }

    fun setupListViewMode() { // TODO animation mixes with code. Think about it.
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
                        LibraryViewMode.GRID -> GridLayoutManager(requireContext(), 6)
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

        tabLayout.addTab(tabLayout.newTab().setText("Все"))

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

    // TODO implement update collection code if you need
    private fun showCollectionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_update_two_parameters, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etFirstArg)
        val etDescription = dialogView.findViewById<EditText>(R.id.etSecondArg)

        AlertDialog.Builder(requireContext())
            .setTitle("Добавление коллекции:")
            .setView(dialogView)
            .setPositiveButton("Добавить") { _, _ ->
                val title = etTitle.text.toString()
                val description = etDescription.text.toString()
                lifecycleScope.launch {
                    viewModel.addCollection(title, description)
                }
            }
            .setNegativeButton("Отмена", null)
            .show()

    }

// TODO you need this to move to some book in scroll
    suspend fun getBookElementIndexByBookId(id: Long): Int {
        return viewModel.getBookElementIndex(id)
    }
}