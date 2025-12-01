package com.example.readerapp.ui.reader.epubReader

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.view.GestureDetector
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.ui.reader.ReaderViewModel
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
    private val readerViewModel: ReaderViewModel by activityViewModels()
    private lateinit var webView: WebView
    private var bookId: Long = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_epub_reader, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showText(view)

        webView = view.findViewById(R.id.bookWebView)
        webView.settings.javaScriptEnabled = true
        webView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false // возвращаем false чтобы WebView продолжал обрабатывать скролл и прочее
        }

    }

    private fun showText(view: View) {
        lifecycleScope.launch {
            val html = viewModel.getEpubHtmlByBookId(bookId)

            view.findViewById<WebView>(R.id.bookWebView).loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        }
    }

    private val gestureDetector by lazy {
        GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                readerViewModel.toggleToolbarEvent.postValue(Unit)
                return true
            }
        })
    }

}