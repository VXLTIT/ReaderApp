package com.example.readerapp.ui.other

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.isGone
import com.example.readerapp.R
import com.example.readerapp.ui.readingStats.ReadingTimeFragment
import com.google.android.material.card.MaterialCardView

class OtherFragment : Fragment() {

    companion object {
        fun newInstance() = OtherFragment()
    }

    private val viewModel: OtherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_other, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val settingsBtn = view.findViewById<MaterialCardView>(R.id.settingsBtn)
        val settingsContainer = view.findViewById<LinearLayout>(R.id.settingsContainer)

        settingsBtn.setOnClickListener {
            if (settingsContainer.isGone) {
                settingsContainer.visibility = View.VISIBLE
                settingsContainer.alpha = 0f
                settingsContainer.animate()
                    .alpha(1f)
                    .setDuration(250)
                    .start()
            } else {
                settingsContainer.animate()
                    .alpha(0f)
                    .setDuration(250)
                    .withEndAction {
                        settingsContainer.visibility = View.GONE
                    }
                    .start()

            }

            val readingTimeBtn = view.findViewById<MaterialCardView>(R.id.btnReadingTime)
            readingTimeBtn.setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, ReadingTimeFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }
    }
}