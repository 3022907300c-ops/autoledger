package com.autoledger.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.autoledger.app.AppContainer
import com.autoledger.app.data.CategoryTotal
import com.autoledger.app.data.Transaction
import com.autoledger.app.data.TransactionRepository
import com.autoledger.app.model.ParsedTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class LedgerViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    val allTransactions = repository.allTransactions
    val pendingTransactions = repository.pendingTransactions

    private val _monthExpense = MutableStateFlow(0.0)
    val monthExpense: StateFlow<Double> = _monthExpense.asStateFlow()

    private val _monthIncome = MutableStateFlow(0.0)
    val monthIncome: StateFlow<Double> = _monthIncome.asStateFlow()

    private val _categoryTotals = MutableStateFlow<List<CategoryTotal>>(emptyList())
    val categoryTotals: StateFlow<List<CategoryTotal>> = _categoryTotals.asStateFlow()

    init {
        refreshMonth()
        viewModelScope.launch {
            allTransactions.collect { refreshMonth() }
        }
    }

    fun refreshMonth() {
        val (from, to) = currentMonthRange()
        viewModelScope.launch {
            _monthExpense.value = repository.expenseSum(from, to)
            _monthIncome.value = repository.incomeSum(from, to)
            _categoryTotals.value = repository.categoryTotals(from, to)
        }
    }

    fun addTransaction(transaction: Transaction) = viewModelScope.launch {
        repository.insert(transaction)
    }

    fun addParsed(parsed: ParsedTransaction) = viewModelScope.launch {
        repository.insertParsed(parsed)
    }

    fun update(transaction: Transaction) = viewModelScope.launch {
        repository.update(transaction)
    }

    fun delete(transaction: Transaction) = viewModelScope.launch {
        repository.delete(transaction)
    }

    fun clearAll() = viewModelScope.launch {
        repository.clearAll()
        refreshMonth()
    }

    /** 演示用：注入几笔示例交易，便于无权限时也能看到界面效果 */
    fun seedDemoData() = viewModelScope.launch {
        val now = System.currentTimeMillis()
        val demos = listOf(
            Transaction(0, 32.50, Transaction.TYPE_EXPENSE, "美团外卖", "餐饮", Transaction.SOURCE_NOTIFICATION, now - 3_600_000),
            Transaction(0, 128.00, Transaction.TYPE_EXPENSE, "京东商城", "购物", Transaction.SOURCE_SMS, now - 86_400_000),
            Transaction(0, 26.00, Transaction.TYPE_EXPENSE, "滴滴出行", "交通", Transaction.SOURCE_NOTIFICATION, now - 172_800_000),
            Transaction(0, 5200.00, Transaction.TYPE_INCOME, "工资到账", "收入", Transaction.SOURCE_SMS, now - 259_200_000),
            Transaction(0, 19.90, Transaction.TYPE_EXPENSE, "瑞幸咖啡", "餐饮", Transaction.SOURCE_NOTIFICATION, now - 345_600_000),
            Transaction(0, 268.00, Transaction.TYPE_EXPENSE, "盒马鲜生", "购物", Transaction.SOURCE_MANUAL, now - 432_000_000)
        )
        demos.forEach { repository.insert(it) }
        refreshMonth()
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val from = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return from to cal.timeInMillis
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LedgerViewModel(AppContainer.repository(context)) as T
        }
    }
}
