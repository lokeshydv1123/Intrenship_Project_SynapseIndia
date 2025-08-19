package com.example.joyersapplication

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.yalantis.ucrop.UCrop
import android.graphics.Color
import android.view.View
import android.widget.TextView
import java.io.File

class CreateCard : AppCompatActivity() {

    private lateinit var profileImageView: ImageView
    private var cameraImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_card)

        profileImageView = findViewById(R.id.profileImageView)
        profileImageView.setOnClickListener {
            showImagePickerOptions()
            setupCardSelection()
        }
    }

    private fun setupCardSelection() {
        val ratingCardLayout = findViewById<View>(R.id.ratingCardLayout)
        val councilCardLayout = findViewById<View>(R.id.councilCardLayout)
        val ratingCardText = findViewById<TextView>(R.id.ratingCardText)
        val councilCardText = findViewById<TextView>(R.id.councilCardText)

        // Replace with your actual colors
        val goldenColor = ContextCompat.getColor(this, R.color.golden)
        val blackColor = ContextCompat.getColor(this, R.color.black)

        ratingCardText.setOnClickListener {
            ratingCardLayout.visibility = View.VISIBLE
            councilCardLayout.visibility = View.GONE

            ratingCardText.setTextColor(goldenColor)
            councilCardText.setTextColor(blackColor)
        }

        councilCardText.setOnClickListener {
            ratingCardLayout.visibility = View.GONE
            councilCardLayout.visibility = View.VISIBLE

            councilCardText.setTextColor(goldenColor)
            ratingCardText.setTextColor(blackColor)
        }
    }


    private fun showImagePickerOptions() {
        val options = arrayOf("Select from Gallery", "Take Photo")
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Choose Profile Picture")
        builder.setItems(options) { _, which ->
            if (which == 0) {
                requestGalleryPermission()
            } else if (which == 1) {
                requestCameraPermission()
            }
        }
        builder.show()
    }

    private fun requestGalleryPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 1001)
        }
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 1002)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openGallery()
        } else if (requestCode == 1002 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        startActivityForResult(intent, 2001)
    }

    private fun openCamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.TITLE, "New Picture")
            put(MediaStore.Images.Media.DESCRIPTION, "From your Camera")
        }
        cameraImageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri)
        startActivityForResult(cameraIntent, 2002)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                2001 -> { // Gallery selected
                    data?.data?.let { uri ->
                        launchImageCrop(uri)
                    }
                }
                2002 -> { // Camera photo taken
                    cameraImageUri?.let { uri ->
                        launchImageCrop(uri)
                    }
                }
                UCROP_REQUEST_CODE -> {
                    val resultUri = UCrop.getOutput(data!!)
                    resultUri?.let {
                        profileImageView.setImageURI(it)
                        // Use resultUri for upload, save locally, etc.
                    }
                }
            }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            val cropError = data?.let { UCrop.getError(it) }
            Toast.makeText(this, "Crop error: ${cropError?.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchImageCrop(sourceUri: Uri) {
        val destFileName = "cropped_${System.currentTimeMillis()}.jpg"
        val destUri = Uri.fromFile(File(cacheDir, destFileName))

        val options = UCrop.Options().apply {
            setCircleDimmedLayer(true)    // Shows a circular crop area
            setShowCropFrame(false)       // Hides the external rectangle
            setShowCropGrid(false)        // Removes grid overlay for a clean look
            setCropFrameColor(Color.TRANSPARENT)
            setCropGridColor(Color.TRANSPARENT)
            // Optional: Customize toolbar/title as needed
        }

        UCrop.of(sourceUri, destUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(600, 600)
            .withOptions(options)
            .start(this)
    }


    companion object {
        private const val UCROP_REQUEST_CODE = UCrop.REQUEST_CROP
    }
}

