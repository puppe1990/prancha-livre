package br.com.pranchalivre.app.data.backup

object ArchiveSafety {
    const val MANIFEST_NAME = "manifest.json"
    const val MAX_ENTRIES = 500
    const val MAX_ENTRY_BYTES = 10L * 1024 * 1024
    const val MAX_TOTAL_BYTES = 150L * 1024 * 1024

    private val imageEntry = Regex("^images/[A-Za-z0-9_-]+\\.(webp|png|jpg|jpeg)$")
    private val audioEntry = Regex("^audio/[A-Za-z0-9_-]+\\.m4a$")

    fun validateEntryName(name: String) {
        if (name.isBlank() || name.length > 200) {
            throw ArchiveValidationException("Entrada de zip inválida: '$name'")
        }
        if (name.contains('\\') || name.contains("..") || name.startsWith("/")) {
            throw ArchiveValidationException("Entrada de zip com caminho proibido: '$name'")
        }
        if (isManifestEntry(name) || isImageEntry(name) || isAudioEntry(name)) return
        throw ArchiveValidationException(
            "Entrada fora da lista branca: '$name' (esperado manifest.json, images/*.webp|png|jpg ou audio/*.m4a)"
        )
    }

    fun isManifestEntry(name: String): Boolean = name == MANIFEST_NAME

    fun isImageEntry(name: String): Boolean = imageEntry.matches(name)

    fun isAudioEntry(name: String): Boolean = audioEntry.matches(name)

    fun validateEntry(name: String, size: Long) {
        validateEntryName(name)
        if (size > MAX_ENTRY_BYTES) {
            throw ArchiveValidationException(
                "Entrada grande demais: '$name' tem $size bytes (máx $MAX_ENTRY_BYTES)"
            )
        }
    }

    fun validateTotal(totalBytes: Long, entries: Int) {
        if (entries > MAX_ENTRIES) {
            throw ArchiveValidationException("Zip com entradas demais: $entries (máx $MAX_ENTRIES)")
        }
        if (totalBytes > MAX_TOTAL_BYTES) {
            throw ArchiveValidationException(
                "Zip grande demais: $totalBytes bytes (máx $MAX_TOTAL_BYTES)"
            )
        }
    }
}
