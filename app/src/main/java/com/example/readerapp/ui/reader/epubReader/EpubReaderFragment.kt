package com.example.readerapp.ui.reader.epubReader

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class EpubReaderFragment : Fragment() {

    companion object {
        fun newInstance(bookId: Long) : EpubReaderFragment {
            return EpubReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }


    private val viewModel: EpubReaderViewModel by viewModels()
    private var bookId: Long = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_epub_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showText(view)

    }

    private fun showText(view: View) {
        lifecycleScope.launch {
            val html = viewModel.getEpubHtmlByBookId(bookId)

            view.findViewById<WebView>(R.id.bookWebView).loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        }
    }

}