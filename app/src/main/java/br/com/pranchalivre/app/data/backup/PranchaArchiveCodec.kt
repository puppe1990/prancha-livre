package br.com.pranchalivre.app.data.backup

import br.com.pranchalivre.app.domain.Board
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.DomainSnapshot
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.Routine
import br.com.pranchalivre.app.domain.RoutineStep
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

object PranchaArchiveCodec {
    const val CURRENT_SCHEMA_VERSION = 1
    const val APP_VERSION = "0.1.0"

    private const val MAX_BOARDS = 50
    private const val MAX_CARDS = 2000
    private const val MAX_ROUTINES = 20
    private const val MAX_STEPS = 1000
    private const val MAX_LABEL = 120
    private const val MAX_SPOKEN = 240

    private val codecJson = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = false
    }

    fun encode(manifest: PranchaManifest): String = codecJson.encodeToString(PranchaManifest.serializer(), manifest)

    fun decode(jsonText: String): PranchaManifest {
        val root = try {
            Json.parseToJsonElement(jsonText)
        } catch (error: SerializationException) {
            throw ArchiveValidationException("manifest.json não é JSON válido: ${error.message}")
        }
        val obj = root as? JsonObject
            ?: throw ArchiveValidationException(
                "manifest.json deve ser um objeto JSON, recebido=${root::class.simpleName}"
            )
        val versionElement = obj["schemaVersion"]
            ?: throw ArchiveValidationException(
                "schemaVersion ausente (esperado $CURRENT_SCHEMA_VERSION)"
            )
        val version = (versionElement as? JsonPrimitive)?.intOrNull
            ?: throw ArchiveValidationException(
                "schemaVersion inválido: $versionElement (esperado inteiro 1)"
            )
        if (version != CURRENT_SCHEMA_VERSION) {
            throw ArchiveValidationException(
                "schemaVersion não suportado: $version (esperado $CURRENT_SCHEMA_VERSION)"
            )
        }
        val manifest = try {
            codecJson.decodeFromJsonElement(PranchaManifest.serializer(), root)
        } catch (error: SerializationException) {
            throw ArchiveValidationException("manifest inválido: ${error.message}")
        } catch (error: IllegalArgumentException) {
            throw ArchiveValidationException("manifest inválido: ${error.message}")
        }
        validate(manifest)
        return manifest
    }

    fun validate(manifest: PranchaManifest) {
        checkLimits(manifest)
        val boardIds = uniqueIds(manifest.boards.map { it.id }, "board")
        uniqueIds(manifest.cards.map { it.id }, "cartão")
        val routineIds = uniqueIds(manifest.routines.map { it.id }, "rotina")
        uniqueIds(manifest.routineSteps.map { it.id }, "passo")

        manifest.boards.forEach { board ->
            if (board.name.isBlank()) fail("board '${board.id}' com nome vazio")
            if (board.position <
                0
            ) {
                fail("board '${board.id}' com position negativa: ${board.position}")
            }
        }
        manifest.routines.forEach { routine ->
            if (routine.name.isBlank()) fail("rotina '${routine.id}' com nome vazio")
        }
        manifest.cards.forEach { card ->
            validateCard(card, boardIds)
        }
        manifest.routineSteps.forEach { step ->
            validateStep(step, routineIds)
        }
    }

    fun DomainSnapshot.toManifest(appVersion: String = APP_VERSION, exportedAt: String): PranchaManifest =
        PranchaManifest(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            appVersion = appVersion,
            exportedAt = exportedAt,
            boards = boards.map { BoardDto(it.id, it.name, it.position) },
            cards = cards.map { card ->
                CardDto(
                    id = card.id,
                    boardId = card.boardId,
                    label = card.label,
                    spokenText = card.spokenText,
                    imageKind = card.imageKind.name,
                    emoji = card.emoji,
                    photoFile = card.photoFile?.let { "images/$it" },
                    audioFile = card.audioFile?.let { "audio/$it" },
                    position = card.position
                )
            },
            routines = routines.map { RoutineDto(it.id, it.name) },
            routineSteps = routineSteps.map { step ->
                RoutineStepDto(
                    id = step.id,
                    routineId = step.routineId,
                    label = step.label,
                    imageKind = step.imageKind.name,
                    emoji = step.emoji,
                    photoFile = step.photoFile?.let { "images/$it" },
                    position = step.position
                )
            }
        )

    fun PranchaManifest.toSnapshot(): DomainSnapshot = DomainSnapshot(
        boards = boards.map { Board(it.id, it.name, it.position) },
        cards = cards.map { card ->
            Card(
                id = card.id,
                boardId = card.boardId,
                label = card.label,
                spokenText = card.spokenText,
                imageKind = ImageKind.valueOf(card.imageKind),
                emoji = card.emoji,
                photoFile = card.photoFile?.removePrefix("images/"),
                audioFile = card.audioFile?.removePrefix("audio/"),
                position = card.position
            )
        },
        routines = routines.map { Routine(it.id, it.name) },
        routineSteps = routineSteps.map { step ->
            RoutineStep(
                id = step.id,
                routineId = step.routineId,
                label = step.label,
                imageKind = ImageKind.valueOf(step.imageKind),
                emoji = step.emoji,
                photoFile = step.photoFile?.removePrefix("images/"),
                position = step.position
            )
        }
    )

    fun PranchaManifest.rewriteAssets(photoMap: Map<String, String>, audioMap: Map<String, String>): PranchaManifest =
        copy(
            cards = cards.map { card ->
                card.copy(
                    photoFile = card.photoFile?.let { photoMap[it] ?: it },
                    audioFile = card.audioFile?.let { audioMap[it] ?: it }
                )
            },
            routineSteps = routineSteps.map { step ->
                step.copy(photoFile = step.photoFile?.let { photoMap[it] ?: it })
            }
        )

    fun PranchaManifest.referencedPhotoEntries(): Set<String> =
        (cards.mapNotNull { it.photoFile } + routineSteps.mapNotNull { it.photoFile }).toSet()

    fun PranchaManifest.referencedAudioEntries(): Set<String> = cards.mapNotNull { it.audioFile }.toSet()

    private fun checkLimits(manifest: PranchaManifest) {
        if (manifest.boards.size >
            MAX_BOARDS
        ) {
            fail("boards demais: ${manifest.boards.size} (máx $MAX_BOARDS)")
        }
        if (manifest.cards.size >
            MAX_CARDS
        ) {
            fail("cartões demais: ${manifest.cards.size} (máx $MAX_CARDS)")
        }
        if (manifest.routines.size >
            MAX_ROUTINES
        ) {
            fail("rotinas demais: ${manifest.routines.size} (máx $MAX_ROUTINES)")
        }
        if (manifest.routineSteps.size >
            MAX_STEPS
        ) {
            fail("passos demais: ${manifest.routineSteps.size} (máx $MAX_STEPS)")
        }
    }

    private fun uniqueIds(ids: List<String>, kind: String): Set<String> {
        val seen = mutableSetOf<String>()
        ids.forEach { id ->
            if (id.isBlank()) fail("$kind com id vazio")
            if (!seen.add(id)) fail("$kind com id duplicado: '$id'")
        }
        return seen
    }

    private fun validateCard(card: CardDto, boardIds: Set<String>) {
        if (card.boardId !in boardIds) {
            fail("cartão '${card.id}' referencia board inexistente: '${card.boardId}'")
        }
        if (card.label.isBlank()) fail("cartão '${card.id}' com rótulo vazio")
        if (card.label.length >
            MAX_LABEL
        ) {
            fail("cartão '${card.id}' com rótulo longo demais: ${card.label.length}")
        }
        if ((card.spokenText?.length ?: 0) >
            MAX_SPOKEN
        ) {
            fail("cartão '${card.id}' com spokenText longo demais")
        }
        if (card.position < 0) fail("cartão '${card.id}' com position negativa: ${card.position}")
        validateImage(card.id, card.imageKind, card.emoji, card.photoFile)
        card.audioFile?.let { audio ->
            if (!ArchiveSafety.isAudioEntry(audio)) {
                fail(
                    "cartão '${card.id}' com audioFile inválido: '$audio' (esperado audio/<nome>.m4a)"
                )
            }
        }
    }

    private fun validateStep(step: RoutineStepDto, routineIds: Set<String>) {
        if (step.routineId !in routineIds) {
            fail("passo '${step.id}' referencia rotina inexistente: '${step.routineId}'")
        }
        if (step.label.isBlank()) fail("passo '${step.id}' com rótulo vazio")
        if (step.label.length >
            MAX_LABEL
        ) {
            fail("passo '${step.id}' com rótulo longo demais: ${step.label.length}")
        }
        if (step.position < 0) fail("passo '${step.id}' com position negativa: ${step.position}")
        validateImage(step.id, step.imageKind, step.emoji, step.photoFile)
    }

    private fun validateImage(ownerId: String, imageKind: String, emoji: String?, photoFile: String?) {
        when (imageKind) {
            "EMOJI" -> if (emoji.isNullOrBlank()) fail("'$ownerId' é EMOJI mas emoji está vazio")
            "PHOTO" -> {
                if (photoFile.isNullOrBlank()) fail("'$ownerId' é PHOTO mas photoFile está vazio")
                if (!ArchiveSafety.isImageEntry(photoFile)) {
                    fail(
                        "'$ownerId' com photoFile inválido: '$photoFile' (esperado images/<nome>.webp|png|jpg)"
                    )
                }
            }
            else -> fail(
                "'$ownerId' com imageKind inválido: '$imageKind' (esperado EMOJI ou PHOTO)"
            )
        }
    }

    private fun fail(message: String): Nothing = throw ArchiveValidationException(message)
}
