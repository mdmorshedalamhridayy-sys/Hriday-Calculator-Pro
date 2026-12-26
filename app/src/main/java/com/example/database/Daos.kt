package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY isPinned DESC, timestamp DESC")
    fun observeAll(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY isPinned DESC, timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<HistoryEntity>>

    @Query(
        "SELECT * FROM calculation_history " +
            "WHERE expression LIKE '%' || :query || '%' " +
            "OR result LIKE '%' || :query || '%' " +
            "OR toolName LIKE '%' || :query || '%' " +
            "OR category LIKE '%' || :query || '%' " +
            "ORDER BY isPinned DESC, timestamp DESC"
    )
    fun search(query: String): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    suspend fun getAllSnapshot(): List<HistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<HistoryEntity>)

    @Query("UPDATE calculation_history SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history WHERE isPinned = 0")
    suspend fun clearUnpinned()

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

@Dao
interface FavoriteDao {
    @Query("SELECT toolId FROM favorite_tools ORDER BY addedAt DESC")
    fun observeIds(): Flow<List<String>>

    @Query("SELECT * FROM favorite_tools ORDER BY addedAt DESC")
    suspend fun getAllSnapshot(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(entity: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addAll(entities: List<FavoriteEntity>)

    @Query("DELETE FROM favorite_tools WHERE toolId = :toolId")
    suspend fun remove(toolId: String)

    @Query("DELETE FROM favorite_tools")
    suspend fun clearAll()
}

@Dao
interface DailyStatsDao {
    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC LIMIT :days")
    fun observeRecentDays(days: Int = 14): Flow<List<DailyStatsEntity>>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey")
    fun observeDay(dateKey: String): Flow<DailyStatsEntity?>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey")
    suspend fun getDay(dateKey: String): DailyStatsEntity?

    @Query("SELECT COALESCE(SUM(calculationCount), 0) FROM daily_stats")
    fun observeTotalCalculations(): Flow<Int>

    @Query("SELECT COALESCE(SUM(toolsUsedCount), 0) FROM daily_stats")
    fun observeTotalToolsUsed(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyStatsEntity)

    @Query("DELETE FROM daily_stats")
    suspend fun clearAll()
}
