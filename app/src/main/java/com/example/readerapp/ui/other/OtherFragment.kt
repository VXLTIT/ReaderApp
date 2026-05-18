package com.example.readerapp.ui.other

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.isGone
import com.example.readerapp.AboutAppFragment
import com.example.readerapp.R
import com.example.readerapp.ui.export.ExportFragment
import com.example.readerapp.ui.opds.OpdsCatalogFragment
import com.example.readerapp.ui.opds.OpdsFragment
import com.example.readerapp.ui.readingStats.ReadingTimeFragment
import com.example.readerapp.ui.settings.SettingsFragment
import com.example.readerapp.ui.storageinfo.StorageInfoFragment
import com.google.android.material.card.MaterialCardView

class OtherFragment : Fragment() {

    companion object {
        fun newInstance() = OtherFragment()
    }

    private val viewModel: OtherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_other, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val settingsBtn = view.findViewById<LinearLayout>(R.id.settingsBtn)

        settingsBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, SettingsFragment())
                .addToBackStack(null)
                .commit()
        }

        val readingTimeBtn = view.findViewById<LinearLayout>(R.id.btnReadingTime)
        readingTimeBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, ReadingTimeFragment())
                .addToBackStack(null)
                .commit()
        }

        val opdsBtn = view.findViewById<LinearLayout>(R.id.opdsBtn)
        opdsBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, OpdsCatalogFragment())
                .addToBackStack(null)
                .commit()
        }

        val storageBtn = view.findViewById<LinearLayout>(R.id.storageInfoBtn)
        storageBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, StorageInfoFragment())
                .addToBackStack(null)
                .commit()
        }

        val exportBtn = view.findViewById<LinearLayout>(R.id.btnExport)
        exportBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, ExportFragment())
                .addToBackStack(null)
                .commit()
        }

        val aboutBtn = view.findViewById<LinearLayout>(R.id.btnAbout)
        aboutBtn.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, AboutAppFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}