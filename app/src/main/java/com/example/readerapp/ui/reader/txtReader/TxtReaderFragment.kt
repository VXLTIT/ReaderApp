package com.example.readerapp.ui.reader.txtReader

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.ui.reader.ReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class TxtReaderFragment() : Fragment() {

    lateinit var webView: WebView
    lateinit var pageModeOverlay: LinearLayout
    private var isPageMode = false
    companion object {
        fun newInstance(bookId: Long) : TxtReaderFragment {
            return TxtReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }

    private val viewModel: TxtReaderViewModel by viewModels()
    private val readerViewModel: ReaderViewModel by activityViewModels()
    private var bookId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_txt_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        webView = view.findViewById<WebView>(R.id.bookWebView)
        setupWebView(view)


        showFullText(view)
        // TODO make more smarter toggle between page and scroll mode
        pageModeOverlay = view.findViewById(R.id.pageModeOverlay)
    }

    private fun showFullText(view: View) {

        lifecycleScope.launch() {
            val text = viewModel.getTextByBookId(bookId)

            val html = """
            <html>
            <head>
                <meta charset="utf-8">
            </head>
            <body style="text-align:justify; font-size: 18px; line-height: 1.6; padding: 16px; margin: 0;">
                ${text!!.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>")}
            </body>
            </html>
        """.trimIndent()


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

    @SuppressLint("ClickableViewAccessibility")
    private fun setupWebView(view: View) {
        webView.settings.apply {
            javaScriptEnabled = false
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
        }
        webView.webViewClient = WebViewClient()

        webView.settings.javaScriptEnabled = true
        webView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }
    }
    private fun nextPage() {
        webView.evaluateJavascript(
            """
        (function() {
            const h = window.innerHeight;
            const max = document.body.scrollHeight - h;
            const y = Math.min(window.scrollY + h, max);
            window.scrollTo(0, y);
        })()
        """.trimIndent(),
            null
        )
    }

    private fun previousPage() {
        webView.evaluateJavascript(
            """
        (function() {
            const h = window.innerHeight;
            const y = Math.max(window.scrollY - h, 0);
            window.scrollTo(0, y);
        })()
        """.trimIndent(),
            null
        )
    }

     fun togglePageMode() {
         // TODO fix the problem with views(text can't be selected)
        isPageMode = !isPageMode
        if (isPageMode) {
            enablePageMode()
        } else {
            disablePageMode()
        }
    }


    private fun enablePageMode() {
        webView.evaluateJavascript(
            """
            (function() {
                document.body.style.overflow = 'hidden';
                document.documentElement.style.overflow = 'hidden';
            })()
            """.trimIndent(),
            null
        )

        pageModeOverlay.visibility = View.VISIBLE

        view?.findViewById<View>(R.id.page_left)?.setOnClickListener { previousPage() }
        view?.findViewById<View>(R.id.page_right)?.setOnClickListener { nextPage() }
    }

    private fun disablePageMode() {
        webView.evaluateJavascript(
            """
        (function() {
            document.body.style.overflow = 'auto';
            document.documentElement.style.overflow = 'auto';
        })()
        """.trimIndent(),
            null
        )

        pageModeOverlay.visibility = View.GONE
    }



    private suspend fun getCurrentScrollProgress(): Float = suspendCoroutine { cont ->
        webView.evaluateJavascript(
            "(function() { return (window.scrollY / (document.body.scrollHeight - window.innerHeight)) || 0; })()",
            { result ->
                val progress = result?.toFloatOrNull() ?: 0f
                cont.resume(progress.coerceIn(0f, 1f))
            }
        )
    }
}