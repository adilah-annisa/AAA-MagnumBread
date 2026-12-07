package com.example.aaa_magnumbread.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder


/** Pembuat isi (payload) dan gambar QR Code untuk Laundry Express. */
object QrUtil {

    private const val PREFIX = "LAUNDRYEXPRESS:"

    // QR identitas pesanan (ditunjukkan ke kurir, lalu di-scan kurir)
    fun payloadPesanan(kode: String): String = "$PREFIX$kode"

    // QR pembayaran bergaya QRIS
    fun payloadBayar(kode: String, total: Long): String = "${PREFIX}PAY:$kode:$total"

    // Teks -> gambar QR
    fun buatBitmap(teks: String, ukuran: Int = 600): Bitmap =
        BarcodeEncoder().encodeBitmap(teks, BarcodeFormat.QR_CODE, ukuran, ukuran)
}
