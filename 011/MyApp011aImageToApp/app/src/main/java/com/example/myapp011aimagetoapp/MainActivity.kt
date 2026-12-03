package com.example.myapp011aimagetoapp

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.myapp011aimagetoapp.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var imageUri: Uri? = null
    private var original: Bitmap? = null   // načtený obrázek bez úprav
    private var edited: Bitmap? = null     // to, co je zrovna vidět
    private var rotation = 0
    private var grayscale = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // GetContent otevře systémový výběr souborů / galerii
        val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            // když uživatel nic nevybere, přijde null a necháme to, jak to bylo
            if (uri != null) {
                rotation = 0
                grayscale = false
                loadImage(uri)
            }
        }

        binding.btnTakeImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnRotateLeft.setOnClickListener {
            rotation = (rotation + 270) % 360
            showEdited()
        }
        binding.btnRotateRight.setOnClickListener {
            rotation = (rotation + 90) % 360
            showEdited()
        }
        binding.btnGrayscale.setOnClickListener {
            grayscale = !grayscale
            showEdited()
        }
        binding.btnShare.setOnClickListener { shareImage() }

        // po otočení displeje by se obrázek ztratil, tak si ho načtu znovu
        if (savedInstanceState != null) {
            rotation = savedInstanceState.getInt("rotation")
            grayscale = savedInstanceState.getBoolean("grayscale")
            savedInstanceState.getParcelable("uri", Uri::class.java)?.let { loadImage(it) }
        }

        updateButtons()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable("uri", imageUri)
        outState.putInt("rotation", rotation)
        outState.putBoolean("grayscale", grayscale)
    }

    private fun loadImage(uri: Uri) {
        var width = 0
        var height = 0
        try {
            val source = ImageDecoder.createSource(contentResolver, uri)
            original = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                width = info.size.width
                height = info.size.height
                // fotky z mobilu mají klidně 4000 px, to je na displej zbytečně moc
                val longer = maxOf(width, height)
                if (longer > MAX_SIZE) decoder.setTargetSampleSize(longer / MAX_SIZE)
                // SOFTWARE, jinak nejde do bitmapy kreslit přes Canvas (filtr)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_SHORT).show()
            return
        }

        imageUri = uri
        showEdited()
        showInfo(uri, width, height)
        updateButtons()
    }

    private fun showEdited() {
        val src = original ?: return

        val matrix = Matrix()
        matrix.postRotate(rotation.toFloat())
        var result = Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)

        if (grayscale) {
            val colorMatrix = ColorMatrix()
            colorMatrix.setSaturation(0f)
            val paint = Paint()
            paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

            val gray = Bitmap.createBitmap(result.width, result.height, Bitmap.Config.ARGB_8888)
            Canvas(gray).drawBitmap(result, 0f, 0f, paint)
            result = gray
        }

        edited = result
        binding.ivImage.setImageBitmap(result)
        binding.btnGrayscale.setText(if (grayscale) R.string.button_color else R.string.button_grayscale)
    }

    private fun showInfo(uri: Uri, width: Int, height: Int) {
        var name: String? = null
        var size: Long? = null

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameCol = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameCol != -1) name = cursor.getString(nameCol)
                if (sizeCol != -1 && !cursor.isNull(sizeCol)) size = cursor.getLong(sizeCol)
            }
        }

        val unknown = getString(R.string.info_unknown)
        binding.tvInfo.text = getString(
            R.string.info_text,
            name ?: unknown,
            width,
            height,
            size?.let { Formatter.formatShortFileSize(this, it) } ?: unknown,
            contentResolver.getType(uri) ?: unknown
        )
    }

    // upravený obrázek uložím do cache a pošlu ho přes FileProvider
    private fun shareImage() {
        val bitmap = edited ?: return

        val dir = File(cacheDir, "shared")
        dir.mkdirs()
        val file = File(dir, "obrazek.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }

        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "image/jpeg"
        intent.putExtra(Intent.EXTRA_STREAM, uri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(intent, getString(R.string.share_title)))
    }

    private fun updateButtons() {
        val hasImage = original != null
        binding.btnRotateLeft.isEnabled = hasImage
        binding.btnRotateRight.isEnabled = hasImage
        binding.btnGrayscale.isEnabled = hasImage
        binding.btnShare.isEnabled = hasImage
    }

    companion object {
        private const val MAX_SIZE = 2000
    }
}
