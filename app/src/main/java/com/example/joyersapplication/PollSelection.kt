package com.example.joyersapplication

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

class PollSelection : Fragment() {

    private lateinit var edtQuestion: EditText
    private lateinit var optionsBlock: LinearLayout
    private lateinit var optionsContainer: LinearLayout
    private lateinit var btnAddOption: ImageView
    private lateinit var btnRemoveOptions: ImageView
    private lateinit var textPollLength: TextView

    private val OPTION_MAX_LENGTH = 25
    private val OPTION_LIMIT = 5

    // List of poll length options (can be customized)
    private val pollLengthOptions = listOf("1 day", "3 days", "7 days", "2 weeks", "3 weeks")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_poll_selection, container, false)

        edtQuestion = view.findViewById(R.id.edtQuestion)
        optionsBlock = view.findViewById(R.id.optionsBlock)
        optionsContainer = view.findViewById(R.id.optionsContainer)
        btnAddOption = view.findViewById(R.id.btnAddOption)
        btnRemoveOptions = view.findViewById(R.id.btnRemoveOptions)
        textPollLength = view.findViewById(R.id.textPollLength)

        // Setup default options (2 options)
        setupDefaultOptions(view)

        // Add option (+) button click
        btnAddOption.setOnClickListener {
            if (optionsBlock.visibility == View.GONE) {
                restoreDefaultOptions()
            } else if (optionsContainer.childCount < OPTION_LIMIT) {
                addOptionView()
            }
        }

        // Remove options (X) button click: hide options block
        btnRemoveOptions.setOnClickListener {
            optionsBlock.visibility = View.GONE
        }

        // Setup dynamic poll length popup menu
        setupPollLengthPopup()

        return view
    }

    private fun setupDefaultOptions(view: View) {
        // Find default option containers and EditTexts/TextViews
        val relOption1 = view.findViewById<RelativeLayout>(R.id.relOption1)
        val edtOption1 = view.findViewById<EditText>(R.id.edtOption1)
        val tvCharCount1 = view.findViewById<TextView>(R.id.tvCharCount1)

        val relOption2 = view.findViewById<RelativeLayout>(R.id.relOption2)
        val edtOption2 = view.findViewById<EditText>(R.id.edtOption2)
        val tvCharCount2 = view.findViewById<TextView>(R.id.tvCharCount2)

        // Setup both options with focus listeners, character count, highlighting
        setupOptionView(relOption1, edtOption1, tvCharCount1)
        setupOptionView(relOption2, edtOption2, tvCharCount2)

        // Make sure options block visible by default
        optionsBlock.visibility = View.VISIBLE
    }


    private fun setupOptionView(optionContainer: View, edtOption: EditText, charCountTv: TextView) {
        // Initialize background (unselected)
        optionContainer.setBackgroundResource(R.drawable.optionbox)

        // Clicking the container sets focus to EditText (to open keyboard and highlight)
        optionContainer.setOnClickListener {
            edtOption.requestFocus()
        }

        // EditText focus listener for highlight
        edtOption.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                optionContainer.setBackgroundResource(R.drawable.optionbox_selected)
            } else {
                optionContainer.setBackgroundResource(R.drawable.optionbox)
            }
        }

        // Character count logic
        edtOption.filters = arrayOf(InputFilter.LengthFilter(OPTION_MAX_LENGTH))
        charCountTv.text = OPTION_MAX_LENGTH.toString()
        edtOption.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val remaining = OPTION_MAX_LENGTH - (s?.length ?: 0)
                charCountTv.text = "$remaining"
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }


    private fun addOptionView() {
        val inflater = LayoutInflater.from(requireContext())
        val optionView = inflater.inflate(R.layout.item_option_poll, optionsContainer, false)

        // Option container setup
        optionView.isClickable = true
        optionView.isFocusable = true

        val edtOption = optionView.findViewById<EditText>(R.id.edtOption)
        val charCountTv = optionView.findViewById<TextView>(R.id.tvCharCount)

        edtOption.hint = "Option ${optionsContainer.childCount + 1}"

        setupOptionView(optionView, edtOption, charCountTv)

        optionsContainer.addView(optionView)
    }


     // Restores the default 2 options dynamically after options block was hidden.

    private fun restoreDefaultOptions() {
        optionsBlock.visibility = View.VISIBLE
        optionsContainer.removeAllViews()

        val inflater = LayoutInflater.from(requireContext())

        // Add Option 1
        val option1 = inflater.inflate(R.layout.item_option_poll, optionsContainer, false)
        val edt1 = option1.findViewById<EditText>(R.id.edtOption)
        val count1 = option1.findViewById<TextView>(R.id.tvCharCount)
        edt1.hint = "Option 1"
        setupOptionView(option1, edt1, count1)
        optionsContainer.addView(option1)

        // Add Option 2
        val option2 = inflater.inflate(R.layout.item_option_poll, optionsContainer, false)
        val edt2 = option2.findViewById<EditText>(R.id.edtOption)
        val count2 = option2.findViewById<TextView>(R.id.tvCharCount)
        edt2.hint = "Option 2"
        setupOptionView(option2, edt2, count2)
        optionsContainer.addView(option2)
    }


    private fun setupPollLengthPopup() {

        textPollLength.setOnClickListener {
            showBottomSheet(this.requireContext(),pollLengthOptions)
        }
    }

    fun showBottomSheet(context: Context, items: List<String>) {

        val dialog = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_dialog, null)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val adapter = CircularAdapter(items)

        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        recyclerView.adapter = adapter

        // Start near the middle to allow circular scrolling both sides

        val initialPosition = Int.MAX_VALUE / 2
        recyclerView.scrollToPosition(initialPosition - (initialPosition % items.size))
        dialog.setContentView(view)
        dialog.show()
    }
}
