package com.example.aaa_magnumbread.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.aaa_magnumbread.ChooseCatalogActivity
import com.example.aaa_magnumbread.WebViewActivity
import com.example.aaa_magnumbread.databinding.FragmentHomeBinding
import com.example.aaa_magnumbread.databinding.BottomSheetPanduanBinding
import com.example.aaa_magnumbread.pesanan.AturPesananActivity
import com.google.android.material.bottomsheet.BottomSheetDialog

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Beranda"
        }
        
        setupMenuPanduan()

        // "Lihat Semua" tetap ke katalog lengkap
        binding.lihatSemua.setOnClickListener {
            val intent = Intent(requireContext(), ChooseCatalogActivity::class.java)
            startActivity(intent)
        }

        // Kartu layanan langsung ke Atur Pesanan dengan data pre-selected
        binding.btncucidansetrika.setOnClickListener {
            bukaAturPesanan("Cuci & Setrika")
        }
        binding.btnCuciKering.setOnClickListener {
            bukaAturPesanan("Cuci Kering")
        }
        binding.btnSetrikaSaja.setOnClickListener {
            bukaAturPesanan("Setrika Saja")
        }
        binding.btnExpress.setOnClickListener {
            bukaAturPesanan("Express")
        }

        binding.btnWebView.setOnClickListener {
            val intent = Intent(requireContext(), WebViewActivity::class.java)
            startActivity(intent)
        }
    }

    private fun bukaAturPesanan(layanan: String) {
        val intent = Intent(requireContext(), AturPesananActivity::class.java).apply {
            putExtra(AturPesananActivity.EXTRA_LAYANAN, layanan)
        }
        startActivity(intent)
    }

    private fun setupMenuPanduan() {
        binding.btnMenuLayanan.setOnClickListener {
            showPanduan(
                "Pilih Layanan",
                "1. Lihat berbagai layanan yang tersedia di grid 'Pilih Layanan'.\n2. Klik 'Lihat Semua' untuk katalog lengkap.\n3. Pilih layanan sesuai kebutuhan pakaian Anda (Cuci, Setrika, atau Express)."
            )
        }
        binding.btnMenuPesan.setOnClickListener {
            showPanduan(
                "Cara Order",
                "1. Pilih layanan terlebih dahulu.\n2. Isi detail pesanan (berat/satuan).\n3. Konfirmasi alamat jemput.\n4. Pesanan Anda akan segera diproses oleh tim kami."
            )
        }
        binding.btnMenuPesanan.setOnClickListener {
            showPanduan(
                "Cek Riwayat",
                "1. Klik tab 'Pesanan' di menu bawah.\n2. Anda bisa melihat pesanan yang sedang 'Aktif' atau yang sudah 'Selesai'.\n3. Klik kartu pesanan untuk melihat detail struk."
            )
        }
        binding.btnMenuJadwal.setOnClickListener {
            showPanduan(
                "Atur Jemput",
                "1. Setelah order, kurir akan dijadwalkan.\n2. Pastikan Anda berada di lokasi saat jam penjemputan.\n3. Anda bisa mengatur ulang jadwal lewat chat bantuan jika diperlukan."
            )
        }
        binding.btnMenuTracking.setOnClickListener {
            showPanduan(
                "Lacak Kurir",
                "1. Buka detail pesanan aktif.\n2. Lihat status perjalanan kurir secara real-time.\n3. Hubungi kurir melalui tombol chat jika pesanan terlambat."
            )
        }
        binding.btnMenuBayar.setOnClickListener {
            showPanduan(
                "Cara Bayar",
                "1. Pembayaran bisa dilakukan via Transfer Bank, E-Wallet, atau Tunai saat jemput.\n2. Masukkan kode promo jika tersedia.\n3. Upload bukti bayar di aplikasi untuk konfirmasi instan."
            )
        }
    }

    private fun showPanduan(title: String, desc: String) {
        val dialog = BottomSheetDialog(requireContext())
        val bindingDialog = BottomSheetPanduanBinding.inflate(layoutInflater)
        dialog.setContentView(bindingDialog.root)

        bindingDialog.tvPanduanTitle.text = title
        bindingDialog.tvPanduanDesc.text = desc
        bindingDialog.btnPaham.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}