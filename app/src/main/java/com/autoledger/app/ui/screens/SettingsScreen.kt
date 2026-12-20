package com.autoledger.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autoledger.app.ui.theme.BrandGreen
import com.autoledger.app.ui.theme.IncomeRed
import com.autoledger.app.util.Permissions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onClearAll: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val context = LocalContext.current
    var showConfirm by remember { mutableStateOf(false) }

    val smsOn = Permissions.smsGranted(context)
    val notifOn = Permissions.notificationListenerGranted(context)

    Scaffold(topBar = { TopAppBar(title = { Text("设置与隐私") }) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            Text("自动读取权限", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    StatusRow("支付通知读取", notifOn)
                    HorizontalDivider(Modifier.padding(vertical = 12.dp))
                    StatusRow("交易短信读取", smsOn)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenPermissions,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                    ) { Text("前往权限设置") }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("数据管理", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("所有数据仅保存在本机，卸载应用即被清除。", fontSize = 13.sp, color = Color.Gray)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = IncomeRed)
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("清除所有记账数据")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("关于", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                "AutoLedger v1.0.0\n\n本应用遵循数据最小化原则：不上传、不共享、不用于广告。\n短信权限遵循 Google Play“借助短信进行的资金管理”例外，本地解析后立即丢弃原文。",
                fontSize = 13.sp, color = Color.Gray, lineHeight = 20.sp
            )
            Spacer(Modifier.height(40.dp))
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("确认清除？") },
            text = { Text("将删除本机所有记账数据，此操作不可恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    showConfirm = false
                    Toast.makeText(context, "已清除", Toast.LENGTH_SHORT).show()
                }) { Text("确认清除", color = IncomeRed) }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun StatusRow(label: String, granted: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, modifier = Modifier.weight(1f))
        AssistChip(
            onClick = {},
            label = { Text(if (granted) "已开启" else "未开启") },
            colors = AssistChipDefaults.assistChipColors(
                labelColor = if (granted) BrandGreen else Color.Gray
            )
        )
    }
}
