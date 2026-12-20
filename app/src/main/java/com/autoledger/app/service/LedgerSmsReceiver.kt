package com.autoledger.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import com.autoledger.app.AppContainer
import com.autoledger.app.data.Transaction
import com.autoledger.app.parser.TransactionParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 短信接收器：解析银行/支付机构交易短信。
 * 合规要点：只处理发件人在白名单内的短信；跳过私人号码；正文本地解析后立即丢弃，不上传。
 *
 * 需要 RECEIVE_SMS 运行时权限（Android 6+），且 Google Play 需提交权限声明表走“资金管理”例外。
 */
class LedgerSmsReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 银行/支付机构短码或号码白名单（示例，上线前按实际发件人维护） */
    private val trustedSenders = setOf(
        "95588", "95533", "95566", "95599", "95598", "95511", "95518",
        "1069", "1065", "1063", "12110", "ALIPAY", "WECHAT", "UNIONPAY"
    )

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val pending = goAsync()

        scope.launch {
            try {
                for (msg in messages) {
                    val sender = msg.originatingAddress.orEmpty()
                    if (!isTrusted(sender)) continue

                    val body = msg.messageBody.orEmpty()
                    val parsed = TransactionParser.parse(
                        title = sender,
                        body = body,
                        timestamp = msg.timestampMillis,
                        source = Transaction.SOURCE_SMS,
                        merchantHint = senderToMerchant(sender)
                    ) ?: continue

                    val id = AppContainer.repository(context.applicationContext).insertParsed(parsed)
                    Log.d(TAG, "sms parsed: ${parsed.merchant} ¥${parsed.amount} inserted=$id")
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun isTrusted(sender: String): Boolean {
        if (sender.length <= 5) return sender in trustedSenders
        return trustedSenders.any { sender.startsWith(it) }
    }

    private fun senderToMerchant(sender: String): String = when {
        sender.startsWith("95588") -> "工商银行"
        sender.startsWith("95533") -> "建设银行"
        sender.startsWith("95566") -> "中国银行"
        sender.startsWith("95599") -> "农业银行"
        sender.contains("ALIPAY", true) -> "支付宝"
        sender.contains("WECHAT", true) -> "微信支付"
        else -> "银行短信"
    }

    companion object {
        private const val TAG = "LedgerSmsReceiver"
    }
}
