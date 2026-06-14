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
import android.widget.TextView
import androidx.core.view.postDelayed
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.ui.reader.ReaderSettingsBottomSheetFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.abs
import androidx.core.view.isVisible
import androidx.core.graphics.toColorInt
import com.example.readerapp.ui.reader.ReaderUtils
import com.example.readerapp.ui.reader.TocBottomSheetFragment

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class HtmlReaderFragment : Fragment() {

    companion object {
        fun newInstance(bookId: Long) : HtmlReaderFragment {
            return HtmlReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }

    private var isPageLoaded = false

    private val viewModel: HtmlReaderViewModel by activityViewModels()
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
        observeBookContent()

        webView = view.findViewById(R.id.bookWebView)
        webView.settings.javaScriptEnabled = true

        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false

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
        setupReaderSettings(view)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                return !url.startsWith("https://appassets.androidplatform.net")
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                isPageLoaded = true

                val savedIndex = viewModel.savedParagraphIndex.value
                applySettings(viewModel.settings.value, savedIndex)

                webView.post {
                    if (viewModel.settings.value.isPaged) {
                        webView.evaluateJavascript("document.body.scrollWidth") { widthResult ->
                            if (widthResult != null && widthResult != "0") {
                                updatePagesFromWebView()
                                viewModel.setCalculationComplete(true)
                            }
                        }
                    } else {
                        updatePagesFromWebView()
                    }
                }
            }
        }

        setupUi(view)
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
        view.findViewById<View>(R.id.readerSettingsBtn).setOnClickListener {
            ReaderSettingsBottomSheetFragment().show(
                parentFragmentManager,
                "ReaderSettings"
            )
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { settings ->
                    if (isPageLoaded && viewModel.isCalculated.value == true) {
                        Log.d("SettingsDebug", "Settings collected after load, applying...")
                        applySettings(settings)
                    }
                }
            }
        }
    }

    private fun applySettings(settings: ReaderSettings, scrollToIndex: Int = -1) {
        if (webView.progress < 100 && !isPageLoaded) return
        //saveProgressIndex()

        val js = """
        (function() {
            const body = document.body;
            const html = document.documentElement;
            
            let progress = 0;
            const isCurrentlyPaged = html.style.overflow === 'hidden';
            
            if (isCurrentlyPaged) {
                const totalWidth = body.scrollWidth - window.innerWidth;
                progress = totalWidth > 0 ? body.scrollLeft / totalWidth : 0;
            } else {
                const totalHeight = (html.scrollHeight || body.scrollHeight) - window.innerHeight;
                progress = totalHeight > 0 ? window.pageYOffset / totalHeight : 0;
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
            body.style.margin = '0'; 
            
            void body.offsetHeight;
            
            
            if (${settings.isPaged}) {
                const newTotalWidth = body.scrollWidth - window.innerWidth;
                const targetScroll = progress * newTotalWidth;
                body.scrollLeft = Math.round(targetScroll / window.innerWidth) * window.innerWidth;
            } else {
                const newTotalHeight = (html.scrollHeight || body.scrollHeight) - window.innerHeight;
                window.scrollTo(0, progress * newTotalHeight);
            }
            
            return body.scrollWidth;
            })();
        """.trimIndent()
        webView.evaluateJavascript(js) { widthResult ->
            if (widthResult != null && widthResult != "0") {

                webView.post {
                    if (scrollToIndex > 0) {
                        scrollToParagraph(scrollToIndex)
                    }

                    updatePagesFromWebView()

                    viewModel.setCalculationComplete(true)
                }
            }

        }
    }

    private fun updatePagesFromWebView() {
        val js = """
            (function() {
                const body = document.body;
                const html = document.documentElement;
                let current = 0;
                let total = 0;
                
                if (html.style.overflow === 'hidden') { // Paged mode
                    const pageWidth = window.innerWidth;

                    const scrollLeft = Math.max(
                        body.scrollLeft,
                        html.scrollLeft,
                        window.pageXOffset || 0
                    );
                    const scrollWidth = Math.max(
                        body.scrollWidth,
                        html.scrollWidth
                    );

                    const maxScrollLeft = Math.max(0, scrollWidth - pageWidth);

                    total = Math.max(
                        1,
                        Math.round(maxScrollLeft / pageWidth) + 1
                    );

                    current = Math.round(scrollLeft / pageWidth) + 1;
                } else { // Scroll mode
                    const viewHeight = window.innerHeight;
                    const totalHeight = body.scrollHeight;
                    current = Math.round(window.pageYOffset / viewHeight) + 1;
                    total = Math.max(1, Math.ceil(totalHeight / viewHeight));
                }
                
                if (current > total) current = total;
                if (current < 1) current = 1;
            
                return current + "," + total;
            })();
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            val parts = result?.replace("\"", "")?.split(",")
            if (parts?.size == 2) {
                val current = parts[0].toIntOrNull() ?: 1
                val total = parts[1].toIntOrNull() ?: 1
                viewModel.updatePageInfo(current, total)
            }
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
                    }, 500)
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
                webView.evaluateJavascript("document.body.scrollLeft") { scroll ->
                    webView.postDelayed({
                        isAnimating = false
                        onPageChanged()
                    }, 500)
                }
            }
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            toggleControls()
            return true
        }

        private fun toggleControls() {
            val controls = webView.rootView.findViewById<View>(R.id.readerControls)
            val pageCounter = webView.rootView.findViewById<View>(R.id.pageCounterTv)

            val isVisible = controls.isVisible

            if (isVisible) {
                controls.animate().alpha(0f).setDuration(200).withEndAction {
                    controls.visibility = View.GONE
                }
                pageCounter.animate().alpha(0f).setDuration(200).withEndAction {
                    pageCounter.visibility = View.GONE
                }
            } else {
                controls.visibility = View.VISIBLE
                pageCounter.visibility = View.VISIBLE
                controls.animate().alpha(1f).setDuration(200).start()
                pageCounter.animate().alpha(0.6f).setDuration(200).start() // 0.6 так как у вас в XML alpha=0.6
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
        view.findViewById<View>(R.id.summaryBtn).setOnClickListener {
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


    private fun scrollToParagraph(index: Int) {
        val js = """
        (function() {
            const target = document.querySelector('[data-idx="$index"]');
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

    fun saveProgressIndex() {
        if (viewModel.isCalculated.value == false) {
            Log.d("Progress", "Save blocked: book is not fully loaded and positioned yet")
            return
        }
        Log.d("Progress", "saveProgressIndex called")

        val js = """
        (function() {
            const ps = document.querySelectorAll('[data-idx]');
            if (ps.length === 0) return JSON.stringify({ index: 0, percent: 0 });

            const isPaged = document.documentElement.style.overflow === 'hidden' || document.body.style.overflowX === 'scroll';
        
            let topParagraph = ps[0];

            for (let p of ps) {
                const rect = p.getBoundingClientRect();
    
                if (isPaged) {
                    if (rect.right > 10 && rect.left < window.innerWidth - 10) {
                        topParagraph = p;
                        break;
                    }
                } else {
                    if (rect.bottom > 10 && rect.top < window.innerHeight - 10) {
                        topParagraph = p;
                        break;
                    }
                }
            }

            const index = topParagraph
                ? parseInt(topParagraph.getAttribute('data-idx'))
                : 0;

            return JSON.stringify({
                index: index,
                percent: 0
            });
        })()
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            Log.d("Progress", "RAW RESULT = $result")

            if (result.isNullOrEmpty() || result == "null") {
                Log.d("Progress", "Result is null")
                return@evaluateJavascript
            }

            try {
                val cleanedJson =
                    if (result.startsWith("\"") && result.endsWith("\"")) {
                        result.substring(1, result.length - 1)
                            .replace("\\\"", "\"")
                    } else {
                        result
                    }

                Log.d("Progress", "CLEANED = $cleanedJson")

                val json = JSONObject(cleanedJson)

                val index = json.getInt("index")
                val percent = json.getDouble("percent").toFloat()

                Log.d("Progress", "index=$index")

                viewModel.saveProgress(bookId, index, percent)
            } catch (e: Exception) {
                Log.e("Progress", "Error parsing progress. Raw result: $result", e)
            }
        }
    }

    private var progressJob: Job? = null

    override fun onResume() {
        super.onResume()

        progressJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(500)
                saveProgressIndex()
            }
        }
    }

    private fun setupUi(view: View) {
        val btnBack = view.findViewById<View>(R.id.btnBack)

        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        val controls = view.findViewById<View>(R.id.readerControls)
        val pageCounter = view.findViewById<View>(R.id.pageCounterTv)
        pageCounter.setOnClickListener {
            val totalPages = viewModel.totalPages.value
            ReaderUtils.showGoToPageDialog(requireContext(), totalPages) { currentPage ->
                scrollToPage(currentPage - 1)
            }
        }

        val tocBtn = view.findViewById<View>(R.id.tocBtn)
        lifecycleScope.launch {
            if (viewModel.isHasTableOfContent(bookId))
                tocBtn.setOnClickListener {
                    Log.d("TOC", viewModel.toc.value.toString())

                    val tocFragment = TocBottomSheetFragment()
                    tocFragment.onChapterSelected = { paragraphIndex ->
                        scrollToParagraph(paragraphIndex)
                    }
                    tocFragment.show(parentFragmentManager, "TOC_TAG")
                }
            else
                tocBtn.visibility = View.GONE
        }
        val isNight = (resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        if (isNight) {
            val darkGlass = android.content.res.ColorStateList.valueOf(
                "#CC222222".toColorInt()
            )
            val whiteTint = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)

            btnBack.backgroundTintList = darkGlass
            btnBack.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBack).iconTint = whiteTint

            view.findViewById<com.google.android.material.button.MaterialButton>(R.id.readerSettingsBtn).apply {
                backgroundTintList = darkGlass
            }
            view.findViewById<com.google.android.material.button.MaterialButton>(R.id.summaryBtn).apply {
                backgroundTintList = darkGlass
            }
            tocBtn.apply {
                backgroundTintList = darkGlass
            }
        }

        view.postDelayed(3000) {
            if (isAdded) {
                controls.animate().alpha(0f).setDuration(500).withEndAction {
                    controls.visibility = View.GONE
                    pageCounter.visibility = View.GONE
                }
            }
        }
    }
    override fun onDestroyView() {
        progressJob?.cancel()
        super.onDestroyView()
    }

    override fun onPause() {
        super.onPause()
        //Log.d("Progress", "OnPause")
        if (viewModel.isCalculated.value == true) {
            saveProgressIndex()
        }
    }

    private fun scrollToPage(currentPage: Int) {
        val js = """
        (function() {

            const isPaged = document.documentElement.style.overflow === 'hidden';
            const body = document.body;

            if (isPaged) {
                const pageWidth = window.innerWidth;
                
                const targetScrollLeft = $currentPage * pageWidth;

                body.scrollLeft = targetScrollLeft;
                return "Scrolled to page " + $currentPage;
            } else {
                const pageHeight = window.innerHeight;
                const targetScrollTop = $currentPage * pageHeight;
                
                body.scrollTop = targetScrollTop;
                return "Scrolled in flow mode to " + $currentPage;
            }
        })();
        """.trimIndent()

        webView.evaluateJavascript(js) { result ->
            Log.d("ScrollDebug", "Result: $result")
        }
    }

}

