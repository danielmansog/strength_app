package com.strength.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.strength.app.data.local.converter.DatabaseConverters
import com.strength.app.data.local.dao.ExerciseDao
import com.strength.app.data.local.dao.TemplateDao
import com.strength.app.data.local.dao.TemplateExerciseDao
import com.strength.app.data.local.dao.WorkoutSessionDao
import com.strength.app.data.local.dao.WorkoutSetDao
import com.strength.app.data.local.entity.ExerciseEntity
import com.strength.app.data.local.entity.TemplateEntity
import com.strength.app.data.local.entity.TemplateExerciseEntity
import com.strength.app.data.local.entity.WorkoutSessionEntity
import com.strength.app.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExerciseEntity::class,
        TemplateEntity::class,
        TemplateExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao
    abstract fun templateDao(): TemplateDao
    abstract fun templateExerciseDao(): TemplateExerciseDao
    abstract fun workoutSessionDao(): WorkoutSessionDao
    abstract fun workoutSetDao(): WorkoutSetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context, scope).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "strength_tracker.db"
            ).addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    scope.launch(Dispatchers.IO) {
                        INSTANCE?.exerciseDao()?.insertAll(SeedData.initialExercises)
                    }
                }
            }).build()
        }
    }
}
