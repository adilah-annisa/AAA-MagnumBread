package com.example.aaa_magnumbread.pesanan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aaa_magnumbread.databinding.ActivityCameraCaptureBinding
import java.io.File

/**
 * Camera Capture (CameraX) untuk FOTO BUKTI pesanan.
 *  1. minta izin CAMERA
 *  2. tampilkan preview kamera belakang
 *  3. "Ambil Foto Bukti" menyimpan JPG bernama bukti_<kode pesanan>.jpg, lalu kembali ke Tracking
 */
class CameraCaptureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCameraCaptureBinding
    private var imageCapture: ImageCapture? = null
    private var kodePesanan = ""

    // Hasil dialog izin kamera
    private val izinKamera = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            mulaiKamera()
        } else {
            Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCameraCaptureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        kodePesanan = intent.getStringExtra(EXTRA_KODE).orEmpty()
        if (kodePesanan.isEmpty()) {
            finish()
            return
        }

        val sudahDiizinkan = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (sudahDiizinkan) mulaiKamera() else izinKamera.launch(Manifest.permission.CAMERA)

        binding.btnCapture.setOnClickListener { ambilFoto() }
    }

    // ===== Preview kamera =====
    private fun mulaiKamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }
            imageCapture = ImageCapture.Builder().build()

            try {
                provider.unbindAll()
                provider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                )
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    // ===== Ambil foto =====
    private fun ambilFoto() {
        val capture = imageCapture ?: return

        val file = fileBukti(this, kodePesanan)
        val opsi = ImageCapture.OutputFileOptions.Builder(file).build()

        binding.btnCapture.isEnabled = false
        capture.takePicture(
            opsi,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    setResult(RESULT_OK)
                    finish()
                }

                override fun onError(exc: ImageCaptureException) {
                    binding.btnCapture.isEnabled = true
                    Toast.makeText(
                        this@CameraCaptureActivity, "Gagal mengambil foto", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    companion object {
        const val EXTRA_KODE = "BUKTI_KODE"

        // Lokasi foto bukti satu pesanan (dipakai juga oleh Tracking untuk menampilkannya)
        fun fileBukti(context: Context, kode: String): File {
            val folder = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
            return File(folder, "bukti_$kode.jpg")
        }
    }
}
