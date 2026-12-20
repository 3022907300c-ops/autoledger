package com.autoledger.app.parser

import com.autoledger.app.data.Transaction
import org.junit.Assert.*
import org.junit.Test

/** 用真实样本验证解析引擎，防止规则回归。 */
class TransactionParserTest {

    @Test
    fun `解析微信支付通知为支出`() {
        val result = TransactionParser.parse(
            title = "微信支付",
            body = "微信支付收款 ¥32.50，商户：美团外卖",
            timestamp = System.currentTimeMillis(),
            source = Transaction.SOURCE_NOTIFICATION
        )
        assertNotNull(result)
        assertEquals(32.50, result!!.amount, 0.001)
        assertEquals(Transaction.TYPE_EXPENSE, result.type)
        assertEquals("餐饮", result.category)
    }

    @Test
    fun `解析银行短信收入`() {
        val result = TransactionParser.parse(
            title = "95588",
            body = "您尾号1234的账户已到账工资5200.00元",
            timestamp = System.currentTimeMillis(),
            source = Transaction.SOURCE_SMS
        )
        assertNotNull(result)
        assertEquals(5200.00, result!!.amount, 0.001)
        assertEquals(Transaction.TYPE_INCOME, result.type)
    }

    @Test
    fun `验证码被过滤`() {
        val result = TransactionParser.parse(
            title = "支付宝",
            body = "您的验证码是 884213，请勿告知他人",
            timestamp = System.currentTimeMillis(),
            source = Transaction.SOURCE_NOTIFICATION
        )
        assertNull(result)
    }

    @Test
    fun `营销推送被过滤`() {
        val result = TransactionParser.parse(
            title = "京东",
            body = "限时立减99元，快来领红包！",
            timestamp = System.currentTimeMillis(),
            source = Transaction.SOURCE_NOTIFICATION
        )
        assertNull(result)
    }

    @Test
    fun `千分位金额解析`() {
        val result = TransactionParser.parse(
            title = "招商银行",
            body = "您尾号8888的信用卡消费人民币1,280.00元",
            timestamp = System.currentTimeMillis(),
            source = Transaction.SOURCE_SMS,
            merchantHint = "招商银行"
        )
        assertNotNull(result)
        assertEquals(1280.00, result!!.amount, 0.001)
    }
}
