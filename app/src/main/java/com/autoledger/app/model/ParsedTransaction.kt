package com.autoledger.app.model

import com.autoledger.app.parser.CategoryMapper

/** 解析引擎输出的中间结构，与数据库实体解耦。 */
data class ParsedTransaction(
    val amount: Double,
    val type: Int,
    val merchant: String,
    val category: String,
    val source: Int,
    val timestamp: Long,
    val note: String = "",
    val confirmed: Boolean = true,
    val dedupeKey: String = ""
) {
    companion object {
        fun build(
            amount: Double,
            type: Int,
            merchant: String,
            source: Int,
            timestamp: Long,
            note: String = "",
            confirmed: Boolean = true
        ): ParsedTransaction {
            val category = CategoryMapper.map(merchant, note)
            // 去重键不含 source：通知与短信同笔交易商户名一致、时间接近，可跨源去重
            val key = "${String.format("%.2f", amount)}|$merchant|${timestamp / 1000L}"
            return ParsedTransaction(
                amount = amount,
                type = type,
                merchant = merchant,
                category = category,
                source = source,
                timestamp = timestamp,
                note = note,
                confirmed = confirmed,
                dedupeKey = key
            )
        }
    }
}
