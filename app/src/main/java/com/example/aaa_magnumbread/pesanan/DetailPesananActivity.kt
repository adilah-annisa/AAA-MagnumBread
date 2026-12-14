package com.example.aaa_magnumbread.pesanan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.aaa_magnumbread.databinding.ActivityDetailPesananBinding

class DetailPesananActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPesananBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPesananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra(EXTRA_ID, -1)
        binding.tvKode.text = "ID Pesanan: $id"
    }

    companion object {
        private const val EXTRA_ID = "EXTRA_ID"
        fun intent(context: Context, id: Long): Intent =
            Intent(context, DetailPesananActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
            }
    }
}
