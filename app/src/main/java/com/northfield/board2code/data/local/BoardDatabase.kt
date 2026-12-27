package com.northfield.board2code.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardDao {
    @Query("SELECT * FROM boards ORDER BY updatedAtMillis DESC")
    fun observeAllBoards(): Flow<List<BoardEntity>>

    @Query("SELECT * FROM boards ORDER BY updatedAtMillis DESC")
    suspend fun getAllBoardsOnce(): List<BoardEntity>

    @Query("SELECT * FROM boards WHERE id = :id LIMIT 1")
    suspend fun getBoardById(id: String): BoardEntity?

    @Upsert
    suspend fun upsertBoard(board: BoardEntity)

    @Upsert
    suspend fun upsertBoards(boards: List<BoardEntity>)

    @Query("DELETE FROM boards WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM boards")
    suspend fun count(): Int
}

@Database(
    entities = [BoardEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class BoardDatabase : RoomDatabase() {
    abstract fun boardDao(): BoardDao
}
