package br.com.pranchalivre.app.data.db

import br.com.pranchalivre.app.domain.Board
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.Routine
import br.com.pranchalivre.app.domain.RoutineStep

fun BoardEntity.toDomain(): Board = Board(id = id, name = name, position = position)

fun Board.toEntity(): BoardEntity = BoardEntity(id = id, name = name, position = position)

fun CardEntity.toDomain(): Card = Card(
    id = id,
    boardId = boardId,
    label = label,
    spokenText = spokenText,
    imageKind = imageKindFromStored(imageKind),
    emoji = emoji,
    photoFile = photoFile,
    audioFile = audioFile,
    position = position,
)

fun Card.toEntity(): CardEntity = CardEntity(
    id = id,
    boardId = boardId,
    label = label,
    spokenText = spokenText,
    imageKind = imageKind.name,
    emoji = emoji,
    photoFile = photoFile,
    audioFile = audioFile,
    position = position,
)

fun RoutineEntity.toDomain(): Routine = Routine(id = id, name = name)

fun Routine.toEntity(): RoutineEntity = RoutineEntity(id = id, name = name)

fun RoutineStepEntity.toDomain(): RoutineStep = RoutineStep(
    id = id,
    routineId = routineId,
    label = label,
    imageKind = imageKindFromStored(imageKind),
    emoji = emoji,
    photoFile = photoFile,
    position = position,
)

fun RoutineStep.toEntity(): RoutineStepEntity = RoutineStepEntity(
    id = id,
    routineId = routineId,
    label = label,
    imageKind = imageKind.name,
    emoji = emoji,
    photoFile = photoFile,
    position = position,
)

private fun imageKindFromStored(value: String): ImageKind =
    ImageKind.entries.firstOrNull { it.name == value } ?: ImageKind.EMOJI
