package com.autoledger.app.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.autoledger.app.data.Transaction
import com.autoledger.app.parser.CategoryMapper
import com.autoledger.app.ui.screens.AddTransactionDialog
import com.autoledger.app.ui.screens.HomeScreen
import com.autoledger.app.ui.screens.SettingsScreen
import com.autoledger.app.ui.screens.StatsScreen

@Composable
fun MainScreen(viewModel: LedgerViewModel) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val transactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    val expense by viewModel.monthExpense.collectAsState()
    val income by viewModel.monthIncome.collectAsState()
    val categoryTotals by viewModel.categoryTotals.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> HomeScreen(
                    transactions = transactions,
                    monthExpense = expense,
                    monthIncome = income,
                    onAddClick = { showAddDialog = true },
                    onSeedDemo = { viewModel.seedDemoData() }
                )
                1 -> StatsScreen(expense, income, categoryTotals, transactions)
                2 -> SettingsScreen(
                    onClearAll = { viewModel.clearAll() },
                    onOpenPermissions = {
                        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        })
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            onDismiss = { showAddDialog = false },
            onSave = { amount, type, merchant, category ->
                viewModel.addTransaction(
                    Transaction(
                        amount = amount,
                        type = type,
                        merchant = merchant,
                        category = category.ifBlank { CategoryMapper.map(merchant) },
                        source = Transaction.SOURCE_MANUAL,
                        timestamp = System.currentTimeMillis()
                    )
                )
                showAddDialog = false
            }
        )
    }
}

private data class TabItem(val label: String, val icon: ImageVector)
private val tabs = listOf(
    TabItem("明细", Icons.Default.Home),
    TabItem("统计", Icons.Default.BarChart),
    TabItem("设置", Icons.Default.Settings)
)
