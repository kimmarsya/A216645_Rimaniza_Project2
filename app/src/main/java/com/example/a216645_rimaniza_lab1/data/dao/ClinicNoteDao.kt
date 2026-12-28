package com.example.a216645_rimaniza_lab1.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.a216645_rimaniza_lab1.data.entity.ClinicNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicNoteDao {

    // CREATE
    @Insert
    suspend fun insertNote(
        note: ClinicNoteEntity
    ): Long

    // READ
    @Query(
        """
        SELECT * FROM clinic_visit_notes
        WHERE ownerUid = :ownerUid
        ORDER BY visitDate DESC, id DESC
        """
    )
    fun getAllNotes(
        ownerUid: String
    ): Flow<List<ClinicNoteEntity>>

    // GET SPECIFIC NOTE
    @Query(
        """
        SELECT * FROM clinic_visit_notes
        WHERE id = :noteId
        AND ownerUid = :ownerUid
        LIMIT 1
        """
    )
    suspend fun getNote(
        noteId: Long,
        ownerUid: String
    ): ClinicNoteEntity?

    // DELETE
    @Query(
        """
        DELETE FROM clinic_visit_notes
        WHERE id = :noteId
        AND ownerUid = :ownerUid
        """
    )
    suspend fun deleteNote(
        noteId: Long,
        ownerUid: String
    ): Int
}