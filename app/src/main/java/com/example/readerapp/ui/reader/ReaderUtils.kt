package com.example.readerapp.ui.reader

import android.content.Context
import android.text.InputType
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

object ReaderUtils {
    fun showGoToPageDialog(
        context: Context,
        totalPages: Int,
        onPageSelected: (Int) -> Unit
    ) {
        if (totalPages <= 0) return

        val builder = MaterialAlertDialogBuilder(context)
        builder.setTitle("Перейти к странице")
        builder.setMessage("Введите номер страницы (1 - $totalPages)")

        val inputLayout = TextInputLayout(context).apply {
            setPadding(40, 20, 40, 0)
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            hint = "Номер страницы"
        }

        val input = TextInputEditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        inputLayout.addView(input)
        builder.setView(inputLayout)

        builder.setPositiveButton("Перейти") { dialog, _ ->
            val pageText = input.text.toString()
            if (pageText.isNotEmpty()) {
                val pageNum = pageText.toInt()
                if (pageNum in 1..totalPages) {
                    onPageSelected(pageNum)
                } else {
                    Toast.makeText(context, "Страница вне диапазона", Toast.LENGTH_SHORT).show()
                }
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Отмена") { dialog, _ -> dialog.cancel() }
        builder.show()
    }
}