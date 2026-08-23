package com.example.data.local

import com.example.data.model.QuickNote
import com.example.data.model.Routine
import kotlinx.coroutines.flow.Flow

class AssistantRepository(
    private val noteDao: NoteDao,
    private val routineDao: RoutineDao
) {
    val allNotes: Flow<List<QuickNote>> = noteDao.getAllNotes()
    val pendingNotes: Flow<List<QuickNote>> = noteDao.getPendingNotes()
    val allRoutines: Flow<List<Routine>> = routineDao.getAllRoutines()

    suspend fun insertNote(note: QuickNote): Long = noteDao.insertNote(note)
    suspend fun updateNote(note: QuickNote) = noteDao.updateNote(note)
    suspend fun deleteNote(note: QuickNote) = noteDao.deleteNote(note)
    suspend fun deleteNoteById(id: Long) = noteDao.deleteNoteById(id)
    suspend fun clearCompletedNotes() = noteDao.clearCompleted()
    suspend fun getPendingNotesCount(): Int = noteDao.getPendingCount()

    suspend fun insertRoutine(routine: Routine): Long = routineDao.insertRoutine(routine)
    suspend fun updateRoutine(routine: Routine) = routineDao.updateRoutine(routine)
    suspend fun deleteRoutine(routine: Routine) = routineDao.deleteRoutine(routine)
    suspend fun recordRoutineExecution(id: Long, timestamp: Long) = routineDao.recordExecution(id, timestamp)
}
