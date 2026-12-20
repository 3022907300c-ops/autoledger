package com.autoledger.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autoledger.app.data.CategoryTotal
import com.autoledger.app.ui.theme.BrandGreen
import com.autoledger.app.ui.theme.ExpenseGreen
import com.autoledger.app.ui.theme.IncomeRed
import com.autoledger.app.data.Transaction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    expense: Double,
    income: Double,
    categoryTotals: List<CategoryTotal>,
    transactions: List<Transaction>
) {
    Scaffold(topBar = { TopAppBar(title = { Text("统计") }) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("本月收支", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth()) {
                        StatBlock("支出", expense, ExpenseGreen, Modifier.weight(1f))
                        StatBlock("收入", income, IncomeRed, Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("分类占比", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            if (categoryTotals.isEmpty()) {
                Text("暂无支出数据", color = Color.Gray, fontSize = 13.sp)
            } else {
                val colors = listOf(
                    Color(0xFF2E7D6B), Color(0xFFE57373), Color(0xFFFFB74D),
                    Color(0xFF7986CB), Color(0xFF4DB6AC), Color(0xFFBA68C8), Color(0xFFA1887F)
                )
                CategoryBarChart(categoryTotals, colors)

                Spacer(Modifier.height(20.dp))
                categoryTotals.forEachIndexed { index, item ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(12.dp).background(colors[index % colors.size], RoundedCornerShape(3.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(item.category, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text("¥${String.format("%.2f", item.total)}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatBlock(label: String, value: Double, color: Color, modifier: Modifier) {
    Column(modifier) {
        Text(label, color = Color.Gray, fontSize = 13.sp)
        Text("¥${String.format("%.2f", value)}", color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CategoryBarChart(data: List<CategoryTotal>, colors: List<Color>) {
    val max = data.maxOfOrNull { it.total } ?: 1.0
    Card(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        if (data.isEmpty()) return@Card
        val barWidth = 320f / data.size.coerceAtLeast(1)
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val chartH = size.height - 40f
            data.forEachIndexed { index, item ->
                val h = (item.total / max * chartH).toFloat().coerceAtLeast(2f)
                val x = index * barWidth + 8f
                drawRect(
                    color = colors[index % colors.size],
                    topLeft = Offset(x, size.height - 30f - h),
                    size = Size(barWidth - 12f, h)
                )
            }
        }
    }
}
