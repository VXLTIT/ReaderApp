package com.example.readerapp.ui.library.settings

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.readerapp.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class LibraryBottomSettingsFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = LibraryBottomSettingsFragment()
    }

    private val viewModel: LibraryBottomSettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_library_bottom_settings, container, false)
    }
}