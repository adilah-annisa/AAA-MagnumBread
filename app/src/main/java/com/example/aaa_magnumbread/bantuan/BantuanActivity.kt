package com.example.aaa_magnumbread.bantuan

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aaa_magnumbread.databinding.ActivityBantuanBinding

class BantuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBantuanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBantuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFaq()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnWaAdmin.setOnClickListener {
            val url = "https://wa.me/6287874056398"
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        }
    }

    private fun setupFaq() {
        val list = listOf(
            FaqModel(
                "Bagaimana cara membuat pesanan?",
                "Pilih layanan di halaman Beranda, tentukan jumlah barang, atur lokasi penjemputan, dan klik 'Pesan Sekarang'."
            ),
            FaqModel(
                "Bagaimana cara membayar dengan QRIS?",
                "Setelah pesanan selesai diproses, buka Detail Pesanan dan scan kode QR yang tersedia menggunakan aplikasi e-wallet atau bank Anda."
            ),
            FaqModel(
                "Berapa lama proses laundry?",
                "Proses standar memakan waktu 2-3 hari. Untuk layanan kilat bisa selesai dalam 24 jam."
            ),
            FaqModel(
                "Bagaimana mengatur jadwal penjemputan?",
                "Jadwal penjemputan dapat Anda tentukan saat mengisi formulir 'Atur Pesanan'."
            ),
            FaqModel(
                "Apakah pesanan bisa dibatalkan?",
                "Hanya sebelum dibayar. Buka tab Pesanan, cari pesanan yang ingin dibatalkan, lalu geser kartu pesanan ke kiri."
            ),
            FaqModel(
                "Bagaimana menghubungi admin?",
                "Anda dapat menghubungi kami melalui tombol 'Hubungi Admin via WhatsApp' yang ada di bawah halaman ini."
            )
        )

        binding.rvFaq.layoutManager = LinearLayoutManager(this)
        binding.rvFaq.adapter = FaqAdapter(list)
    }
}