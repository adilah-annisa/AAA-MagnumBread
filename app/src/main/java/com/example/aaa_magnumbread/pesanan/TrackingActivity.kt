package com.example.aaa_magnumbread.pesanan

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.RatingBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aaa_magnumbread.R
import com.example.aaa_magnumbread.data.api.SupabaseClient
import com.example.aaa_magnumbread.data.model.PesananModel
import com.example.aaa_magnumbread.data.model.PesananRequest
import com.example.aaa_magnumbread.databinding.ActivityTrackingBinding
import com.example.aaa_magnumbread.databinding.DialogRatingBinding
import com.example.aaa_magnumbread.databinding.ItemTimelineBinding
import com.example.aaa_magnumbread.notifikasi.NotificationHelper
import com.example.aaa_magnumbread.util.DateUtil
import com.example.aaa_magnumbread.util.HargaUtil
import com.example.aaa_magnumbread.util.QrDialog
import com.example.aaa_magnumbread.util.QrUtil
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
import java.net.URLEncoder

/**
 * Tracking pesanan: timeline status dari data Supabase.
 * Tombol "Simulasi" mewakili Admin/Kurir yang mengubah status
 * (di sistem nyata dilakukan lewat dashboard Admin pada website).
 */
class TrackingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrackingBinding
    private var pesananId = -1L
    private var pesananSekarang: PesananModel? = null

    // Hasil scan QR dari kamera (peran Kurir)
    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        prosesScan(result.contents)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        pesananId = intent.getLongExtra(EXTRA_ID, -1L)
        if (pesananId == -1L) {
            finish()
            return
        }
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    // ===== READ =====
    private fun muat() {
        lifecycleScope.launch {
            try {
                val data = SupabaseClient.api.getPesananById("eq.$pesananId").firstOrNull()
                if (data == null) {
                    toast("Pesanan tidak ditemukan")
                    finish()
                    return@launch
                }
                tampilkan(data)
            } catch (e: Exception) {
                toast("Gagal memuat pesanan. Periksa koneksi internet.")
            }
        }
    }

    private fun tampilkan(p: PesananModel) {
        pesananSekarang = p
        val belumBayar = p.status == StatusPesanan.MENUNGGU

        binding.tvKode.text = p.kode
        binding.tvStatus.text = p.status
        binding.tvLayanan.text = if (belumBayar) p.layanan
        else "${p.layanan}  •  ${p.jumlah} ${HargaUtil.satuan(p.layanan)}"
        binding.tvJadwal.text = "Jemput: ${DateUtil.tampilkan(p.jadwalJemput)}"
        binding.tvTotal.text = if (belumBayar) "Belum dibayar" else HargaUtil.rupiah(p.totalHarga)
        binding.tvMetode.text = if (belumBayar) "-" else (p.metodeBayar ?: "-")

        buatTimeline(p.status)
        aturTombol(p)
        aturRating(p)
        aturBantuanKurir(p)
    }

    private fun aturBantuanKurir(p: PesananModel) {
        val show = p.status != StatusPesanan.MENUNGGU
        binding.llBantuanKurir.visibility = if (show) View.VISIBLE else View.GONE

        if (show) {
            binding.btnHubungi.setOnClickListener {
                val nomor = "6281234567890"
                val pesan = "Halo, saya ingin bertanya tentang pesanan ${p.kode}"
                try {
                    val url = "https://api.whatsapp.com/send?phone=$nomor&text=${URLEncoder.encode(pesan, "UTF-8")}"
                    val intent = Intent(Intent.ACTION_VIEW).setData(Uri.parse(url))
                    startActivity(intent)
                } catch (e: Exception) {
                    val dialIntent = Intent(Intent.ACTION_DIAL).setData(Uri.parse("tel:$nomor"))
                    startActivity(dialIntent)
                }
            }

            binding.btnMaps.setOnClickListener {
                val alamat = p.alamat?.alamatLengkap
                if (alamat.isNullOrBlank()) {
                    toast("Alamat tidak ditemukan")
                    return@setOnClickListener
                }
                val uri = "geo:0,0?q=${URLEncoder.encode(alamat, "UTF-8")}"
                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                mapIntent.setPackage("com.google.android.apps.maps")
                try {
                    startActivity(mapIntent)
                } catch (e: Exception) {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
                }
            }
        }
    }

    private fun aturRating(p: PesananModel) {
        val sudahRating = p.rating != null && p.rating > 0
        val selesai = p.status == StatusPesanan.SELESAI

        if (selesai) {
            if (sudahRating) {
                binding.cvRating.visibility = View.VISIBLE
                binding.btnBeriRating.visibility = View.GONE
                binding.rbTampil.rating = p.rating.toFloat()
                binding.tvUlasanTampil.text = if (p.ulasan.isNullOrBlank()) "-" else p.ulasan
            } else {
                binding.cvRating.visibility = View.GONE
                binding.btnBeriRating.visibility = View.VISIBLE
                binding.btnBeriRating.setOnClickListener { showRatingDialog(p) }
            }
        } else {
            binding.cvRating.visibility = View.GONE
            binding.btnBeriRating.visibility = View.GONE
        }
    }

    private fun showRatingDialog(p: PesananModel) {
        val dialogBinding = DialogRatingBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnSimpan.setOnClickListener {
            val rating = dialogBinding.ratingBar.rating.toInt()
            val ulasan = dialogBinding.etUlasan.text.toString().trim()

            if (rating == 0) {
                toast("Berikan bintang rating terlebih dahulu")
                return@setOnClickListener
            }

            dialog.dismiss()
            simpanRating(p.id, rating, ulasan)
        }

        dialog.show()
    }

    private fun simpanRating(id: Long, rating: Int, ulasan: String) {
        lifecycleScope.launch {
            try {
                val response = SupabaseClient.api.updatePesanan(
                    "eq.$id", PesananRequest(rating = rating, ulasan = ulasan)
                )
                if (response.isSuccessful) {
                    toast("Terima kasih atas ulasan Anda!")
                    muat()
                } else {
                    toast("Gagal menyimpan rating")
                }
            } catch (e: Exception) {
                toast("Kesalahan koneksi")
            }
        }
    }

    // ===== Timeline: 5 langkah, yang sudah tercapai berwarna biru =====
    private fun buatTimeline(statusSekarang: String) {
        val biru = ContextCompat.getColor(this, R.color.primary_blue)
        val abu = ContextCompat.getColor(this, R.color.border_gray)
        val teksUtama = ContextCompat.getColor(this, R.color.text_primary)
        val teksSekunder = ContextCompat.getColor(this, R.color.text_secondary)

        val indexSekarang = StatusPesanan.urutan.indexOf(statusSekarang)
        binding.llTimeline.removeAllViews()

        StatusPesanan.urutan.forEachIndexed { i, status ->
            val row = ItemTimelineBinding.inflate(layoutInflater, binding.llTimeline, false)
            val tercapai = i <= indexSekarang

            row.tvStep.text = status
            row.tvStepDesc.text = StatusPesanan.deskripsi[status]
            row.vDot.setBackgroundResource(if (tercapai) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive)
            row.tvStep.setTextColor(
                when {
                    i == indexSekarang -> biru
                    tercapai -> teksUtama
                    else -> teksSekunder
                }
            )

            if (i == StatusPesanan.urutan.lastIndex) {
                row.vLine.visibility = View.INVISIBLE
            } else {
                row.vLine.setBackgroundColor(if (i < indexSekarang) biru else abu)
            }
            binding.llTimeline.addView(row.root)
        }
    }

    private fun aturTombol(p: PesananModel) {
        val berikutnya = StatusPesanan.berikutnya(p.status)
        val belumBayar = p.status == StatusPesanan.MENUNGGU

        // QR hanya relevan setelah pesanan dibayar
        binding.btnQr.visibility = if (belumBayar) View.GONE else View.VISIBLE
        binding.btnScan.visibility = if (belumBayar || berikutnya == null) View.GONE else View.VISIBLE
        binding.tvCatatanDemo.visibility = View.GONE

        // QR identitas pesanan (ditunjukkan ke kurir)
        binding.btnQr.setOnClickListener {
            QrDialog.show(
                context = this,
                judul = "QR Pesanan ${p.kode}",
                payload = QrUtil.payloadPesanan(p.kode),
                keterangan = "Tunjukkan QR ini ke kurir saat penjemputan atau pengantaran."
            )
        }

        // Scan QR oleh kurir -> status maju
        if (berikutnya != null) {
            binding.btnScan.text = "Scan QR Pesanan (Kurir): lanjut ke \"$berikutnya\""
            binding.btnScan.setOnClickListener {
                val opsi = ScanOptions()
                    .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt("Scan QR pesanan ${p.kode}")
                    .setBeepEnabled(true)
                    .setOrientationLocked(false)
                scanLauncher.launch(opsi)
            }
        }

        // Tombol utama / cadangan
        when {
            belumBayar -> {
                binding.btnAksi.visibility = View.VISIBLE
                binding.btnAksi.text = "Bayar Sekarang"
                binding.btnAksi.setOnClickListener {
                    startActivity(PembayaranActivity.intent(this, p.id))
                }
            }
            berikutnya != null -> {
                binding.btnAksi.visibility = View.VISIBLE
                binding.btnAksi.text = "Simulasi tanpa scan: lanjut ke \"$berikutnya\""
                binding.tvCatatanDemo.visibility = View.VISIBLE
                binding.btnAksi.setOnClickListener { ubahStatus(p, berikutnya) }
            }
            else -> binding.btnAksi.visibility = View.GONE
        }
    }

    // ===== Hasil scan: cocokkan dengan pesanan ini, lalu majukan status =====
    private fun prosesScan(isi: String?) {
        val p = pesananSekarang ?: return
        val berikutnya = StatusPesanan.berikutnya(p.status)

        when {
            isi == null -> toast("Scan dibatalkan")
            isi != QrUtil.payloadPesanan(p.kode) -> toast("QR tidak cocok dengan pesanan ${p.kode}")
            berikutnya == null -> toast("Pesanan sudah selesai")
            else -> ubahStatus(p, berikutnya)
        }
    }

    // ===== UPDATE status (PATCH) =====
    private fun ubahStatus(p: PesananModel, statusBaru: String) {
        binding.btnAksi.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = SupabaseClient.api.updatePesanan(
                    "eq.${p.id}", PesananRequest(status = statusBaru)
                )
                if (response.isSuccessful) {
                    NotificationHelper.show(
                        this@TrackingActivity,
                        "Pesanan ${p.kode}: $statusBaru",
                        StatusPesanan.deskripsi[statusBaru] ?: ""
                    )
                    muat()
                } else {
                    toast("Gagal mengubah status (kode ${response.code()})")
                }
            } catch (e: Exception) {
                toast("Tidak dapat terhubung ke server")
            } finally {
                binding.btnAksi.isEnabled = true
            }
        }
    }

    private fun toast(pesan: String) = Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()

    companion object {
        private const val EXTRA_ID = "TRACKING_PESANAN_ID"

        fun intent(context: Context, pesananId: Long): Intent =
            Intent(context, TrackingActivity::class.java).putExtra(EXTRA_ID, pesananId)
    }
}
