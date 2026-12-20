package com.autoledger.app

import android.content.Context
import com.autoledger.app.data.LedgerDatabase
import com.autoledger.app.data.TransactionRepository

/**
 * 轻量服务定位器：手动依赖注入，供 Activity/Service 共用同一个 Repository。
 */
object AppContainer {

    @Volatile
    private var repository: TransactionRepository? = null

    fun repository(context: Context): TransactionRepository {
        return repository ?: synchronized(this) {
            repository ?: TransactionRepository(
                LedgerDatabase.get(context.applicationContext).transactionDao()
            ).also { repository = it }
        }
    }
}
