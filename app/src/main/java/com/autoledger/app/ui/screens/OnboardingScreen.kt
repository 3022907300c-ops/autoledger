package com.autoledger.app.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autoledger.app.ui.theme.BrandGreen
import com.autoledger.app.util.Permissions

/**
 * 首次启动的授权引导页：先应用内醒目披露，用户点“同意”后才触发系统权限请求。
 * 拒绝任何权限都不会阻断进入主界面（手动记账始终可用）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val context = LocalContext.current

    var smsGranted by remember { mutableStateOf(Permissions.smsGranted(context)) }
    var notifListenerGranted by remember { mutableStateOf(Permissions.notificationListenerGranted(context)) }
    var showDisclosure by remember { mutableStateOf(true) }

    val smsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { smsGranted = Permissions.smsGranted(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { notifListenerGranted = Permissions.notificationListenerGranted(context) }

    LaunchedEffect(Unit) {
        smsGranted = Permissions.smsGranted(context)
        notifListenerGranted = Permissions.notificationListenerGranted(context)
    }

    if (showDisclosure) {
        DisclosurePage(onAgree = { showDisclosure = false })
        return
    }

    Scaffold(topBar = { TopAppBar(title = { Text("开启自动记账") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Text("同意后，记账自动发生", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "按需开启以下权限，可随时在系统设置中撤销。\n不开启也完全可以手动记账。",
                textAlign = TextAlign.Center,
                color = Color.Gray,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(32.dp))

            PermissionCard(
                icon = Icons.Default.NotificationsActive,
                title = "读取支付通知（推荐）",
                desc = "识别微信、支付宝、银行的到账/消费通知，自动入账。需跳转到系统“通知使用权”开启。",
                granted = notifListenerGranted,
                onClick = { if (!notifListenerGranted) settingsLauncher.launch(notifListenerSettingsIntent()) }
            )
            Spacer(Modifier.height(16.dp))
            PermissionCard(
                icon = Icons.Default.Sms,
                title = "读取交易短信（可选）",
                desc = "通知被系统屏蔽时，通过银行交易短信兜底。仅解析银行短信号码，本地处理不上传。",
                granted = smsGranted,
                onClick = { if (!smsGranted) smsLauncher.launch(Permissions.smsPermissions) }
            )
            Spacer(Modifier.height(16.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                PermissionCard(
                    icon = Icons.Default.Campaign,
                    title = "通知提醒（可选）",
                    desc = "记账成功时给你一条轻提示。",
                    granted = Permissions.postNotificationGranted(context),
                    onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
                Spacer(Modifier.height(16.dp))
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("进入记账本", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DisclosurePage(onAgree: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(16.dp))
        Text("你的数据，只属于你", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("自动记账需要读取支付通知与银行短信，我们向你承诺：", fontSize = 15.sp, color = Color.Gray)
        Spacer(Modifier.height(20.dp))
        listOf(
            "仅在本地解析与保存，不上传任何通知或短信原文",
            "只识别银行/支付机构来源，跳过私人号码与验证码",
            "不用于广告，不与任何第三方共享",
            "随时可撤销权限并删除所有数据"
        ).forEach {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandGreen)
                Spacer(Modifier.width(10.dp))
                Text(it, fontSize = 15.sp)
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onAgree,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("我已了解，去设置权限", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    desc: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text(desc, fontSize = 13.sp, color = Color.Gray)
            }
            Spacer(Modifier.width(8.dp))
            if (granted) {
                Icon(Icons.Default.CheckCircle, contentDescription = "已开启", tint = BrandGreen)
            } else {
                Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)) {
                    Text("开启")
                }
            }
        }
    }
}

private fun notifListenerSettingsIntent(): Intent =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:com.autoledger.app")
        }
    }
