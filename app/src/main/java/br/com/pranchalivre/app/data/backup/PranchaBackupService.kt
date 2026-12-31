package br.com.pranchalivre.app.data.backup

import android.content.ContentResolver
import android.net.Uri
import br.com.pranchalivre.app.data.PranchaRepository
import br.com.pranchalivre.app.data.assets.AssetFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Orquestra o I/O de backup/PDF fora do ViewModel: SAF para streams, archive na thread de IO.
 */
class PranchaBackupService(
    private val archive: PranchaArchive,
    private val repository: PranchaRepository,
    private val assets: AssetFiles
) {
    suspend fun exportTo(uri: Uri, resolver: ContentResolver) = withContext(Dispatchers.IO) {
        val output = resolver.openOutputStream(uri)
            ?: throw IllegalStateException("Não foi possível abrir o arquivo de destino: $uri")
        output.use { archive.exportTo(it) }
    }

    suspend fun preview(bytes: ByteArray): PranchaArchive.ImportPreview =
        withContext(Dispatchers.IO) { archive.preview(bytes) }

    suspend fun importFrom(bytes: ByteArray): PranchaArchive.ImportSummary =
        withContext(Dispatchers.IO) { archive.importFrom(bytes) }

    suspend fun savePdf(uri: Uri, resolver: ContentResolver) = withContext(Dispatchers.IO) {
        val output = resolver.openOutputStream(uri)
            ?: throw IllegalStateException("Não foi possível abrir o arquivo de destino: $uri")
        output.use { BoardPdfWriter(repository, assets).writeTo(it) }
    }
}
