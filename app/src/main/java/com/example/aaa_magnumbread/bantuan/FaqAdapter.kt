package com.example.aaa_magnumbread.bantuan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aaa_magnumbread.databinding.ItemFaqBinding

class FaqAdapter(private val list: List<FaqModel>) : RecyclerView.Adapter<FaqAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFaqBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFaqBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {
            tvPertanyaan.text = item.tanya
            tvJawaban.text = item.jawab

            tvJawaban.visibility = if (item.terbuka) View.VISIBLE else View.GONE
            ivArrow.rotation = if (item.terbuka) 180f else 0f

            root.setOnClickListener {
                item.terbuka = !item.terbuka
                notifyItemChanged(position)
            }
        }
    }

    override fun getItemCount(): Int = list.size
}