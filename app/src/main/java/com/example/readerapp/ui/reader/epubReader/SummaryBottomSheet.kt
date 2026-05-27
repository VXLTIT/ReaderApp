package com.example.readerapp.ui.reader.epubReader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SummaryBottomSheet : BottomSheetDialogFragment() {

    companion object {
        fun newInstance(progress: Float) = SummaryBottomSheet().apply {
            arguments = Bundle().apply {
                putFloat("progress", progress)
            }
        }
    }

    private val viewModel: HtmlReaderViewModel by activityViewModels()

    private var currentProgress: Float = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentProgress = arguments?.getFloat("progress") ?: 0f
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_summary_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textView = view.findViewById<TextView>(R.id.summaryTextView)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        textView.text = getString(R.string.analyzing_text)
        progressBar?.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            val textToSummarize = viewModel.getTextForSummary(currentProgress)
            if (textToSummarize.isNotBlank()) {
                val summary = viewModel.getAiSummaryRecent(textToSummarize)
                textView.text = summary ?: getString(R.string.cant_create_summary)
            } else {
                textView.text = getString(R.string.text_for_summary_not_found)
            }
            progressBar?.visibility = View.GONE
        }


    }
}