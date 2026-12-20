package com.autoledger.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autoledger.app.data.Transaction
import com.autoledger.app.ui.theme.BrandGreen
import com.autoledger.app.ui.theme.IncomeRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    transactions: List<Transaction>,
    monthExpense: Double,
    monthIncome: Double,
    onAddClick: () -> Unit,
    onSeedDemo: () -> Unit
) {
    val monthFmt = remember { SimpleDateFormat("yyyy年M月", Locale.CHINA) }
    val dayFmt = remember { SimpleDateFormat("M月d日 HH:mm", Locale.CHINA) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick, containerColor = BrandGreen) {
                Icon(Icons.Default.Add, contentDescription = "记一笔", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                SummaryCard(monthExpense, monthIncome, monthFmt.format(Date()))
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyState(onSeedDemo = onSeedDemo)
                }
            } else {
                item {
                    Text(
                        "流水明细",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
                items(transactions, key = { it.id }) { tx ->
                    TransactionRow(tx, dayFmt)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color(0xFFEEEEEE))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(expense: Double, income: Double, month: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BrandGreen)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(month, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text("本月支出", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            Text("¥ ${String.format("%.2f", expense)}", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row {
                Text("收入 ¥${String.format("%.2f", income)}", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.width(20.dp))
                Text("结余 ¥${String.format("%.2f", income - expense)}", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: Transaction, dayFmt: SimpleDateFormat) {
    val sourceLabel = when (tx.source) {
        Transaction.SOURCE_NOTIFICATION -> "通知"
        Transaction.SOURCE_SMS -> "短信"
        else -> "手动"
    }
    val amountColor = if (tx.type == Transaction.TYPE_INCOME) IncomeRed else Color(0xFF333333)
    val sign = if (tx.type == Transaction.TYPE_INCOME) "+" else "-"

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).background(BrandGreen.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(tx.category.take(1), color = BrandGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(tx.merchant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                "${dayFmt.format(Date(tx.timestamp))} · $sourceLabel${if (tx.category.isNotBlank()) " · ${tx.category}" else ""}",
                fontSize = 12.sp, color = Color.Gray
            )
        }
        Text(
            "$sign¥${String.format("%.2f", tx.amount)}",
            color = amountColor,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun EmptyState(onSeedDemo: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("还没有记录", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "开启权限后，消费通知会自动入账；\n也可以点右下角手动记一笔。",
            fontSize = 13.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onSeedDemo) { Text("填充示例数据预览") }
    }
}
