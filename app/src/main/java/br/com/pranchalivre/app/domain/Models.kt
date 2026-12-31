package br.com.pranchalivre.app.domain

enum class ImageKind { EMOJI, PHOTO }

data class Board(
    val id: String,
    val name: String,
    val position: Int,
)

data class Card(
    val id: String,
    val boardId: String,
    val label: String,
    val spokenText: String?,
    val imageKind: ImageKind,
    val emoji: String?,
    val photoFile: String?,
    val audioFile: String?,
    val position: Int,
)

data class Routine(
    val id: String,
    val name: String,
)

data class RoutineStep(
    val id: String,
    val routineId: String,
    val label: String,
    val imageKind: ImageKind,
    val emoji: String?,
    val photoFile: String?,
    val position: Int,
)

data class DomainSnapshot(
    val boards: List<Board>,
    val cards: List<Card>,
    val routines: List<Routine>,
    val routineSteps: List<RoutineStep>,
)
