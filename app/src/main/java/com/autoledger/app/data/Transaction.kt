package com.autoledger.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 一笔交易记录。只保存结构化字段，不保存通知/短信原文（最小化留存原则）。
 */
@Entity(
    tableName = "transactions",
    indices = [Index(value = ["timestamp"]), Index(value = ["dedupeKey"], unique = false)]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 正数金额 */
    val amount: Double,

    /** 0=支出 1=收入 */
    val type: Int,

    /** 商户 / 来源名称 */
    val merchant: String,

    /** 消费分类 */
    val category: String,

    /** 0=通知 1=短信 2=手动 */
    val source: Int,

    /** 交易时间戳（毫秒） */
    val timestamp: Long,

    val note: String = "",

    /** 是否已由用户确认（解析不确定的进入待确认） */
    val confirmed: Boolean = true,

    /** 去重键：金额+商户+时间窗，防止通知与短信重复记账 */
    val dedupeKey: String = ""
) {
    companion object {
        const val SOURCE_NOTIFICATION = 0
        const val SOURCE_SMS = 1
        const val SOURCE_MANUAL = 2

        const val TYPE_EXPENSE = 0
        const val TYPE_INCOME = 1
    }
}
