package com.example.readerapp.ui.reader.pdfReader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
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
        setupPdfView(view)
    }

    private fun setupPdfView(view: View) {
        val pdfView = view.findViewById<PDFView>(R.id.pdfView)
        lifecycleScope.launch {
            val pdfFile = viewModel.getFileByBookId(bookId)
            pdfView
                .fromFile(pdfFile)
                .enableSwipe(true)
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)
                .load()
        }


    }
}