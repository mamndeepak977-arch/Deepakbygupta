package com.example.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_translations")
data class SavedTranslation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val originalText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_preferences")
data class UserPreference(
    @PrimaryKey val id: Int = 1,
    val youtubeClicked: Boolean = false,
    val instagramClicked: Boolean = false,
    val completedOnboarding: Boolean = false,
    val quizHighScore: Int = 0
)

@Dao
interface SavedTranslationDao {
    @Query("SELECT * FROM saved_translations ORDER BY timestamp DESC")
    fun getAllSaved(): Flow<List<SavedTranslation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(translation: SavedTranslation)

    @Delete
    suspend fun delete(translation: SavedTranslation)

    @Query("DELETE FROM saved_translations WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface UserPreferenceDao {
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    fun getPreferenceFlow(): Flow<UserPreference?>

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreference(): UserPreference?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preference: UserPreference)
}

@Database(entities = [SavedTranslation::class, UserPreference::class], version = 1, exportSchema = false)
abstract class BoloDatabase : RoomDatabase() {
    abstract val savedTranslationDao: SavedTranslationDao
    abstract val userPreferenceDao: UserPreferenceDao

    companion object {
        @Volatile
        private var INSTANCE: BoloDatabase? = null

        fun getInstance(context: Context): BoloDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BoloDatabase::class.java,
                    "bolo_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
