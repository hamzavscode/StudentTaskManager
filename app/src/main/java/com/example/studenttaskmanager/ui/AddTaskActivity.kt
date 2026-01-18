package com.example.studenttaskmanager.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.model.Task
import com.example.studenttaskmanager.permission.PermissionManager
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.util.Constants
import com.example.studenttaskmanager.util.DateUtils
import pub.devrel.easypermissions.AppSettingsDialog
import pub.devrel.easypermissions.EasyPermissions
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.*

class AddTaskActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var dateButton: Button
    private lateinit var timeButton: Button
    private lateinit var cameraButton: Button
    private lateinit var galleryButton: Button
    private lateinit var saveButton: Button
    private lateinit var imagePreview: ImageView

    private lateinit var taskStorage: TaskStorage
    private lateinit var permissionManager: PermissionManager

    private var selectedDateTime: Calendar = Calendar.getInstance()
    private var imagePath: String? = null
    private var selectedBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        taskStorage = TaskStorage(this)
        permissionManager = PermissionManager(this)

        setupViews()
        setupListeners()
        updateDateTimeButtons()
    }

    private fun setupViews() {
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        dateButton = findViewById(R.id.dateButton)
        timeButton = findViewById(R.id.timeButton)
        cameraButton = findViewById(R.id.cameraButton)
        galleryButton = findViewById(R.id.galleryButton)
        saveButton = findViewById(R.id.saveButton)
        imagePreview = findViewById(R.id.imagePreview)

        val imageCard = findViewById<View>(R.id.imageCard)
    }

    private fun setupListeners() {
        dateButton.setOnClickListener { showDatePicker() }
        timeButton.setOnClickListener { showTimePicker() }
        cameraButton.setOnClickListener { handleCameraClick() }
        galleryButton.setOnClickListener { handleGalleryClick() }
        saveButton.setOnClickListener { saveTask() }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, day ->
                selectedDateTime.set(Calendar.YEAR, year)
                selectedDateTime.set(Calendar.MONTH, month)
                selectedDateTime.set(Calendar.DAY_OF_MONTH, day)
                updateDateTimeButtons()
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hour, minute ->
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hour)
                selectedDateTime.set(Calendar.MINUTE, minute)
                selectedDateTime.set(Calendar.SECOND, 0)
                updateDateTimeButtons()
            },
            selectedDateTime.get(Calendar.HOUR_OF_DAY),
            selectedDateTime.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateDateTimeButtons() {
        dateButton.text = DateUtils.formatDate(selectedDateTime.timeInMillis)
        timeButton.text = DateUtils.formatTime(selectedDateTime.timeInMillis)
    }

    private fun handleCameraClick() {
        if (permissionManager.hasCameraPermission()) {
            openCamera()
        } else {
            permissionManager.requestCameraPermission(this)
        }
    }

    private fun handleGalleryClick() {
        if (permissionManager.hasGalleryPermission()) {
            openGallery()
        } else {
            permissionManager.requestGalleryPermission(this)
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(intent, Constants.REQUEST_CODE_CAMERA)
        } else {
            Toast.makeText(this, "Aucune application caméra disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, Constants.REQUEST_CODE_GALLERY)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                Constants.REQUEST_CODE_CAMERA -> {
                    val bitmap = data?.extras?.get("data") as? Bitmap
                    if (bitmap != null) {
                        selectedBitmap = bitmap
                        imagePreview.setImageBitmap(bitmap)
                        imagePreview.visibility = View.VISIBLE
                        Toast.makeText(this, "✅ Photo capturée", Toast.LENGTH_SHORT).show()
                    }
                }
                Constants.REQUEST_CODE_GALLERY -> {
                    val selectedImageUri: Uri? = data?.data
                    if (selectedImageUri != null) {
                        try {
                            val inputStream: InputStream? = contentResolver.openInputStream(selectedImageUri)
                            val bitmap = BitmapFactory.decodeStream(inputStream)
                            if (bitmap != null) {
                                selectedBitmap = bitmap
                                imagePreview.setImageBitmap(bitmap)
                                imagePreview.visibility = View.VISIBLE
                                Toast.makeText(this, "✅ Image sélectionnée", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(this, "❌ Erreur de sélection", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun saveImageToFile(bitmap: Bitmap): String? {
        return try {
            val filename = "task_${UUID.randomUUID()}.jpg"
            val file = File(filesDir, filename)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveTask() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedBitmap != null) {
            imagePath = saveImageToFile(selectedBitmap!!)
        }

        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            dateTime = selectedDateTime.timeInMillis,
            isDone = false,
            imagePath = imagePath
        )

        taskStorage.addTask(task)
        Toast.makeText(this, "✅ Tâche ajoutée", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        when (requestCode) {
            Constants.RC_CAMERA_ONLY -> openCamera()
            Constants.RC_GALLERY_ONLY -> openGallery()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
            AppSettingsDialog.Builder(this).build().show()
        }
    }
}
