package com.example.aaa_magnumbread.pesanan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.aaa_magnumbread.data.model.PesananModel
import com.example.aaa_magnumbread.databinding.ItemPesananBinding
import com.example.aaa_magnumbread.util.DateUtil

/**
 * Adapter daftar pesanan (data dari Supabase).
 * onClick dipanggil saat kartu diketuk -> dipakai untuk UPDATE pesanan.
 */
class PesananAdapter(
    private val onClick: (PesananModel) -> Unit,
    private val onRatingClick: (PesananModel) -> Unit,
    private val onReorderClick: (PesananModel) -> Unit
) : ListAdapter<PesananModel, PesananAdapter.PesananViewHolder>(DIFF_CALLBACK) {

    class PesananViewHolder(val binding: ItemPesananBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PesananViewHolder {
        val binding = ItemPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PesananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PesananViewHolder, position: Int) {
        val pesanan = getItem(position)
        holder.binding.apply {
            tvIdPesanan.text = pesanan.kode
            tvStatus.text = pesanan.status
            tvLayanan.text = pesanan.layanan

            val label = pesanan.alamat?.label
            val jemput = "Jemput: ${DateUtil.tampilkan(pesanan.jadwalJemput)}"
            tvEstimasi.text = if (label.isNullOrBlank()) jemput else "$jemput  •  $label"

            // Tampilkan tombol aksi jika pesanan sudah selesai atau dibatalkan
            val isRiwayat = pesanan.status == StatusPesanan.SELESAI || pesanan.status == "Dibatalkan"
            llAksiRiwayat.visibility = if (isRiwayat) android.view.View.VISIBLE else android.view.View.GONE

            if (isRiwayat) {
                // Rating hanya untuk yang Selesai dan belum dirating
                val bisaRating = pesanan.status == StatusPesanan.SELESAI && (pesanan.rating == null || pesanan.rating == 0)
                btnRating.visibility = if (bisaRating) android.view.View.VISIBLE else android.view.View.GONE

                btnRating.setOnClickListener { onRatingClick(pesanan) }
                btnPesanLagi.setOnClickListener { onReorderClick(pesanan) }
            }

            root.setOnClickListener { onClick(pesanan) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<PesananModel>() {
            override fun areItemsTheSame(old: PesananModel, new: PesananModel) = old.id == new.id
            override fun areContentsTheSame(old: PesananModel, new: PesananModel) = old == new
        }
    }
}
