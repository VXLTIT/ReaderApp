package com.example.readerapp.ui.storageinfo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.readerapp.domain.model.BookMemoryItem

class MemoryBarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private var items: List<BookMemoryItem> = emptyList()
    private val paint = Paint()

    fun setItems(newItems: List<BookMemoryItem>) {
        items = newItems
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (items.isEmpty()) return

        val total = items.sumOf { it.sizeBytes }.toFloat()
        if (total == 0f) return

        var startX = 0f

        items.forEachIndexed { index, item ->
            val ratio = item.sizeBytes / total
            val segmentWidth = width * ratio

            paint.color = item.color
            val endX = if (index == items.lastIndex) {
                width.toFloat()
            } else {
                startX + segmentWidth
            }

            canvas.drawRect(startX, 0f, endX, height.toFloat(), paint)
            startX = endX
        }
    }
}