package com.example.aaa_magnumbread.riwayat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aaa_magnumbread.data.api.SupabaseClient
import com.example.aaa_magnumbread.data.model.PesananModel
import com.example.aaa_magnumbread.databinding.FragmentRiwayatListBinding
import com.example.aaa_magnumbread.pesanan.AturPesananActivity
import com.example.aaa_magnumbread.pesanan.DetailPesananActivity
import com.example.aaa_magnumbread.pesanan.PembayaranActivity
import com.example.aaa_magnumbread.pesanan.PesananAdapter
import com.example.aaa_magnumbread.pesanan.StatusPesanan
import com.example.aaa_magnumbread.pesanan.TrackingActivity
import com.example.aaa_magnumbread.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RiwayatListFragment : Fragment() {

    private var _binding: FragmentRiwayatListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PesananAdapter
    private var isSelesaiMode: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isSelesaiMode = arguments?.getBoolean(ARG_SELESAI) ?: false
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        fetchData()
    }

    private fun setupRecyclerView() {
        adapter = PesananAdapter(
            onClick = { pesanan -> handlePesananClick(pesanan) },
            onRatingClick = { pesanan ->
                startActivity(TrackingActivity.intent(requireContext(), pesanan.id))
            },
            onReorderClick = { pesanan ->
                startActivity(AturPesananActivity.intentPesanLagi(requireContext(), pesanan.layanan))
            }
        )
        binding.rvPesanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPesanan.adapter = adapter
    }

    private fun fetchData() {
        val userId = SessionManager.getUserId(requireContext())
        if (userId == -1L) {
            Toast.makeText(requireContext(), "Silakan daftar / login dulu", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val allPesanan = SupabaseClient.api.getPesanan("eq.$userId")
                val filtered = if (isSelesaiMode) {
                    // Riwayat: Selesai atau Dibatalkan
                    allPesanan.filter { it.status == StatusPesanan.SELESAI || it.status == "Dibatalkan" }
                } else {
                    // Aktif: Bukan Selesai DAN Bukan Dibatalkan
                    allPesanan.filter { it.status != StatusPesanan.SELESAI && it.status != "Dibatalkan" }
                }

                adapter.submitList(filtered)
                binding.tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handlePesananClick(p: PesananModel) {
        when {
            p.status == StatusPesanan.MENUNGGU -> {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Pilihan Aksi")
                    .setItems(arrayOf("Bayar Sekarang", "Lacak Pesanan")) { _, which ->
                        if (which == 0) startActivity(PembayaranActivity.intent(requireContext(), p.id))
                        else startActivity(TrackingActivity.intent(requireContext(), p.id))
                    }.show()
            }
            p.status != StatusPesanan.SELESAI -> {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Pilihan Aksi")
                    .setItems(arrayOf("Lacak Pesanan", "Lihat Struk")) { _, which ->
                        if (which == 0) startActivity(TrackingActivity.intent(requireContext(), p.id))
                        else startActivity(DetailPesananActivity.intent(requireContext(), p.id))
                    }.show()
            }
            else -> {
                startActivity(DetailPesananActivity.intent(requireContext(), p.id))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_SELESAI = "is_selesai"
        fun newInstance(isSelesai: Boolean) = RiwayatListFragment().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_SELESAI, isSelesai)
            }
        }
    }
}
