package com.vidula.billledger.reading

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Photos keep up to 3000 px on the long side (and at most ~12 megapixels), so the small print
 * on long hypermarket receipts stays readable. Earlier builds shrank everything to 1600 px.
 */
private const val MAX_SIDE = 3000
private const val MAX_PIXELS = 12_000_000
/** PDF pages are drawn 1600 px wide; long e-receipts can run to many pages. */
private const val PDF_WIDTH = 1600
private const val MAX_PDF_PAGES = 30

private fun isPdf(context: Context, uri: Uri) =
    context.contentResolver.getType(uri) == "application/pdf" || uri.toString().endsWith(".pdf", true)

/**
 * Hands each page of a photo or PDF to [block], one at a time, and frees it afterwards,
 * so a 20-page receipt never sits in memory all at once.
 */
suspend fun forEachPage(context: Context, uri: Uri, block: suspend (Bitmap) -> Unit) {
    if (!isPdf(context, uri)) {
        val bmp = withContext(Dispatchers.IO) { photo(context, uri) }
        try { block(bmp) } finally { bmp.recycle() }
        return
    }
    // PdfRenderer needs a seekable file, so copy the PDF into the cache first.
    val tmp = File(context.cacheDir, "bill-${System.nanoTime()}.pdf")
    withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri).use { input ->
            tmp.outputStream().use { out -> requireNotNull(input) { "Couldn't open that PDF" }.copyTo(out) }
        }
    }
    try {
        val fd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
        PdfRenderer(fd).use { pdf ->
            for (i in 0 until min(pdf.pageCount, MAX_PDF_PAGES)) {
                val bmp = withContext(Dispatchers.IO) {
                    pdf.openPage(i).use { page ->
                        val k = PDF_WIDTH.toFloat() / page.width
                        Bitmap.createBitmap((page.width * k).roundToInt(), (page.height * k).roundToInt(), Bitmap.Config.ARGB_8888).also {
                            it.eraseColor(Color.WHITE)
                            page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        }
                    }
                }
                try { block(bmp) } finally { bmp.recycle() }
            }
        }
    } finally {
        tmp.delete()
    }
}

private fun scaleFor(w: Int, h: Int): Float {
    val bySide = MAX_SIDE.toFloat() / max(w, h)
    val byPixels = sqrt(MAX_PIXELS.toFloat() / (w.toFloat() * h))
    return min(1f, min(bySide, byPixels))
}

private fun photo(context: Context, uri: Uri): Bitmap {
    if (Build.VERSION.SDK_INT >= 28) {
        val src = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val k = scaleFor(w, h)
            if (k < 1f) decoder.setTargetSize((w * k).roundToInt(), (h * k).roundToInt())
        }
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (scaleFor(bounds.outWidth / sample, bounds.outHeight / sample) < 0.5f) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opts) }
        ?: error("Couldn't open that image")
}
