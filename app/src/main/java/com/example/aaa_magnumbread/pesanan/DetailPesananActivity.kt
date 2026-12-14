package com.example.aaa_magnumbread.pesanan

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aaa_magnumbread.R
import com.example.aaa_magnumbread.data.api.SupabaseClient
import com.example.aaa_magnumbread.data.model.PesananModel
import com.example.aaa_magnumbread.databinding.ActivityDetailPesananBinding
import com.example.aaa_magnumbread.databinding.BottomSheetStrukBinding
import com.example.aaa_magnumbread.util.DateUtil
import com.example.aaa_magnumbread.util.HargaUtil
import com.example.aaa_magnumbread.util.QrUtil
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch

class DetailPesananActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPesananBinding
    private var pesanan: PesananModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPesananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra(EXTRA_ID, -1)
        if (id == -1L) {
            finish()
            return
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnBagikan.setOnClickListener { showShareSheet() }

        loadData(id)
    }

    private fun loadData(id: Long) {
        lifecycleScope.launch {
            try {
                val list = SupabaseClient.api.getPesananById("eq.$id")
                val p = list.firstOrNull()
                if (p != null) {
                    pesanan = p
                    bindData(p)
                } else {
                    Toast.makeText(this@DetailPesananActivity, "Pesanan tidak ditemukan", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailPesananActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bindData(p: PesananModel) {
        // Kartu 1: Informasi Pesanan
        binding.tvKode.text = p.kode
        binding.tvStatus.text = p.status.uppercase()
        
        // Sesuaikan warna status chip (opsional, tapi bagus untuk UX)
        if (p.status == StatusPesanan.SELESAI) {
            binding.tvStatus.setTextColor(getColor(R.color.success_green))
        } else if (p.status == StatusPesanan.MENUNGGU) {
            binding.tvStatus.setTextColor(getColor(R.color.warning_orange))
        }

        binding.tvLayanan.text = p.layanan
        binding.tvJadwal.text = DateUtil.tampilkan(p.jadwalJemput)
        binding.tvAlamatLabel.text = p.alamat?.label ?: "Alamat"
        binding.tvAlamatLengkap.text = p.alamat?.alamatLengkap ?: "-"

        if (p.catatan.isNullOrBlank()) {
            binding.layoutCatatan.visibility = View.GONE
        } else {
            binding.layoutCatatan.visibility = View.VISIBLE
            binding.tvCatatan.text = p.catatan
        }

        // Kartu 2: Rincian Pembayaran
        val hargaSatuan = HargaUtil.hargaSatuan(p.layanan)
        val satuan = HargaUtil.satuan(p.layanan)
        val subtotal = p.jumlah * hargaSatuan
        
        binding.tvRincianItem.text = "${p.jumlah} $satuan x ${HargaUtil.rupiah(hargaSatuan)}"
        binding.tvSubtotal.text = HargaUtil.rupiah(subtotal)

        // Asumsi ongkir: jika total_harga - subtotal == 0 maka gratis, atau pakai HargaUtil.ONGKIR
        // Di prompt disebutkan: tampilkan "Gratis" berwarna success_green kalau 0.
        // Kita hitung ongkir real dari data (totalHarga - subtotal)
        val ongkir = p.totalHarga - subtotal
        if (ongkir <= 0) {
            binding.tvOngkir.text = "Gratis"
            binding.tvOngkir.setTextColor(getColor(R.color.success_green))
        } else {
            binding.tvOngkir.text = HargaUtil.rupiah(ongkir)
            binding.tvOngkir.setTextColor(getColor(R.color.text_primary))
        }

        if (p.status == StatusPesanan.MENUNGGU && p.totalHarga == 0L) {
            binding.tvTotal.text = "Belum dibayar"
            binding.tvTotal.setTextColor(getColor(R.color.error_red))
        } else {
            binding.tvTotal.text = HargaUtil.rupiah(p.totalHarga)
            binding.tvTotal.setTextColor(getColor(R.color.primary_blue))
        }

        binding.tvMetode.text = p.metodeBayar ?: "-"
        binding.tvWaktuBayar.text = if (p.dibayarPada != null) DateUtil.tampilkan(p.dibayarPada) else "Belum dibayar"

        // Kartu 3: QR
        val qrBitmap = QrUtil.buatBitmap(QrUtil.payloadPesanan(p.kode))
        binding.ivQr.setImageBitmap(qrBitmap)
    }

    private fun showShareSheet() {
        val p = pesanan ?: return
        val dialog = BottomSheetDialog(this)
        val sheetBinding = BottomSheetStrukBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        sheetBinding.btnBagikanLain.setOnClickListener {
            val shareText = """
                Laundry Express - Struk Pesanan
                -----------------------------
                Kode: ${p.kode}
                Layanan: ${p.layanan}
                Jumlah: ${p.jumlah} ${HargaUtil.satuan(p.layanan)}
                Total: ${if (p.totalHarga > 0) HargaUtil.rupiah(p.totalHarga) else "Belum dibayar"}
                Metode: ${p.metodeBayar ?: "-"}
                Status: ${p.status}
            """.trimIndent()

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "Bagikan Struk"))
            dialog.dismiss()
        }

        sheetBinding.btnSalinKode.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Kode Pesanan", p.kode)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Kode disalin", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        sheetBinding.btnTutup.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    companion object {
        private const val EXTRA_ID = "EXTRA_ID"
        fun intent(context: Context, id: Long): Intent =
            Intent(context, DetailPesananActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
            }
    }
}
