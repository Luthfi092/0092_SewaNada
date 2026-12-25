package com.example.sewanada.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.sewanada.data.model.Receipt
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.NumberFormat
import java.util.Locale

/** Penyimpanan file lokal: nota sewa (TXT) dan kompresi foto sebelum diunggah. */
object FileHelper {

    private fun rupiah(v: Double) = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(v)

    private fun receiptDir(context: Context) = File(context.filesDir, "receipts").apply { mkdirs() }

    /** Simpan nota ke penyimpanan internal: files/receipts/nota_<id>.txt */
    fun saveReceipt(context: Context, r: Receipt): File {
        val text = buildString {
            appendLine("================ NOTA SEWANADA ================")
            appendLine("No. Pesanan : #${r.id}")
            appendLine("Tanggal     : ${r.createdAt ?: "-"}")
            appendLine("Penyewa     : ${r.renterName}")
            appendLine("Pemilik     : ${r.shopName ?: r.ownerName}")
            appendLine("-----------------------------------------------")
            appendLine("Alat        : ${r.instrumentName}")
            appendLine("Jumlah      : ${r.quantity} unit")
            appendLine("Periode     : ${r.startDate} s.d. ${r.endDate} (${r.totalDays} hari)")
            appendLine("Harga/hari  : ${rupiah(r.pricePerDay)}")
            appendLine("TOTAL       : ${rupiah(r.totalPrice)}")
            appendLine("Status      : ${r.status}")
            appendLine("Pembayaran  : ${r.paymentStatus}")
            appendLine("===============================================")
        }
        return File(receiptDir(context), "nota_${r.id}.txt").also { it.writeText(text) }
    }

    /** Baca kembali nota dari berkas lokal. */
    fun readReceipt(context: Context, id: Int): String? {
        val f = File(receiptDir(context), "nota_$id.txt")
        return if (f.exists()) f.readText() else null
    }

    /** Ubah gambar pilihan pengguna menjadi JPEG maks 1280px agar < 2 MB. */
    fun uriToJpegBytes(context: Context, uri: Uri, maxSide: Int = 1280): ByteArray? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > maxSide * 2 || bounds.outHeight / sample > maxSide * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val scale = maxSide.toFloat() / maxOf(bmp.width, bmp.height)
        val out = if (scale < 1f)
            Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
        else bmp
        return ByteArrayOutputStream().use { os ->
            out.compress(Bitmap.CompressFormat.JPEG, 85, os)
            os.toByteArray()
        }
    }
}
