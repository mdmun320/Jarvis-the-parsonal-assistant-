package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.QuickNote
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM quick_notes ORDER BY isPinned DESC, timestamp DESC")
    fun getAllNotes(): Flow<List<QuickNote>>

    @Query("SELECT * FROM quick_notes WHERE isCompleted = 0 ORDER BY timestamp DESC")
    fun getPendingNotes(): Flow<List<QuickNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: QuickNote): Long

    @Update
    suspend fun updateNote(note: QuickNote)

    @Delete
    suspend fun deleteNote(note: QuickNote)

    @Query("DELETE FROM quick_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM quick_notes WHERE isCompleted = 1")
    suspend fun clearCompleted()

    @Query("SELECT COUNT(*) FROM quick_notes WHERE isCompleted = 0")
    suspend fun getPendingCount(): Int
}
