package com.example.storageapp

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

class MainActivity : AppCompatActivity() {

    private val imageFileName = "downloaded_image.png"
    private val textFileName = "saved_text.txt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etUrl = findViewById<EditText>(R.id.etUrl)
        val btnSaveImage = findViewById<Button>(R.id.btnSaveImage)
        val btnReadImage = findViewById<Button>(R.id.btnReadImage)
        val imageView = findViewById<ImageView>(R.id.imageView)

        val etText = findViewById<EditText>(R.id.etText)
        val btnSaveText = findViewById<Button>(R.id.btnSaveText)
        val btnReadText = findViewById<Button>(R.id.btnReadText)
        val tvTextResult = findViewById<TextView>(R.id.tvTextResult)

        btnSaveImage.setOnClickListener {
            val urlString = etUrl.text.toString().trim()
            if (urlString.isBlank()) {
                toast(getString(R.string.toast_need_url))
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val ok = downloadAndSave(urlString)
                toast(
                    if (ok) getString(R.string.toast_saved)
                    else getString(R.string.toast_error, "см. Logcat")
                )
            }
        }

        btnReadImage.setOnClickListener {
            lifecycleScope.launch {
                val bitmap = readImage()
                if (bitmap == null) {
                    toast(getString(R.string.toast_no_file))
                } else {
                    imageView.setImageBitmap(bitmap)
                    toast(getString(R.string.toast_read_ok))
                }
            }
        }

        btnSaveText.setOnClickListener {
            val text = etText.text.toString()
            if (text.isBlank()) {
                toast("Введите текст")
                return@setOnClickListener
            }
            lifecycleScope.launch {
                saveText(text)
                toast(getString(R.string.toast_saved))
            }
        }

        btnReadText.setOnClickListener {
            lifecycleScope.launch {
                val text = readText()
                if (text == null) {
                    toast(getString(R.string.toast_no_file))
                } else {
                    tvTextResult.text = text
                    toast(getString(R.string.toast_read_ok))
                }
            }
        }
    }


    private suspend fun downloadAndSave(urlString: String): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val url = URL(urlString)
                url.openStream().use { input ->
                    openFileOutput(imageFileName, MODE_PRIVATE).use { output ->
                        input.copyTo(output)
                    }
                }
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

    /** Читает сохранённый бинарный файл и декодирует его в Bitmap. */
    private suspend fun readImage() = withContext(Dispatchers.IO) {
        val file = File(filesDir, imageFileName)
        if (!file.exists()) return@withContext null
        try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** Записывает строку в текстовый файл во внутреннем хранилище. */
    private suspend fun saveText(text: String) = withContext(Dispatchers.IO) {
        openFileOutput(textFileName, MODE_PRIVATE).bufferedWriter().use { w ->
            w.write(text)
        }
    }

    /** Читает текстовый файл и возвращает содержимое */
    private suspend fun readText(): String? = withContext(Dispatchers.IO) {
        val file = File(filesDir, textFileName)
        if (!file.exists()) return@withContext null
        try {
            openFileInput(textFileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}