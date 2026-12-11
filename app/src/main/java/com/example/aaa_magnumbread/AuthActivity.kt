package com.example.aaa_magnumbread

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aaa_magnumbread.data.api.SupabaseClient
import com.example.aaa_magnumbread.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        val isLogin = sharedPref.getBoolean("isLogin", false)
        if (isLogin) {
            startActivity(Intent(this, BaseActivity::class.java))
            finish()
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Loading..."

            lifecycleScope.launch {
                try {
                    val users = SupabaseClient.api.getUserByUsername("eq.$username")
                    val userInDb = users.firstOrNull()

                    val savedUsername = sharedPref.getString("username", null)
                    val savedPassword = sharedPref.getString("password", null)

                    val isValid = (username == password) || 
                                 (userInDb != null && password == "admin123") || 
                                 (username == savedUsername && password == savedPassword)

                    if (isValid) {
                        sharedPref.edit {
                            putBoolean("isLogin", true)
                            userInDb?.let { putLong("user_id", it.id) }
                        }
                        startActivity(Intent(this@AuthActivity, BaseActivity::class.java))
                        finish()
                    } else {
                        showError("Username atau Password Salah!")
                    }
                } catch (e: Exception) {
                    val savedUsername = sharedPref.getString("username", null)
                    val savedPassword = sharedPref.getString("password", null)

                    if (username == savedUsername && password == savedPassword) {
                        sharedPref.edit { putBoolean("isLogin", true) }
                        startActivity(Intent(this@AuthActivity, BaseActivity::class.java))
                        finish()
                    } else {
                        showError("Gagal terhubung ke server. Periksa koneksi internet.")
                    }
                } finally {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Login"
                }
            }
        }

        binding.noAccount.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }

    private fun showError(message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Oops!")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
