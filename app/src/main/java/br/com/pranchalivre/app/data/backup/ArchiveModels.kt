package br.com.pranchalivre.app.data.backup

import kotlinx.serialization.Serializable

class ArchiveValidationException(message: String) : IllegalArgumentException(message)

@Serializable
data class PranchaManifest(
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: String,
    val boards: List<BoardDto>,
    val cards: List<CardDto>,
    val routines: List<RoutineDto>,
    val routineSteps: List<RoutineStepDto>,
)

@Serializable
data class BoardDto(
    val id: String,
    val name: String,
    val position: Int,
)

@Serializable
data class CardDto(
    val id: String,
    val boardId: String,
    val label: String,
    val spokenText: String? = null,
    val imageKind: String,
    val emoji: String? = null,
    val photoFile: String? = null,
    val audioFile: String? = null,
    val position: Int,
)

@Serializable
data class RoutineDto(
    val id: String,
    val name: String,
)

@Serializable
data class RoutineStepDto(
    val id: String,
    val routineId: String,
    val label: String,
    val imageKind: String,
    val emoji: String? = null,
    val photoFile: String? = null,
    val position: Int,
)
