package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "completed_lessons")
data class CompletedLessonEntity(
    @PrimaryKey val topicId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarked_snippets")
data class BookmarkedSnippetEntity(
    @PrimaryKey val snippetId: String,
    val title: String,
    val language: String,
    val category: String,
    val complexity: String,
    val description: String,
    val code: String,
    val keyTakeaway: String,
    val isUserSaved: Boolean = false,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "research_threads")
data class ResearchThreadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mode: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "research_messages",
    foreignKeys = [
        ForeignKey(
            entity = ResearchThreadEntity::class,
            parentColumns = ["id"],
            childColumns = ["threadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("threadId")]
)
data class ResearchMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val role: String, // "user" or "model"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface MacNetDao {
    @Query("SELECT topicId FROM completed_lessons")
    fun observeCompletedLessonIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLessonComplete(entity: CompletedLessonEntity)

    @Query("DELETE FROM completed_lessons WHERE topicId = :topicId")
    suspend fun unmarkLessonComplete(topicId: String)

    @Query("SELECT * FROM bookmarked_snippets ORDER BY savedAt DESC")
    fun observeBookmarkedSnippets(): Flow<List<BookmarkedSnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnippet(snippet: BookmarkedSnippetEntity)

    @Query("DELETE FROM bookmarked_snippets WHERE snippetId = :snippetId")
    suspend fun removeSnippet(snippetId: String)

    @Query("SELECT * FROM research_threads ORDER BY updatedAt DESC")
    fun observeThreads(): Flow<List<ResearchThreadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThread(thread: ResearchThreadEntity)

    @Query("UPDATE research_threads SET updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun touchThread(threadId: String, updatedAt: Long)

    @Query("DELETE FROM research_threads WHERE id = :threadId")
    suspend fun deleteThread(threadId: String)

    @Query("SELECT * FROM research_messages WHERE threadId = :threadId ORDER BY timestamp ASC")
    fun observeMessages(threadId: String): Flow<List<ResearchMessageEntity>>

    @Query("SELECT * FROM research_messages WHERE threadId = :threadId ORDER BY timestamp ASC")
    suspend fun getMessagesOnce(threadId: String): List<ResearchMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ResearchMessageEntity)
}

@Database(
    entities = [
        CompletedLessonEntity::class,
        BookmarkedSnippetEntity::class,
        ResearchThreadEntity::class,
        ResearchMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MacNetDatabase : RoomDatabase() {
    abstract fun macNetDao(): MacNetDao

    companion object {
        @Volatile
        private var INSTANCE: MacNetDatabase? = null

        fun getInstance(context: Context): MacNetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MacNetDatabase::class.java,
                    "macnet_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
