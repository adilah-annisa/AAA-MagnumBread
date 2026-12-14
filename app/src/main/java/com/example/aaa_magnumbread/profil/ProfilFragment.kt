package com.example.aaa_magnumbread.profil
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.aaa_magnumbread.AuthActivity
import com.example.aaa_magnumbread.databinding.FragmentProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.aaa_magnumbread.util.SessionManager
import com.example.aaa_magnumbread.alamat.AlamatActivity
import com.example.aaa_magnumbread.bantuan.BantuanActivity
import com.example.aaa_magnumbread.pengaturan.PengaturanActivity

class ProfilFragment : Fragment() {
    private var _binding: FragmentProfilBinding? =
        null
    private val binding get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentProfilBinding.inflate(inflater,
            container, false)
        return binding.root
    }
    override fun onViewCreated(view: View,
                               savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Profil"
        }

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        binding.btnAlamat.setOnClickListener {
            startActivity(Intent(requireContext(), AlamatActivity::class.java))
        }

        binding.btnBantuan.setOnClickListener {
            startActivity(Intent(requireContext(), BantuanActivity::class.java))
        }

        binding.btnPengaturan.setOnClickListener {
            startActivity(Intent(requireContext(), PengaturanActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setPositiveButton("Logout") { dialog, _ ->
                    // 1. Bersihkan Session
                    SessionManager.clear(requireContext())
                    dialog.dismiss()

                    // 2. Arahkan ke SplashActivity agar alur dimulai dari awal
                    val intent = Intent(requireContext(), com.example.aaa_magnumbread.SplashActivity::class.java)
                    // Flag ini memastikan user tidak bisa menekan tombol "Back" untuk kembali ke profil
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}