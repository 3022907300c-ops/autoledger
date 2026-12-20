package com.autoledger.app.parser

/** 关键词 → 消费分类的映射。纯函数，便于单测。 */
object CategoryMapper {

    private val rules: List<Pair<String, Set<String>>> = listOf(
        "餐饮" to setOf("美团", "饿了么", "外卖", "餐厅", "餐饮", "咖啡", "星巴克", "瑞幸", "肯德基", "麦当劳", "海底捞", "食", "饭", "菜"),
        "购物" to setOf("淘宝", "天猫", "京东", "拼多多", "唯品会", "购物", "商城", "超市", "便利店", "盒马", "万事顺"),
        "交通" to setOf("滴滴", "高德", "打车", "地铁", "公交", "高铁", "12306", "加油", "中国石油", "中国石化", "停车", "共享单车"),
        "生活缴费" to setOf("水费", "电费", "燃气", "话费", "充值", "宽带", "物业", "房租"),
        "娱乐" to setOf("电影", "影院", "腾讯视频", "爱奇艺", "优酷", "网易云", "QQ音乐", "游戏", "Steam", "会员"),
        "医疗" to setOf("医院", "药店", "药房", "挂号", "医疗", "健康"),
        "教育" to setOf("学费", "培训", "书店", "教育", "课程", "学习"),
        "金融" to setOf("转账", "还款", "信用卡", "银行卡", "理财", "基金", "保险")
    )

    fun map(merchant: String, note: String = ""): String {
        val text = "$merchant $note"
        for ((category, keywords) in rules) {
            if (keywords.any { text.contains(it) }) return category
        }
        return "其他"
    }

    val allCategories: List<String> = rules.map { it.first } + "其他"
}
