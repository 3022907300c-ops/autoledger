package com.autoledger.app.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.autoledger.app.AppContainer
import com.autoledger.app.data.Transaction
import com.autoledger.app.parser.TransactionParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * 通知栏监听服务：仅当用户在系统“通知使用权”中授权后才会被绑定。
 * 捕获支付/银行 App 的到账消费通知，解析入账；验证码/营销类由解析引擎过滤。
 *
 * 注意 Android 15+ 会将敏感通知内容隐去（正文变为 Sensitive notification content hidden），
 * 此时解析引擎提取不到金额，自动跳过 —— 需短信/手动路径兜底。
 */
class LedgerNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 只处理这些来源包的通知，避免读取无关应用内容（最小化原则） */
    private val watchedPackages = setOf(
        "com.tencent.mm",            // 微信
        "com.eg.android.AlipayGphone", // 支付宝
        "com.unionpay",              // 云闪付
        "com.chinamobile.mcloud",    // 示例：银行 App 可按需追加
        "com.android.bankabc",       // 农业银行（示例）
        "com.icbc"                   // 工商银行（示例）
        // 上线前用 QUERY_ALL_PACKAGES 之外的白名单方式维护，勿全量枚举
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName !in watchedPackages) return

        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val content = if (bigText.isNotBlank()) bigText else body

        val parsed = TransactionParser.parse(
            title = title,
            body = content,
            timestamp = sbn.postTime,
            source = Transaction.SOURCE_NOTIFICATION,
            merchantHint = packageToMerchant(sbn.packageName)
        ) ?: return

        scope.launch {
            val id = AppContainer.repository(applicationContext).insertParsed(parsed)
            Log.d(TAG, "notification parsed: ${parsed.merchant} ¥${parsed.amount} inserted=$id")
        }
    }

    private fun packageToMerchant(pkg: String): String = when (pkg) {
        "com.tencent.mm" -> "微信支付"
        "com.eg.android.AlipayGphone" -> "支付宝"
        "com.unionpay" -> "云闪付"
        else -> ""
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "LedgerNotifListener"

        /** 检测用户是否已授予通知使用权 */
        fun isEnabled(packageName: String, enabledListeners: Set<String>): Boolean =
            enabledListeners.any { it.contains(packageName) }
    }
}
