package com.example.repository

import com.example.database.DailyStatsDao
import com.example.database.DailyStatsEntity
import com.example.database.FavoriteDao
import com.example.database.FavoriteEntity
import com.example.database.HistoryDao
import com.example.database.HistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculatorRepository(
    private val historyDao: HistoryDao,
    private val favoriteDao: FavoriteDao,
    private val statsDao: DailyStatsDao
) {
    val allHistory: Flow<List<HistoryEntity>> = historyDao.observeAll()
    val recentHistory: Flow<List<HistoryEntity>> = historyDao.observeRecent(10)
    val favoriteIds: Flow<Set<String>> = favoriteDao.observeIds().map { it.toSet() }
    val recentStats: Flow<List<DailyStatsEntity>> = statsDao.observeRecentDays(14)
    val totalCalculations: Flow<Int> = statsDao.observeTotalCalculations()
    val totalToolsUsed: Flow<Int> = statsDao.observeTotalToolsUsed()

    fun searchHistory(query: String): Flow<List<HistoryEntity>> {
        return if (query.isBlank()) historyDao.observeAll() else historyDao.search(query.trim())
    }

    suspend fun recordCalculation(
        expression: String,
        result: String,
        toolId: String = "basic_calc",
        toolName: String = "Basic Calculator",
        category: String = "Core & Math",
        isToolCalculation: Boolean = false
    ) {
        historyDao.insert(
            HistoryEntity(
                expression = expression,
                result = result,
                toolId = toolId,
                toolName = toolName,
                category = category
            )
        )
        val key = todayKey()
        val existing = statsDao.getDay(key) ?: DailyStatsEntity(dateKey = key)
        statsDao.upsert(
            existing.copy(
                calculationCount = existing.calculationCount + 1,
                toolsUsedCount = existing.toolsUsedCount + if (isToolCalculation) 1 else 0,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    suspend fun togglePin(item: HistoryEntity) {
        historyDao.setPinned(item.id, !item.isPinned)
    }

    suspend fun deleteHistory(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearUnpinnedHistory() {
        historyDao.clearUnpinned()
    }

    suspend fun clearAllHistory() {
        historyDao.clearAll()
    }

    suspend fun toggleFavorite(toolId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteDao.remove(toolId)
        } else {
            favoriteDao.add(FavoriteEntity(toolId = toolId))
        }
    }

    suspend fun exportBackupJson(): String {
        val history = historyDao.getAllSnapshot()
        val favorites = favoriteDao.getAllSnapshot()
        val root = JSONObject().apply {
            put("app", "Hriday Calculator Pro")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("history", JSONArray().apply {
                history.forEach { h ->
                    put(JSONObject().apply {
                        put("expression", h.expression)
                        put("result", h.result)
                        put("toolId", h.toolId)
                        put("toolName", h.toolName)
                        put("category", h.category)
                        put("timestamp", h.timestamp)
                        put("isPinned", h.isPinned)
                    })
                }
            })
            put("favorites", JSONArray().apply {
                favorites.forEach { f ->
                    put(JSONObject().apply {
                        put("toolId", f.toolId)
                        put("addedAt", f.addedAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Result<Pair<Int, Int>> = runCatching {
        val root = JSONObject(jsonText)
        val historyArr = root.optJSONArray("history") ?: JSONArray()
        val favArr = root.optJSONArray("favorites") ?: JSONArray()

        val historyItems = buildList {
            for (i in 0 until historyArr.length()) {
                val obj = historyArr.getJSONObject(i)
                add(
                    HistoryEntity(
                        expression = obj.optString("expression", ""),
                        result = obj.optString("result", ""),
                        toolId = obj.optString("toolId", "basic_calc"),
                        toolName = obj.optString("toolName", "Basic Calculator"),
                        category = obj.optString("category", "Core & Math"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
            }
        }
        val favItems = buildList {
            for (i in 0 until favArr.length()) {
                val obj = favArr.getJSONObject(i)
                val toolId = obj.optString("toolId", "")
                if (toolId.isNotBlank()) {
                    add(
                        FavoriteEntity(
                            toolId = toolId,
                            addedAt = obj.optLong("addedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }
        if (historyItems.isNotEmpty()) historyDao.insertAll(historyItems)
        if (favItems.isNotEmpty()) favoriteDao.addAll(favItems)
        Pair(historyItems.size, favItems.size)
    }

    companion object {
        fun todayKey(date: Date = Date()): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
    }
}
