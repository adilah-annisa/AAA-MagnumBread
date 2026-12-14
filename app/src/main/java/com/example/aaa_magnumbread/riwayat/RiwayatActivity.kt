package com.example.aaa_magnumbread.riwayat

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.aaa_magnumbread.databinding.ActivityRiwayatBinding
import com.google.android.material.tabs.TabLayoutMediator

class RiwayatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRiwayatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener { finish() }

        setupViewPager()

        val startTab = intent.getIntExtra(EXTRA_TAB, 0)
        binding.viewPager.setCurrentItem(startTab, false)
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = RiwayatPagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = if (position == 0) "Aktif" else "Selesai"
        }.attach()
    }

    private inner class RiwayatPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 2
        override fun createFragment(position: Int): Fragment {
            return RiwayatListFragment.newInstance(isSelesai = position == 1)
        }
    }

    companion object {
        private const val EXTRA_TAB = "EXTRA_TAB"
        fun intent(context: Context, tab: Int = 0): Intent =
            Intent(context, RiwayatActivity::class.java).apply {
                putExtra(EXTRA_TAB, tab)
            }
    }
}
