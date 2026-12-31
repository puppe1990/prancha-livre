package br.com.pranchalivre.app.data.backup

import android.graphics.BitmapFactory
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec.referencedAudioEntries
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec.referencedPhotoEntries
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec.rewriteAssets
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec.toManifest
import br.com.pranchalivre.app.data.backup.PranchaArchiveCodec.toSnapshot
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.time.OffsetDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class PranchaArchive(private val repository: PranchaRepository, private val assets: AssetFiles) {
    data class ImportPreview(
        val boards: Int,
        val cards: Int,
        val routines: Int,
        val steps: Int,
        val photos: Int,
        val audios: Int,
        val manifest: PranchaManifest
    )

    data class ImportSummary(val preview: ImportPreview)

    suspend fun exportTo(output: OutputStream) {
        val snapshot = repository.snapshot()
        val manifest = snapshot.toManifest(exportedAt = OffsetDateTime.now().toString())
        val entries = LinkedHashMap<String, ByteArray>()
        entries[ArchiveSafety.MANIFEST_NAME] =
            PranchaArchiveCodec.encode(manifest).toByteArray(Charsets.UTF_8)

        val photoNames = (
            snapshot.cards.mapNotNull { it.photoFile } +
                snapshot.routineSteps.mapNotNull { it.photoFile }
            ).toSet()
        photoNames.forEach { name ->
            val file = assets.imageFile(name)?.takeIf { it.isFile }
                ?: throw ArchiveValidationException("Foto ausente no aparelho: images/$name")
            val bytes = file.readBytes()
            ArchiveSafety.validateEntry("images/$name", bytes.size.toLong())
            entries["images/$name"] = bytes
        }
        val audioNames = snapshot.cards.mapNotNull { it.audioFile }.toSet()
        audioNames.forEach { name ->
            val file = assets.audioFile(name)?.takeIf { it.isFile }
                ?: throw ArchiveValidationException("Áudio ausente no aparelho: audio/$name")
            val bytes = file.readBytes()
            ArchiveSafety.validateEntry("audio/$name", bytes.size.toLong())
            entries["audio/$name"] = bytes
        }
        ArchiveSafety.validateTotal(entries.values.sumOf { it.size.toLong() }, entries.size)

        ZipOutputStream(output).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name).apply { time = 0L })
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }

    fun preview(bytes: ByteArray): ImportPreview = toPreview(extract(bytes).manifest)

    suspend fun importFrom(bytes: ByteArray): ImportSummary {
        val extracted = extract(bytes)
        val manifest = extracted.manifest
        backupCurrent()

        val photoMap = HashMap<String, String>()
        val audioMap = HashMap<String, String>()
        val createdPhotos = mutableListOf<String>()
        val createdAudios = mutableListOf<String>()
        try {
            manifest.referencedPhotoEntries().forEach { entryName ->
                val data = extracted.files[entryName]
                    ?: throw ArchiveValidationException(
                        "Foto referenciada não está no zip: '$entryName'"
                    )
                val newName = assets.savePhotoBytes(data)
                photoMap[entryName] = "images/$newName"
                createdPhotos += newName
            }
            manifest.referencedAudioEntries().forEach { entryName ->
                val data = extracted.files[entryName]
                    ?: throw ArchiveValidationException(
                        "Áudio referenciado não está no zip: '$entryName'"
                    )
                val newName = assets.saveAudioBytes(data)
                audioMap[entryName] = "audio/$newName"
                createdAudios += newName
            }
            val rewritten = manifest.rewriteAssets(photoMap, audioMap)
            repository.replaceAll(rewritten.toSnapshot())
        } catch (error: Throwable) {
            createdPhotos.forEach { assets.deletePhoto(it) }
            createdAudios.forEach { assets.deleteAudio(it) }
            throw error
        }
        return ImportSummary(toPreview(manifest))
    }

    private data class Extracted(val manifest: PranchaManifest, val files: Map<String, ByteArray>)

    private fun extract(bytes: ByteArray): Extracted {
        if (bytes.isEmpty()) throw ArchiveValidationException("Arquivo vazio")
        val files = LinkedHashMap<String, ByteArray>()
        var total = 0L
        try {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val name = entry.name
                        ArchiveSafety.validateEntryName(name)
                        if (files.containsKey(name)) {
                            throw ArchiveValidationException("Entrada duplicada no zip: '$name'")
                        }
                        val data = readLimited(zip, name)
                        total += data.size
                        ArchiveSafety.validateTotal(total, files.size + 1)
                        files[name] = data
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        } catch (error: ArchiveValidationException) {
            throw error
        } catch (error: Exception) {
            throw ArchiveValidationException("Zip inválido ou corrompido: ${error.message}")
        }

        val manifestBytes = files[ArchiveSafety.MANIFEST_NAME]
            ?: throw ArchiveValidationException("manifest.json ausente no zip")
        if (manifestBytes.size > MAX_MANIFEST_BYTES) {
            throw ArchiveValidationException(
                "manifest.json grande demais: ${manifestBytes.size} bytes (máx $MAX_MANIFEST_BYTES)"
            )
        }
        val manifest = PranchaArchiveCodec.decode(manifestBytes.toString(Charsets.UTF_8))
        verifyAssets(manifest, files)
        return Extracted(manifest, files)
    }

    private fun verifyAssets(manifest: PranchaManifest, files: Map<String, ByteArray>) {
        manifest.referencedPhotoEntries().forEach { entryName ->
            val data = files[entryName]
                ?: throw ArchiveValidationException(
                    "Foto referenciada não está no zip: '$entryName'"
                )
            if (!isValidImage(data)) {
                throw ArchiveValidationException("Imagem inválida no zip: '$entryName'")
            }
        }
        manifest.referencedAudioEntries().forEach { entryName ->
            val data = files[entryName]
                ?: throw ArchiveValidationException(
                    "Áudio referenciado não está no zip: '$entryName'"
                )
            if (data.isEmpty()) throw ArchiveValidationException("Áudio vazio no zip: '$entryName'")
        }
    }

    private fun isValidImage(bytes: ByteArray): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        return bounds.outWidth > 0 && bounds.outHeight > 0
    }

    private fun readLimited(input: InputStream, name: String): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > ArchiveSafety.MAX_ENTRY_BYTES) {
                throw ArchiveValidationException(
                    "Entrada grande demais: '$name' excede ${ArchiveSafety.MAX_ENTRY_BYTES} bytes"
                )
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private suspend fun backupCurrent() {
        val directory = assets.backupsDir()
        val stamp = System.currentTimeMillis()
        val target = File(directory, "pre-import-$stamp.zip")
        val ok = runCatching {
            FileOutputStream(target).use { exportTo(it) }
        }.isSuccess
        if (!ok) target.delete()
        directory.listFiles()
            ?.filter { it.isFile && it.name.startsWith("pre-import-") && it.name.endsWith(".zip") }
            ?.sortedByDescending { it.name }
            ?.drop(MAX_BACKUPS)
            ?.forEach { it.delete() }
    }

    private fun toPreview(manifest: PranchaManifest): ImportPreview = ImportPreview(
        boards = manifest.boards.size,
        cards = manifest.cards.size,
        routines = manifest.routines.size,
        steps = manifest.routineSteps.size,
        photos = manifest.referencedPhotoEntries().size,
        audios = manifest.referencedAudioEntries().size,
        manifest = manifest
    )

    private companion object {
        const val MAX_MANIFEST_BYTES = 1_000_000
        const val MAX_BACKUPS = 3
    }
}
