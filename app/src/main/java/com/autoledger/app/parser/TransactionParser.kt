package com.autoledger.app.parser

import com.autoledger.app.model.ParsedTransaction

/**
 * 纯文本解析引擎：从通知/短信正文中提取金额、收支类型、商户。
 * 不依赖任何 Android 框架类，可直接在 JVM 单测中覆盖真实样本。
 */
object TransactionParser {

    // 支出关键词
    private val EXPENSE_WORDS = listOf(
        "支付", "消费", "扣款", "支出", "转出", "付款", "已付", "花费", "扣费", "缴", "购买", "下单"
    )
    // 收入关键词
    private val INCOME_WORDS = listOf(
        "收款", "到账", "收入", "转入", "退款", "退回", "入账", "已收", "收到", "返还"
    )
    // 噪声/验证码关键词：命中则跳过，绝不记账
    private val NOISE_WORDS = listOf(
        "验证码", "校验码", "动态码", "code", "登录", "注册", "找回密码",
        "优惠", "立减", "红包", "抽奖", "活动", "签到", "领取", "推荐", "邀请"
    )

    // 金额正则：覆盖 ¥/￥ 前缀、元/圆 后缀、纯数字（带千分位与两位小数）
    private val AMOUNT_PATTERNS = listOf(
        Regex("""[¥￥]\s*([0-9]{1,3}(?:,[0-9]{3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)"""),
        Regex("""([0-9]{1,3}(?:,[0-9]{3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)\s*[元圆]"""),
        Regex("""(?:金额|支付|消费|扣款|支出|收入|到账|转账|付款)\D{0,6}([0-9]+\.?[0-9]*)""")
    )

    /**
     * 解析一条文本。
     * @param title 通知标题或短信发件人
     * @param body 正文
     * @param timestamp 交易时间
     * @param source 数据来源（见 Transaction.SOURCE_*）
     * @param merchantHint 调用方传入的商户提示（如通知的 packageName 映射），优先级高于文本推断
     * @return 解析成功返回 ParsedTransaction；命中噪声或无金额时返回 null
     */
    fun parse(
        title: String,
        body: String,
        timestamp: Long,
        source: Int,
        merchantHint: String? = null
    ): ParsedTransaction? {
        val full = "$title $body"

        // 1. 噪声过滤：验证码、营销、纯福利类跳过
        if (NOISE_WORDS.any { full.contains(it, ignoreCase = true) }) {
            // 但“退款”是收入，不应被“红包/返还”等噪声误伤，单独放行
            if (!(full.contains("退款") || full.contains("退回"))) return null
        }

        // 2. 金额提取
        val amount = extractAmount(body) ?: extractAmount(title) ?: return null
        if (amount <= 0.0 || amount > 1_000_000.0) return null

        // 3. 收支判断：收入优先（避免“退款”同时含“支付”被判为支出）
        val type = when {
            INCOME_WORDS.any { full.contains(it) } -> 1
            EXPENSE_WORDS.any { full.contains(it) } -> 0
            else -> 0 // 默认支出
        }

        // 4. 商户识别
        val merchant = merchantHint?.takeIf { it.isNotBlank() } ?: extractMerchant(title, body)

        return ParsedTransaction.build(
            amount = amount,
            type = type,
            merchant = merchant,
            source = source,
            timestamp = timestamp,
            confirmed = true
        )
    }

    /** 提取金额，返回第一个合理匹配 */
    private fun extractAmount(text: String): Double? {
        for (pattern in AMOUNT_PATTERNS) {
            val match = pattern.find(text) ?: continue
            val raw = match.groupValues[1].replace(",", "")
            val value = raw.toDoubleOrNull() ?: continue
            if (value > 0) return value
        }
        return null
    }

    /** 从标题/正文中推断商户：取首个命中关键词，否则用标题前 12 字 */
    private fun extractMerchant(title: String, body: String): String {
        val full = "$title $body"
        val known = listOf(
            "微信支付", "支付宝", "银联", "云闪付", "美团", "饿了么", "滴滴", "京东", "淘宝",
            "天猫", "拼多多", "招商银行", "工商银行", "建设银行", "中国银行", "农业银行",
            "交通银行", "邮储银行", "平安银行", "兴业银行"
        )
        known.firstOrNull { full.contains(it) }?.let { return it }
        return title.trim().take(12).ifBlank { "未知商户" }
    }
}
