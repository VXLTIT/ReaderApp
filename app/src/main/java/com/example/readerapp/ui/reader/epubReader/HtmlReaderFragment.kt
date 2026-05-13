package com.example.readerapp.ui.reader.epubReader

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.ui.reader.ReaderSettingsBottomSheetFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs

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

    private var isPageLoaded = false
    private var isFirstLoad = true
    private var isRestoringProgress = false

    private val viewModel: HtmlReaderViewModel by viewModels()
    private lateinit var webView: WebView
    private var bookId: Long = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_html_reader, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initLoad(bookId)
        webView = view.findViewById(R.id.bookWebView)
        webView.settings.javaScriptEnabled = true
        observeBookContent()

        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                return !url.startsWith("https://appassets.androidplatform.net")
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                isPageLoaded = true
            }
        }

        val webSettings = webView.settings
        webSettings.blockNetworkLoads = true
        webSettings.allowContentAccess = false
        webSettings.allowFileAccess = false

        val gestureDetector = GestureDetector(
            requireContext(),
            SwipeGestureListener(webView) { updatePagesFromWebView() }
        )
        webView.setOnTouchListener { v, event ->
            val handled = gestureDetector.onTouchEvent(event)

            val isPaged = viewModel.settings.value.isPaged

            if (isPaged) {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.parent.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_MOVE -> return@setOnTouchListener true
                }
            }

            handled
        }

        webView.setOnScrollChangeListener { _, _, _, _, _ ->
            if (!viewModel.settings.value.isPaged) {
                updatePagesFromWebView()
            }
        }

        webView.evaluateJavascript("document.body.scrollWidth") {
            Log.d("WIDTH", it)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.progressLoaded.collect { loaded ->

                    if (
                        loaded &&
                        isPageLoaded &&
                        isFirstLoad
                    ) {
                        restoreProgressOnce()
                    }
                }
            }
        }
        setupReaderSettings(view)
        setupAiSummary(view)
        setupPageCounter(view)
    }

    private fun observeBookContent() {
        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.bookHtml.collect { html ->
                    if (html != null) {
                        webView.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                    }
                }
            }
        }
    }

    fun setupReaderSettings(view: View) {
        view.findViewById<Button>(R.id.readerSettingsBtn).setOnClickListener {
            ReaderSettingsBottomSheetFragment().show(
                parentFragmentManager,
                "ReaderSettings"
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
        if (webView.progress < 100 && !isPageLoaded) return

        val js = """
        (function() {
            const body = document.body;
            const html = document.documentElement;
            
            let progress = 0;
            const isCurrentlyPaged = html.style.overflow === 'hidden';
            
            if (!${isFirstLoad}) {
                if (isCurrentlyPaged) {
                    const totalWidth = body.scrollWidth - window.innerWidth;
                    progress = totalWidth > 0 ? body.scrollLeft / totalWidth : 0;
                } else {
                    const totalHeight = (html.scrollHeight || body.scrollHeight) - window.innerHeight;
                    progress = totalHeight > 0 ? window.pageYOffset / totalHeight : 0;
                }
            }
            
        
            body.style.fontSize = '${settings.fontSize}px';
            body.style.lineHeight = '${settings.lineSpacing}';
            body.style.fontFamily = '${settings.fontFamily}';
            body.style.textAlign = '${settings.alignment.name.lowercase()}';
            
            body.style.margin = '0';
            body.style.boxSizing = 'border-box';
    
            if (${settings.isPaged}) {
                html.style.height = '100%';
                html.style.width = '100%';
                html.style.overflow = 'hidden';
            
                body.style.height = '100vh';
                body.style.width = '100vw';
                
                body.style.paddingLeft = '${settings.horizontalPadding}px';
                body.style.paddingRight = '${settings.horizontalPadding}px';
                body.style.paddingTop = '20px'; 
                body.style.paddingBottom = '20px';
    
                body.style.columnWidth = '100vw';
                body.style.columnGap = '${settings.horizontalPadding * 2}px';
                body.style.webkitColumnWidth = '100vw';
                body.style.webkitColumnGap = '${settings.horizontalPadding * 2}px';
            
                body.style.overflowY = 'hidden';
                body.style.overflowX = 'scroll';
                body.style.display = 'block'; 
            } else {
                html.style.height = 'auto';
                html.style.width = 'auto';
                html.style.overflow = 'visible';
                
                body.style.paddingLeft = '${settings.horizontalPadding}px';
                body.style.paddingRight = '${settings.horizontalPadding}px';
                body.style.paddingTop = '20px';
                
                body.style.height = 'auto';
                body.style.width = 'auto';
                body.style.columnWidth = 'auto';
                body.style.webkitColumnWidth = 'auto';
                body.style.overflowX = 'visible';
                body.style.overflowY = 'visible';
                
                body.scrollLeft = 0;
                html.scrollLeft = 0;
            }
            
            void body.offsetHeight;
            
            
            if(!${isFirstLoad}) {
                if (${settings.isPaged}) {
                    const newTotalWidth = body.scrollWidth - window.innerWidth;
                    const targetScroll = progress * newTotalWidth;
                    body.scrollLeft = Math.round(targetScroll / window.innerWidth) * window.innerWidth;
                } else {
                    const newTotalHeight = (html.scrollHeight || body.scrollHeight) - window.innerHeight;
                    window.scrollTo(0, progress * newTotalHeight);
                }
            }
            
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) {
//            webView.postDelayed({
//                webView.evaluateJavascript("document.body.scrollWidth", null)
//            }, 100)
            updatePagesFromWebView()
        }
    }

    class SwipeGestureListener(
        private val webView: WebView,
        private val onPageChanged: () -> Unit
    ) : GestureDetector.SimpleOnGestureListener() {
        private val SWIPE_THRESHOLD = 100
        private val SWIPE_VELOCITY_THRESHOLD = 100
        private var isAnimating = false

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null) return false

            val diffX = e2.x - e1.x
            val diffY = e2.y - e1.y

            if (abs(diffX) > abs(diffY)) {
                if (abs(diffX) > SWIPE_THRESHOLD &&
                    abs(velocityX) > SWIPE_VELOCITY_THRESHOLD
                ) {
                    if (diffX > 0) {
                        prevPage()
                    } else {
                        nextPage()
                    }
                    return true
                }
            }
            return false
        }
        private fun nextPage() {
            Log.d("PAGE", "NEXT")
            if (isAnimating) return
            isAnimating = true

            webView.evaluateJavascript("""
                (function() {
                    const pageWidth = window.innerWidth;
                    const current = document.body.scrollLeft;
                    const nextPage = Math.round(current / pageWidth) + 1;
                    document.body.scrollLeft = nextPage * pageWidth;
                })();
                """.trimIndent()) {
                webView.evaluateJavascript("document.body.scrollLeft") { scroll ->
                    webView.postDelayed({
                        isAnimating = false
                        onPageChanged()
                    }, 300)
                }
            }
        }

        private fun prevPage() {
            Log.d("PAGE", "PREV")
            if (isAnimating) return
            isAnimating = true

            webView.evaluateJavascript("""
                (function() {
                const pageWidth = window.innerWidth;
                const current = document.body.scrollLeft;
                const prevPage = Math.round(current / pageWidth) - 1;
                document.body.scrollLeft = Math.max(0, prevPage * pageWidth);
            })();
            """.trimIndent()) {
                webView.postDelayed({
                    isAnimating = false
                    onPageChanged()
                }, 300)
            }
        }
    }

    fun getReadingProgress(callback: (Float) -> Unit) {
        val js = """
        (function() {
            const body = document.body;
            const html = document.documentElement;
            if (html.style.overflow === 'hidden') { // Paged mode
                const totalWidth = body.scrollWidth - window.innerWidth;
                return totalWidth > 0 ? body.scrollLeft / totalWidth : 0;
            } else { // Scrolling mode
                const totalHeight = (html.scrollHeight || body.scrollHeight) - window.innerHeight;
                return totalHeight > 0 ? window.pageYOffset / totalHeight : 0;
            }
        })();
    """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            val progress = result?.toFloatOrNull() ?: 0f
            callback(progress)
        }
    }

    fun setupAiSummary(view: View) {
        view.findViewById<Button>(R.id.summaryBtn).setOnClickListener {
            getReadingProgress { progress ->
                val bottomSheet = SummaryBottomSheet.newInstance(progress)
                bottomSheet.show(parentFragmentManager, "SummaryBottomSheet")
            }
        }
    }

    fun setupPageCounter(view: View) {
        val pageCounterTv = view.findViewById<TextView>(R.id.pageCounterTv)

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentPage.collect { current ->
                        updateCounterText(pageCounterTv)
                    }
                }
                launch {
                    viewModel.totalPages.collect { total ->
                        updateCounterText(pageCounterTv)
                    }
                }
            }
        }

    }

    private fun updateCounterText(textView: TextView) {
        textView.text = "${viewModel.currentPage.value} / ${viewModel.totalPages.value}"
    }

    private fun updatePagesFromWebView() {
        val js = """
            (function() {
                const body = document.body;
                const html = document.documentElement;
                let current = 0;
                let total = 0;
                let percent = 0;
                
                
                const ps = document.querySelectorAll('p[data-idx]');
                let topParagraph = ps[0];
                
                for (let p of ps) {
                    const rect = p.getBoundingClientRect();
                    if (rect.bottom > 0 && rect.right > 0) {
                        topParagraph = p;
                        break;
                    }
                }
                const index = topParagraph ? parseInt(topParagraph.getAttribute('data-idx')) : 0;
                        
                if (html.style.overflow === 'hidden') { // Paged mode
                    const pageWidth = window.innerWidth;
                    const totalWidth = body.scrollWidth;
                    current = Math.round(body.scrollLeft / pageWidth) + 1;
                    total = Math.max(1, Math.round(totalWidth / pageWidth));
                } else { // Scroll mode
                    const viewHeight = window.innerHeight;
                    const totalHeight = body.scrollHeight;
                    current = Math.round(window.pageYOffset / viewHeight) + 1;
                    total = Math.max(1, Math.round(totalHeight / viewHeight));
                }
                percent = current / total;
                
                return JSON.stringify({index: index, percent: percent, current: current, total: total});
            })();
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            if (result == null || result == "null" || result.isEmpty()) return@evaluateJavascript

            try {
                val cleanedJson = if (result.startsWith("\"") && result.endsWith("\"")) {
                    result.substring(1, result.length - 1).replace("\\\"", "\"")
                } else {
                    result
                }

                val json = org.json.JSONObject(cleanedJson)

                val index = json.getInt("index")
                val percent = json.getDouble("percent").toFloat()
                val current = json.getInt("current")
                val total = json.getInt("total")

                viewModel.updatePageInfo(current, total)
                viewModel.updateCurrentIndex(index, percent)
                if (!isRestoringProgress) {
                    viewModel.onProgressChanged(bookId, index, percent)
                }

            } catch (e: Exception) {
                Log.e("Progress", "Error parsing progress. Raw result: $result", e)
            }
        }
    }

    private fun tryScrollWithRetry(index: Int, attempts: Int = 0) {
        if (attempts > 30) {
            Log.e("ScrollDebug", "FAILED: Max attempts reached. Index $index not found or layout not ready.")
            isFirstLoad = false
            isRestoringProgress = false
            return
        }

        val jsCheck = """
            (function() {
                const target =
                    document.querySelector('p[data-idx="$index"]');

                return !!target;
        })()
        """.trimIndent()

        webView.evaluateJavascript(jsCheck) { ready ->
            if (ready == "true") {

                webView.postDelayed({
                    scrollToParagraph(index)

                    webView.postDelayed({
                        isFirstLoad = false
                        isRestoringProgress = false
                    }, 300)

                }, 200)

            } else {
                webView.postDelayed({
                    tryScrollWithRetry(index, attempts + 1)
                }, 200)
            }
        }
    }


    private fun scrollToParagraph(index: Int) {
        val js = """
        (function() {
            const target = document.querySelector('p[data-idx="$index"]');
            if (!target) return "Element not found";
    
            const isPaged = document.documentElement.style.overflow === 'hidden';
    
            if (isPaged) {
                const body = document.body;
                const pageWidth = window.innerWidth;
                
                const rect = target.getBoundingClientRect();
                const absoluteLeft = rect.left + body.scrollLeft;
                
                const pageIndex = Math.floor(absoluteLeft / pageWidth);
                body.scrollLeft = pageIndex * pageWidth;
                return "Scrolled to page " + pageIndex;
            } else {
                target.scrollIntoView({ block: 'start' });
                return "Scrolled in flow mode";
            }
        })();
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            Log.d("ScrollDebug", "Result: $result")
        }
    }

    private fun restoreProgressOnce() {
        val index = viewModel.savedParagraphIndex.value
        Log.d("IDX", "IDX: $index")
        if (index <= 0) {
            applySettings(viewModel.settings.value)
            isFirstLoad = false
            return
        }

        isRestoringProgress = true

        applySettings(viewModel.settings.value)

        tryScrollWithRetry(index)
    }


    override fun onPause() {
        super.onPause()

        viewModel.saveProgress(bookId, viewModel.savedParagraphIndex.value, viewModel.savedPercent.value)
    }




}

