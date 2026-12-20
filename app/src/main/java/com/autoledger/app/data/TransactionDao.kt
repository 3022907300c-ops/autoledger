package com.autoledger.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE confirmed = 0 ORDER BY timestamp DESC")
    fun observePending(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :from AND timestamp < :to ORDER BY timestamp DESC")
    fun observeRange(from: Long, to: Long): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction): Long

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    /** 按去重键查询，在时间窗内是否已存在同键记录 */
    @Query("SELECT * FROM transactions WHERE dedupeKey = :key AND timestamp BETWEEN :start AND :end LIMIT 1")
    suspend fun findByDedupeKey(key: String, start: Long, end: Long): Transaction?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND timestamp >= :from AND timestamp < :to")
    suspend fun sumByType(type: Int, from: Long, to: Long): Double?

    @Query("SELECT category, SUM(amount) AS total FROM transactions WHERE type = 0 AND timestamp >= :from AND timestamp < :to GROUP BY category ORDER BY total DESC")
    suspend fun categoryTotals(from: Long, to: Long): List<CategoryTotal>
}

data class CategoryTotal(val category: String, val total: Double)
