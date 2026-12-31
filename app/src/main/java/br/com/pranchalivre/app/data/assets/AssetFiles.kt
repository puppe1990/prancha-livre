package br.com.pranchalivre.app.data.assets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.graphics.scale
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import kotlin.math.max

class AssetFiles(private val context: Context) {
    private val imagesDir: File
        get() = File(context.filesDir, IMAGES_DIR).apply { mkdirs() }

    private val audioDir: File
        get() = File(context.filesDir, AUDIO_DIR).apply { mkdirs() }

    private val backupsDir: File
        get() = File(context.filesDir, BACKUPS_DIR).apply { mkdirs() }

    fun imageFile(name: String): File? = safeFile(imagesDir, name)

    fun audioFile(name: String): File? = safeFile(audioDir, name)

    fun newAudioFile(): File = File(audioDir, "${UUID.randomUUID()}$AUDIO_EXTENSION")

    fun newPhotoCaptureFile(): File = File(imagesDir, "capture-${UUID.randomUUID()}.jpg")

    fun backupsDir(): File = backupsDir

    fun savePhotoFromUri(uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IOException("Não foi possível abrir a imagem selecionada: $uri")
        return savePhotoBytes(bytes)
    }

    fun savePhotoBytes(bytes: ByteArray): String {
        val bitmap = decodeScaled(bytes, MAX_IMAGE_SIDE)
            ?: throw IOException("Imagem inválida ou corrompida (${bytes.size} bytes)")
        val name = "${UUID.randomUUID()}$IMAGE_EXTENSION"
        val target = File(imagesDir, name)
        try {
            FileOutputStream(target).use { output ->
                val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                if (!bitmap.compress(format, IMAGE_QUALITY, output)) {
                    throw IOException("Falha ao gravar imagem em $name")
                }
            }
        } catch (error: IOException) {
            target.delete()
            throw error
        } finally {
            bitmap.recycle()
        }
        return name
    }

    fun saveAudioBytes(bytes: ByteArray): String {
        val name = "${UUID.randomUUID()}$AUDIO_EXTENSION"
        val target = File(audioDir, name)
        target.writeBytes(bytes)
        return name
    }

    fun deletePhoto(name: String?) {
        imageFile(name ?: return)?.delete()
    }

    fun deleteAudio(name: String?) {
        audioFile(name ?: return)?.delete()
    }

    fun cleanupOrphans(validPhotos: Set<String>, validAudio: Set<String>) {
        imagesDir.listFiles()?.forEach { file ->
            if (file.name !in validPhotos) file.delete()
        }
        audioDir.listFiles()?.forEach { file ->
            if (file.name !in validAudio) file.delete()
        }
    }

    private fun safeFile(directory: File, name: String): File? {
        if (name.isBlank()) return null
        if (!SAFE_NAME.matches(name) || name.contains("..")) return null
        val file = File(directory, name)
        val parent = file.canonicalFile.parentFile ?: return null
        return file.takeIf { parent == directory.canonicalFile }
    }

    private fun decodeScaled(bytes: ByteArray, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        return scaleDown(decoded, maxSide)
    }

    private fun scaleDown(bitmap: Bitmap, maxSide: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxSide) return bitmap
        val scale = maxSide.toFloat() / largest
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled = bitmap.scale(width, height)
        if (scaled != bitmap) bitmap.recycle()
        return scaled
    }

    private companion object {
        const val IMAGES_DIR = "images"
        const val AUDIO_DIR = "audio"
        const val BACKUPS_DIR = "backups"
        const val IMAGE_EXTENSION = ".webp"
        const val AUDIO_EXTENSION = ".m4a"
        const val MAX_IMAGE_SIDE = 768
        const val IMAGE_QUALITY = 80
        val SAFE_NAME = Regex("^[A-Za-z0-9._-]+$")
    }
}
