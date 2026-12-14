package com.example.aaa_magnumbread.pengaturan

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.aaa_magnumbread.AuthActivity
import com.example.aaa_magnumbread.BuildConfig
import com.example.aaa_magnumbread.databinding.ActivityPengaturanBinding
import com.example.aaa_magnumbread.util.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding
    private val prefsName = "app_prefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences(prefsName, Context.MODE_PRIVATE)

        // Load states
        val isNotifEnabled = sharedPref.getBoolean("notif_enabled", true)
        val isDarkMode = sharedPref.getBoolean("dark_mode", false)

        binding.switchNotif.isChecked = isNotifEnabled
        // Version info
        try {
            val pInfo = packageManager.getPackageInfo(packageName, 0)
            binding.tvVersion.text = "Versi ${pInfo.versionName}"
        } catch (e: PackageManager.NameNotFoundException) {
            binding.tvVersion.text = "Versi 1.0.0"
        }

        // Listeners
        binding.btnBack.setOnClickListener { finish() }

        binding.switchNotif.setOnCheckedChangeListener { _, isChecked ->
            sharedPref.edit().putBoolean("notif_enabled", isChecked).apply()
        }
    }
}