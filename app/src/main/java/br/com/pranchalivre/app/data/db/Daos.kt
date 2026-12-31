package br.com.pranchalivre.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardDao {
    @Query("SELECT * FROM boards ORDER BY position")
    fun observeBoards(): Flow<List<BoardEntity>>

    @Query("SELECT * FROM boards ORDER BY position")
    suspend fun getAll(): List<BoardEntity>

    @Query("SELECT * FROM boards WHERE id = :id LIMIT 1")
    fun observeBoard(id: String): Flow<BoardEntity?>

    @Query("SELECT * FROM boards WHERE id = :id LIMIT 1")
    suspend fun getBoard(id: String): BoardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(board: BoardEntity)
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE boardId = :boardId ORDER BY position")
    fun observeCards(boardId: String): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE boardId = :boardId ORDER BY position")
    suspend fun getCards(boardId: String): List<CardEntity>

    @Query("SELECT * FROM cards ORDER BY boardId, position")
    suspend fun getAll(): List<CardEntity>

    @Query("SELECT * FROM cards WHERE id = :id LIMIT 1")
    suspend fun getCard(id: String): CardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(cards: List<CardEntity>)

    @Delete
    suspend fun delete(card: CardEntity)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY name")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY name")
    suspend fun getAllRoutines(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    fun observeRoutine(routineId: String): Flow<RoutineEntity?>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY position")
    fun observeSteps(routineId: String): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps ORDER BY routineId, position")
    suspend fun getAllSteps(): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY position")
    suspend fun getSteps(routineId: String): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_steps WHERE id = :id LIMIT 1")
    suspend fun getStep(id: String): RoutineStepEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSteps(steps: List<RoutineStepEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStep(step: RoutineStepEntity)

    @Delete
    suspend fun deleteStep(step: RoutineStepEntity)
}

@Dao
interface MaintenanceDao {
    @Query("DELETE FROM cards")
    suspend fun clearCards()

    @Query("DELETE FROM routine_steps")
    suspend fun clearSteps()

    @Query("DELETE FROM boards")
    suspend fun clearBoards()

    @Query("DELETE FROM routines")
    suspend fun clearRoutines()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBoards(boards: List<BoardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RoutineStepEntity>)

    @Transaction
    suspend fun replaceAll(
        boards: List<BoardEntity>,
        cards: List<CardEntity>,
        routines: List<RoutineEntity>,
        steps: List<RoutineStepEntity>,
    ) {
        clearCards()
        clearSteps()
        clearBoards()
        clearRoutines()
        insertBoards(boards)
        insertRoutines(routines)
        insertCards(cards)
        insertSteps(steps)
    }
}
