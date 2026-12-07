package com.example.aaa_magnumbread.util

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.example.aaa_magnumbread.databinding.DialogQrBinding

/** Dialog yang menampilkan gambar QR Code. Dipakai di Pembayaran (QRIS) dan Tracking. */
object QrDialog {

    fun show(
        context: Context,
        judul: String,
        payload: String,
        keterangan: String,
        teksPositif: String = "Tutup",
        onPositif: (() -> Unit)? = null,
        teksNegatif: String? = null
    ) {
        val view = DialogQrBinding.inflate(LayoutInflater.from(context))
        view.ivQr.setImageBitmap(QrUtil.buatBitmap(payload))
        view.tvQrKeterangan.text = keterangan

        val builder = AlertDialog.Builder(context)
            .setTitle(judul)
            .setView(view.root)
            .setPositiveButton(teksPositif) { _, _ -> onPositif?.invoke() }

        if (teksNegatif != null) builder.setNegativeButton(teksNegatif, null)
        builder.show()
    }
}
