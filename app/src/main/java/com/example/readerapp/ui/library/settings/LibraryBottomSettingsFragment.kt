package com.example.readerapp.ui.library.settings

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.activityViewModels
import com.example.readerapp.R
import com.example.readerapp.domain.model.BookSort
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.ui.library.LibraryViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class LibraryBottomSettingsFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = LibraryBottomSettingsFragment()
    }

    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRadioButtons(view)
    }


    fun setupRadioButtons(view: View) {

        // TODO replace radioButton events with radioGroup Event

        view.findViewById<View>(R.id.list_mode).setOnClickListener {
            viewModel.setViewMode(LibraryViewMode.LIST)
        }

        view.findViewById<View>(R.id.grid_mode).setOnClickListener {
            viewModel.setViewMode(LibraryViewMode.GRID)
        }

        view.findViewById<View>(R.id.sortByNameDESC).setOnClickListener {
            viewModel.updateSort(BookSort.TITLE_ASC)
        }

        view.findViewById<View>(R.id.sortByNameASC).setOnClickListener {
            viewModel.updateSort(BookSort.TITLE_DESC)
        }

        view.findViewById<RadioButton>(R.id.sortNewest).setOnClickListener {
            viewModel.updateSort(BookSort.DATE_DESC)
        }

        view.findViewById<RadioButton>(R.id.sortOldest).setOnClickListener {
            viewModel.updateSort(BookSort.DATE_ASC)
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_library_bottom_settings, container, false)
    }
}