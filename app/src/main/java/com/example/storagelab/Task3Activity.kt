package com.example.storagelab

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun listImages() {
        val proj = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            show("Visible images: ${c.count}")
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            var n = 0
            while (c.moveToNext() && n < 5) {
                show(" - ${c.getString(nameIdx)}"); n++
            }
        }
    }

    // 1. Photo Picker launcher
    private val pickPhoto = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // 2. SAF Create Document launcher
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            contentResolver.openOutputStream(uri)?.use { out ->
                out.write("Saved via Storage Access Framework!\nTimestamp: ${System.currentTimeMillis()}".toByteArray())
            }
            show("Document saved to: $uri")
        }
    }

    // 3. SAF Open Document launcher
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Query display name & size via OpenableColumns
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else "unknown"
                    val size = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else -1L
                    show("Opened file: $name ($size bytes)")
                }
            }
            // Read text content
            val content = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            show("Content:\n$content")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPickPhoto.setOnClickListener {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("lab_report.txt")
        }

        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // 4. Save image to public Pictures/StorageLab via MediaStore
        b.btnSaveMedia.setOnClickListener {
            try {
                val bmp = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(Color.rgb(33, 150, 243))
                val paint = Paint().apply {
                    color = Color.WHITE
                    textSize = 36f
                    isAntiAlias = true
                }
                canvas.drawText("CSM3123 Lab", 80f, 110f, paint)

                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "lab_${System.currentTimeMillis()}.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/StorageLab")
                    }
                }

                val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    contentResolver.openOutputStream(uri)?.use { out ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    b.ivPreview.setImageBitmap(bmp)
                    show("Saved image to Pictures/StorageLab: $uri")
                } else {
                    show("Failed to create MediaStore entry (uri is null)")
                }
            } catch (e: Exception) {
                show("Error: ${e.message}")
                Log.e("LAB", "Save image failed", e)
            }
        }
    }
}
