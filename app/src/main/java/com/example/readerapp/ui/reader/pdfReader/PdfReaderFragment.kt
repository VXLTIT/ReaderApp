package com.example.readerapp.ui.reader.pdfReader

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.ui.reader.ReaderUtils
import com.github.barteksc.pdfviewer.PDFView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class PdfReaderFragment : Fragment() {

    companion object {
        fun newInstance(bookId: Long): PdfReaderFragment {
            return PdfReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }

    private var bookId: Long = -1
    private var pdfView: PDFView? = null
    private var pageCounter: TextView? = null

    private val viewModel: PdfReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_pdf_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pdfView = view.findViewById(R.id.pdfView)

        setupPageCounter(view)
        setupNavigation(view)
        setupReaderSettings(view)
    }

    private fun setupPdfView(view: View, settings: ReaderSettings) {
        val pdfView = this.pdfView ?: return
        lifecycleScope.launch {
            val pdfFile = viewModel.getFileByBookId(bookId)

            val currentPage = pdfView.currentPage
            pdfView
                .fromFile(pdfFile)
                .enableSwipe(true)
                .swipeHorizontal(settings.isPaged)
                .pageSnap(settings.isPaged)
                .autoSpacing(settings.isPaged)
                .pageFling(settings.isPaged)
                .enableDoubletap(true)
                .defaultPage(if (currentPage > 0) currentPage else 0)
                .onPageChange { page, pageCount ->
                    pageCounter?.text = "${page + 1} / $pageCount"
                }
                .load()
        }
    }

    private fun setupNavigation(view: View) {
        val btnBack = view.findViewById<View>(R.id.btnBack)
        btnBack?.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupReaderSettings(view: View) {
        val settingsBtn = view.findViewById<View>(R.id.readerSettingsBtn)
        settingsBtn.setOnClickListener {
            PdfSettingsBottomSheetFragment().show(
                parentFragmentManager,
                "Pdf settings"
            )
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { settings ->
                    applySettings(settings)
                }
            }
        }
    }

    private fun applySettings(settings: ReaderSettings) {
        view?.let { setupPdfView(it, settings) }
    }

    private fun setupPageCounter(view: View) {
        pageCounter = view.findViewById(R.id.pageCounterTv)
        pageCounter = view.findViewById(R.id.pageCounterTv)
        pageCounter?.setOnClickListener {
            val total = pdfView?.pageCount ?: 0
            ReaderUtils.showGoToPageDialog(requireContext(), total) { targetPage ->
                pdfView?.jumpTo(targetPage - 1)
            }
        }
    }

}