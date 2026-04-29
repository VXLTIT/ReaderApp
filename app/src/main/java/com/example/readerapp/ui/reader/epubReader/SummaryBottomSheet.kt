package com.example.readerapp.ui.reader.epubReader

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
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

    private val viewModel: EpubReaderViewModel by activityViewModels()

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
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar) // Добавьте его в xml

        textView.text = "Анализирую текст..."
        progressBar?.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            val textToSummarize = viewModel.getTextForSummary(currentProgress)
            if (textToSummarize.isNotBlank()) {
                val summary = viewModel.getAiSummaryRecent(textToSummarize)
                textView.text = summary ?: "Не удалось создать пересказ"
            } else {
                textView.text = "Текст для пересказа не найден"
            }
            progressBar?.visibility = View.GONE
        }


    }
}