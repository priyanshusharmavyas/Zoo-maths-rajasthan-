package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Little Explorer",
    val selectedClass: Int = 1,
    val activeAnimalId: String = "lion",
    val totalStars: Int = 0,
    val acorns: Int = 25,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val questionsSolved: Int = 0,
    val questionsCorrect: Int = 0,
    val additionCorrect: Int = 0,
    val additionTotal: Int = 0,
    val subtractionCorrect: Int = 0,
    val subtractionTotal: Int = 0,
    val multiplicationCorrect: Int = 0,
    val multiplicationTotal: Int = 0,
    val divisionCorrect: Int = 0,
    val divisionTotal: Int = 0,
    val unlockedAnimalsCsv: String = "lion,bunny",
    val unlockedBadgesCsv: String = "",
    val miniGameBestScore: Int = 0,
    val chestsOpened: Int = 0,
    val soundEnabled: Boolean = true,
    val languageCode: String = "en"
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: String,
    val classGrade: Int,
    val levelNumber: Int,
    val stars: Int,
    val bestScore: Int,
    val attempts: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String,
    val operation: String,
    val classGrade: Int,
    val score: Int,
    val correctCount: Int,
    val totalCount: Int,
    val starsEarned: Int,
    val acornsEarned: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface ZooDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM level_progress")
    fun observeLevelProgress(): Flow<List<LevelProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearLevelProgress()

    @Query("SELECT * FROM practice_sessions ORDER BY createdAtMillis DESC LIMIT 12")
    fun observeRecentSessions(): Flow<List<PracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSessionEntity)

    @Query("DELETE FROM practice_sessions")
    suspend fun clearSessions()
}

@Database(
    entities = [
        UserProfileEntity::class,
        LevelProgressEntity::class,
        PracticeSessionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ZooDatabase : RoomDatabase() {
    abstract fun zooDao(): ZooDao

    companion object {
        @Volatile
        private var INSTANCE: ZooDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'en'")
            }
        }

        fun getInstance(context: Context): ZooDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZooDatabase::class.java,
                    "zoomath_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
