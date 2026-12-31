package br.com.pranchalivre.app.data

import br.com.pranchalivre.app.data.assets.AssetFiles
import br.com.pranchalivre.app.data.db.AppDatabase
import br.com.pranchalivre.app.data.db.toDomain
import br.com.pranchalivre.app.data.db.toEntity
import br.com.pranchalivre.app.data.settings.SettingsStore
import br.com.pranchalivre.app.domain.Board
import br.com.pranchalivre.app.domain.Card
import br.com.pranchalivre.app.domain.DomainSnapshot
import br.com.pranchalivre.app.domain.ImageKind
import br.com.pranchalivre.app.domain.Routine
import br.com.pranchalivre.app.domain.RoutineStep
import br.com.pranchalivre.app.domain.SeedContent
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PranchaRepository(
    private val database: AppDatabase,
    val assets: AssetFiles,
    private val settings: SettingsStore
) {
    private val boards = database.boardDao()
    private val cards = database.cardDao()
    private val routines = database.routineDao()
    private val maintenance = database.maintenanceDao()

    fun observeBoards(): Flow<List<Board>> = boards.observeBoards().map { list ->
        list.map { it.toDomain() }
    }

    fun observeBoard(boardId: String): Flow<Board?> = boards.observeBoard(boardId).map {
        it?.toDomain()
    }

    fun observeCards(boardId: String): Flow<List<Card>> =
        cards.observeCards(boardId).map { list -> list.map { it.toDomain() } }

    fun observeRoutine(routineId: String): Flow<Routine?> = routines.observeRoutine(routineId).map { it?.toDomain() }

    fun observeSteps(routineId: String): Flow<List<RoutineStep>> =
        routines.observeSteps(routineId).map { list -> list.map { it.toDomain() } }

    suspend fun createBoardWithSeed(includeSeedCards: Boolean): String {
        boards.upsert(SeedContent.board.toEntity())
        if (includeSeedCards) {
            cards.upsertAll(SeedContent.cards.map { it.toEntity() })
        }
        return SeedContent.BOARD_ID
    }

    suspend fun createRoutine(withSeedSteps: Boolean): String {
        routines.upsertRoutine(SeedContent.routine.toEntity())
        if (withSeedSteps) {
            routines.upsertSteps(SeedContent.routineSteps.map { it.toEntity() })
        }
        return SeedContent.ROUTINE_ID
    }

    suspend fun addCard(
        label: String,
        spokenText: String?,
        imageKind: ImageKind,
        emoji: String?,
        photoFile: String?,
        audioFile: String? = null
    ): Card {
        val cleanLabel = label.trim()
        require(cleanLabel.isNotEmpty()) { "Rótulo do cartão não pode ser vazio" }
        val boardId = settings.current().activeBoardId ?: SeedContent.BOARD_ID
        val siblings = cards.getCards(boardId)
        val position = (siblings.maxOfOrNull { it.position } ?: -1) + 1
        val card = Card(
            id = UUID.randomUUID().toString(),
            boardId = boardId,
            label = cleanLabel,
            spokenText = spokenText?.trim()?.takeIf { it.isNotEmpty() },
            imageKind = imageKind,
            emoji = emoji,
            photoFile = photoFile,
            audioFile = audioFile,
            position = position
        )
        cards.upsert(card.toEntity())
        return card
    }

    suspend fun upsertCard(card: Card) {
        require(card.label.isNotBlank()) { "Rótulo do cartão não pode ser vazio" }
        val previous = cards.getCard(card.id)?.toDomain()
        cards.upsert(card.toEntity())
        if (previous != null) {
            if (previous.photoFile != card.photoFile) assets.deletePhoto(previous.photoFile)
            if (previous.audioFile != card.audioFile) assets.deleteAudio(previous.audioFile)
        }
    }

    suspend fun deleteCard(cardId: String) {
        val existing = cards.getCard(cardId)?.toDomain() ?: return
        cards.delete(existing.toEntity())
        assets.deletePhoto(existing.photoFile)
        assets.deleteAudio(existing.audioFile)
        renumberCards(existing.boardId)
    }

    suspend fun moveCard(cardId: String, delta: Int) {
        val card = cards.getCard(cardId) ?: return
        val siblings = cards.getCards(card.boardId).toMutableList()
        val index = siblings.indexOfFirst { it.id == cardId }
        val target = index + delta
        if (index < 0 || target !in siblings.indices) return
        val moved = siblings.removeAt(index)
        siblings.add(target, moved)
        cards.upsertAll(
            siblings.mapIndexed { position, entity ->
                entity.copy(position = position)
            }
        )
    }

    suspend fun addStep(label: String, imageKind: ImageKind, emoji: String?, photoFile: String?): RoutineStep {
        val cleanLabel = label.trim()
        require(cleanLabel.isNotEmpty()) { "Rótulo do passo não pode ser vazio" }
        val routineId = settings.current().activeRoutineId ?: SeedContent.ROUTINE_ID
        val siblings = routines.getSteps(routineId)
        val position = (siblings.maxOfOrNull { it.position } ?: -1) + 1
        val step = RoutineStep(
            id = UUID.randomUUID().toString(),
            routineId = routineId,
            label = cleanLabel,
            imageKind = imageKind,
            emoji = emoji,
            photoFile = photoFile,
            position = position
        )
        routines.upsertStep(step.toEntity())
        return step
    }

    suspend fun upsertStep(step: RoutineStep) {
        require(step.label.isNotBlank()) { "Rótulo do passo não pode ser vazio" }
        val previous = routines.getStep(step.id)?.toDomain()
        routines.upsertStep(step.toEntity())
        if (previous != null && previous.photoFile != step.photoFile) {
            assets.deletePhoto(previous.photoFile)
        }
    }

    suspend fun deleteStep(stepId: String) {
        val existing = routines.getStep(stepId)?.toDomain() ?: return
        routines.deleteStep(existing.toEntity())
        assets.deletePhoto(existing.photoFile)
        renumberSteps(existing.routineId)
    }

    suspend fun moveStep(stepId: String, delta: Int) {
        val step = routines.getStep(stepId) ?: return
        val siblings = routines.getSteps(step.routineId).toMutableList()
        val index = siblings.indexOfFirst { it.id == stepId }
        val target = index + delta
        if (index < 0 || target !in siblings.indices) return
        val moved = siblings.removeAt(index)
        siblings.add(target, moved)
        routines.upsertSteps(
            siblings.mapIndexed { position, entity ->
                entity.copy(position = position)
            }
        )
    }

    suspend fun snapshot(): DomainSnapshot = DomainSnapshot(
        boards = boards.getAll().map { it.toDomain() },
        cards = cards.getAll().map { it.toDomain() },
        routines = routines.getAllRoutines().map { it.toDomain() },
        routineSteps = routines.getAllSteps().map { it.toDomain() }
    )

    suspend fun replaceAll(snapshot: DomainSnapshot) {
        maintenance.replaceAll(
            boards = snapshot.boards.map { it.toEntity() },
            cards = snapshot.cards.map { it.toEntity() },
            routines = snapshot.routines.map { it.toEntity() },
            steps = snapshot.routineSteps.map { it.toEntity() }
        )
        settings.setActiveBoard(snapshot.boards.minByOrNull { it.position }?.id)
        settings.setActiveRoutine(snapshot.routines.firstOrNull()?.id)
        settings.setRoutineProgress(stepIndex = 0, epochDay = 0L)
        val validPhotos = (
            snapshot.cards.mapNotNull { it.photoFile } +
                snapshot.routineSteps.mapNotNull { it.photoFile }
            ).toSet()
        val validAudio = snapshot.cards.mapNotNull { it.audioFile }.toSet()
        assets.cleanupOrphans(validPhotos, validAudio)
    }

    private suspend fun renumberCards(boardId: String) {
        val ordered = cards.getCards(boardId)
        cards.upsertAll(ordered.mapIndexed { index, entity -> entity.copy(position = index) })
    }

    private suspend fun renumberSteps(routineId: String) {
        val ordered = routines.getSteps(routineId)
        routines.upsertSteps(ordered.mapIndexed { index, entity -> entity.copy(position = index) })
    }
}
