package com.example.joyersapplication

import android.os.Bundle
import android.view.WindowManager
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog

class CreatePost : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_create_post)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val pollIcon = findViewById<ImageView>(R.id.ic_chart)

        pollIcon.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, PollSelection())
                .addToBackStack(null) // Optional: allows going back
                .commit()
        }

        val cancel = findViewById<ImageView>(R.id.image)
        cancel.setOnClickListener {
            cancelDialog()
        }
    }

    fun cancelDialog() {
        val mBottomSheetDialog = BottomSheetDialog(this)
        mBottomSheetDialog.setContentView(R.layout.cancel_dialogbox)
        mBottomSheetDialog.setCancelable(false)

        val cancel = mBottomSheetDialog.findViewById<androidx.appcompat.widget.AppCompatTextView>(R.id.cancel)
        cancel?.setOnClickListener {
            mBottomSheetDialog.dismiss()
        }
        mBottomSheetDialog.show()

    }

}

