package com.example.joyersapplication

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.method.ScrollingMovementMethod
import android.text.style.ForegroundColorSpan
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import androidx.core.view.isVisible

class Intern : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.joyline_1)

        val rootLayout = findViewById<View>(R.id.rootLayout)
        val collapsedLayout = findViewById<View>(R.id.collapsedLayout)
        val collapsedText = findViewById<TextView>(R.id.collapsedText)
        val readAll = findViewById<TextView>(R.id.readAll)
        val editableText = findViewById<EditText>(R.id.editableText)

        val showEditable = {
            editableText.setText(collapsedText.text)
            collapsedLayout.visibility = View.GONE
            editableText.visibility = View.VISIBLE
            editableText.requestFocus()

            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(editableText, InputMethodManager.SHOW_IMPLICIT)
        }

        readAll.setOnClickListener { showEditable() }
        collapsedText.setOnClickListener { showEditable() }

        rootLayout.setOnTouchListener { _, _ ->
            if (editableText.isVisible) {
                val newText = editableText.text.toString().trim()
                val styledText = getStyledText(newText)
                collapsedText.text = styledText
                collapsedLayout.visibility = View.VISIBLE
                editableText.visibility = View.GONE
                editableText.clearFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(editableText.windowToken, 0)
            }
            true
        }

        editableText.movementMethod = ScrollingMovementMethod()

        editableText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s == null) return

                editableText.removeTextChangedListener(this)

                val cursorPosition = editableText.selectionStart
                val styled = getStyledText(s.toString())
                editableText.text = styled
                editableText.setSelection(minOf(cursorPosition, styled.length))

                editableText.addTextChangedListener(this)
            }
        })
    }


    private fun getStyledText(text: String): SpannableStringBuilder {
        val spannable = SpannableStringBuilder(text)
        val mentionRegex = Regex("([@#]\\w+)")

        mentionRegex.findAll(text).forEach {
            val start = it.range.first
            val end = it.range.last + 1
            spannable.setSpan(
                ForegroundColorSpan("#D69E3A".toColorInt()), // Gold
                start,
                end,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        return spannable
    }

}
