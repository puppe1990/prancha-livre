package br.com.pranchalivre.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BoardEntity::class, CardEntity::class, RoutineEntity::class, RoutineStepEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun boardDao(): BoardDao

    abstract fun cardDao(): CardDao

    abstract fun routineDao(): RoutineDao

    abstract fun maintenanceDao(): MaintenanceDao

    companion object {
        private const val NAME = "prancha.db"

        fun open(context: Context): AppDatabase = Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            NAME,
        ).build()
    }
}
