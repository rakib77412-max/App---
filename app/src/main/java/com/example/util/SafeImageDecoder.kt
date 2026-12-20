package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import coil.Coil
import coil.ImageLoader
import coil.decode.DecodeResult
import coil.decode.DecodeUtils
import coil.decode.Decoder
import coil.decode.ImageSource
import coil.fetch.SourceResult
import coil.request.Options
import coil.size.pxOrElse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import kotlin.math.roundToInt

/**
 * Installs a global Coil ImageLoader whose decoder reads from a seekable File
 * instead of a non-seekable InputStream. This prevents Android's native
 * HeifDecoderImpl from logging `getSize: not supported!` during stream probing
 * and properly supports JPEG, PNG, GIF, WebP, BMP, HEIC/HEIF, and AVIF images.
 */
object SafeImageLoaderInstaller {
    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appContext = context.applicationContext
            val loader = ImageLoader.Builder(appContext)
                .components {
                    add(SafeImageDecoder.Factory())
                }
                .crossfade(true)
                .build()
            Coil.setImageLoader(loader)
            installed = true
        }
    }
}

private enum class ImageFormat {
    JPEG, PNG, GIF, WEBP, BMP, HEIF_OR_AVIF, UNKNOWN
}

private class SafeImageDecoder(
    private val source: ImageSource,
    private val options: Options
) : Decoder {

    override suspend fun decode(): DecodeResult = runInterruptible(Dispatchers.IO) {
        // Ensure a seekable on-disk file so native decoders always have a known length.
        val file = source.file().toFile()
        if (!file.exists() || file.length() < 4L) {
            throw IOException("Image file is empty or missing")
        }

        val header = ByteArray(12)
        val headerLen = FileInputStream(file).use { it.read(header) }
        val format = detectFormat(header, headerLen)

        if (format == ImageFormat.UNKNOWN) {
            throw IOException("Unsupported or non-image content")
        }

        if (format == ImageFormat.HEIF_OR_AVIF) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                decodeWithImageDecoder(file)
            } else {
                throw IOException("HEIF/AVIF requires Android 9+")
            }
        } else {
            decodeWithBitmapFactory(file)
        }
    }

    private fun decodeWithBitmapFactory(file: File): DecodeResult {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)

        val srcWidth = boundsOpts.outWidth
        val srcHeight = boundsOpts.outHeight
        if (srcWidth <= 0 || srcHeight <= 0) {
            throw IOException("Failed to read image bounds")
        }

        val dstWidth = options.size.width.pxOrElse { srcWidth }
        val dstHeight = options.size.height.pxOrElse { srcHeight }

        var inSampleSize = 1
        while (srcWidth / (inSampleSize * 2) >= dstWidth && srcHeight / (inSampleSize * 2) >= dstHeight) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                options.config == Bitmap.Config.HARDWARE
            ) {
                Bitmap.Config.ARGB_8888
            } else {
                options.config
            }
        }

        val bitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
            ?: throw IOException("Failed to decode image")

        return DecodeResult(
            drawable = BitmapDrawable(options.context.resources, bitmap),
            isSampled = inSampleSize > 1
        )
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
    private fun decodeWithImageDecoder(file: File): DecodeResult {
        var isSampled = false
        val imageSource = ImageDecoder.createSource(file)
        val bitmap = ImageDecoder.decodeBitmap(imageSource) { decoder, info, _ ->
            val srcWidth = info.size.width
            val srcHeight = info.size.height
            val dstWidth = options.size.width.pxOrElse { srcWidth }
            val dstHeight = options.size.height.pxOrElse { srcHeight }

            if (srcWidth > 0 && srcHeight > 0 && (dstWidth < srcWidth || dstHeight < srcHeight)) {
                val multiplier = DecodeUtils.computeSizeMultiplier(
                    srcWidth = srcWidth,
                    srcHeight = srcHeight,
                    dstWidth = dstWidth,
                    dstHeight = dstHeight,
                    scale = options.scale
                )
                val targetW = (srcWidth * multiplier).roundToInt().coerceAtLeast(1)
                val targetH = (srcHeight * multiplier).roundToInt().coerceAtLeast(1)
                decoder.setTargetSize(targetW, targetH)
                isSampled = targetW < srcWidth || targetH < srcHeight
            }

            decoder.allocator = if (options.config == Bitmap.Config.HARDWARE) {
                ImageDecoder.ALLOCATOR_HARDWARE
            } else {
                ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }

        return DecodeResult(
            drawable = BitmapDrawable(options.context.resources, bitmap),
            isSampled = isSampled
        )
    }

    private fun detectFormat(header: ByteArray, length: Int): ImageFormat {
        if (length >= 3 &&
            header[0] == 0xFF.toByte() &&
            header[1] == 0xD8.toByte() &&
            header[2] == 0xFF.toByte()
        ) {
            return ImageFormat.JPEG
        }

        if (length >= 8 &&
            header[0] == 0x89.toByte() &&
            header[1] == 0x50.toByte() &&
            header[2] == 0x4E.toByte() &&
            header[3] == 0x47.toByte() &&
            header[4] == 0x0D.toByte() &&
            header[5] == 0x0A.toByte() &&
            header[6] == 0x1A.toByte() &&
            header[7] == 0x0A.toByte()
        ) {
            return ImageFormat.PNG
        }

        if (length >= 6 &&
            header[0] == 'G'.code.toByte() &&
            header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() &&
            header[3] == '8'.code.toByte() &&
            (header[4] == '7'.code.toByte() || header[4] == '9'.code.toByte()) &&
            header[5] == 'a'.code.toByte()
        ) {
            return ImageFormat.GIF
        }

        if (length >= 12 &&
            header[0] == 'R'.code.toByte() &&
            header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() &&
            header[3] == 'F'.code.toByte() &&
            header[8] == 'W'.code.toByte() &&
            header[9] == 'E'.code.toByte() &&
            header[10] == 'B'.code.toByte() &&
            header[11] == 'P'.code.toByte()
        ) {
            return ImageFormat.WEBP
        }

        if (length >= 2 &&
            header[0] == 'B'.code.toByte() &&
            header[1] == 'M'.code.toByte()
        ) {
            return ImageFormat.BMP
        }

        if (length >= 12 &&
            header[4] == 'f'.code.toByte() &&
            header[5] == 't'.code.toByte() &&
            header[6] == 'y'.code.toByte() &&
            header[7] == 'p'.code.toByte()
        ) {
            val brand = String(header, 8, 4, Charsets.US_ASCII)
            if (brand in HEIF_AVIF_BRANDS) {
                return ImageFormat.HEIF_OR_AVIF
            }
        }

        return ImageFormat.UNKNOWN
    }

    class Factory : Decoder.Factory {
        override fun create(
            result: SourceResult,
            options: Options,
            imageLoader: ImageLoader
        ): Decoder? {
            val mime = result.mimeType?.lowercase()
            if (mime != null && mime == "image/svg+xml") {
                return null
            }
            if (mime != null && !mime.startsWith("image/") && mime != "application/octet-stream") {
                return null
            }
            return SafeImageDecoder(result.source, options)
        }
    }

    companion object {
        private val HEIF_AVIF_BRANDS = setOf(
            "heic", "heix", "hevc", "hevx", "heim", "heis", "hevm", "hevs",
            "mif1", "msf1", "avif", "avis"
        )
    }
}
