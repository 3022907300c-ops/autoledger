package com.autoledger.app.data

import com.autoledger.app.model.ParsedTransaction
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

/**
 * 唯一数据入口。负责去重、写入与查询，UI 与采集层都只通过它访问数据库。
 * 采用手动单例注入，避免引入 Hilt 等额外依赖。
 */
class TransactionRepository(
    private val dao: TransactionDao
) {
    val allTransactions: Flow<List<Transaction>> = dao.observeAll()
    val pendingTransactions: Flow<List<Transaction>> = dao.observePending()

    fun range(from: Long, to: Long): Flow<List<Transaction>> = dao.observeRange(from, to)

    /**
     * 写入解析结果。若时间窗内存在相同去重键，则视为重复（通知+短信同笔）丢弃。
     * @return 实际插入的行号，重复时返回 -1
     */
    suspend fun insertParsed(parsed: ParsedTransaction): Long {
        val window = TimeUnit.SECONDS.toMillis(90)
        val existing = dao.findByDedupeKey(parsed.dedupeKey, parsed.timestamp - window, parsed.timestamp + window)
        if (existing != null) return -1L
        return dao.insert(
            Transaction(
                amount = parsed.amount,
                type = parsed.type,
                merchant = parsed.merchant,
                category = parsed.category,
                source = parsed.source,
                timestamp = parsed.timestamp,
                note = parsed.note,
                confirmed = parsed.confirmed,
                dedupeKey = parsed.dedupeKey
            )
        )
    }

    suspend fun insert(transaction: Transaction) = dao.insert(transaction)

    suspend fun update(transaction: Transaction) = dao.update(transaction)

    suspend fun delete(transaction: Transaction) = dao.delete(transaction)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.deleteAll()

    suspend fun expenseSum(from: Long, to: Long): Double = dao.sumByType(Transaction.TYPE_EXPENSE, from, to) ?: 0.0

    suspend fun incomeSum(from: Long, to: Long): Double = dao.sumByType(Transaction.TYPE_INCOME, from, to) ?: 0.0

    suspend fun categoryTotals(from: Long, to: Long): List<CategoryTotal> = dao.categoryTotals(from, to)
}
