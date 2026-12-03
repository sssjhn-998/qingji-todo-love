package com.qingji.todo.love

import java.time.LocalDate

/**
 * =========================================================================
 * 森语轻记 · 专属个人配置中心（胡森茂 × 黄语嫣）
 * 后续如需修改称呼、生日、开屏寄语、情话或隐藏小信内容，只需编辑本文件即可！
 * =========================================================================
 */
object LoveConfig {

    // ↓↓↓ 1. 基础定制信息 ↓↓↓

    /** App 显示名称（「森」取自胡森茂，「语」取自黄语嫣） */
    const val APP_DISPLAY_NAME = "森语轻记"

    /** 双方姓名与日常称呼 */
    const val BOYFRIEND_NAME = "胡森茂"
    const val GIRLFRIEND_FULL_NAME = "黄语嫣"
    const val NICKNAME = "小黄"
    const val COUPLE_SHORT = "森茂 × 语嫣"

    /** 恋爱起始日期（按本地时区计算，2023-11-18 当天记为第 1 天） */
    val LOVE_START_DATE: LocalDate = LocalDate.of(2023, 11, 18)
    const val LOVE_START_DISPLAY = "2023.11.18"

    /**
     * 女朋友生日配置（默认：中国农历腊月二十）
     * - 如需改为公历生日，将 BIRTHDAY_IS_LUNAR 设为 false 并修改月/日即可
     */
    const val BIRTHDAY_IS_LUNAR = true
    const val BIRTHDAY_MONTH = 12
    const val BIRTHDAY_DAY = 20
    const val BIRTHDAY_DISPLAY_LABEL = "农历腊月二十"

    // ↓↓↓ 2. 首次启动欢迎页专属寄语 ↓↓↓

    const val FIRST_WELCOME_MESSAGE =
        "这是$BOYFRIEND_NAME 专门为你做的「$APP_DISPLAY_NAME」，愿以后的每一件小事，都有我陪你一起完成。"

    const val FIRST_WELCOME_BUTTON_TEXT = "开启今天的轻记 ♥"

    // ↓↓↓ 3. 隐藏彩蛋「给你的小信」（连点纪念日天数 / 爱心 5 次触发）↓↓↓
    // 可随时替换下面的标题、正文与署名：

    const val SECRET_LETTER_TITLE = "写给${GIRLFRIEND_FULL_NAME}的一封小信"

    const val SECRET_LETTER_BODY =
        "哈哈，被你发现这个藏起来的小角落啦，小黄。\n\n" +
            "其实生活里大多时候都不是什么惊天动地的大事，更多的是提醒你别忘带的东西、按时吃饭的小事，还有每天想和你分享的碎碎念。\n\n" +
            "从 2023 年 11 月 18 日到现在，谢谢你一直那么认真、那么可爱地陪在我身边。我把我们的名字藏进了「森语轻记」里——以后不管日程表上有多少项待办，我都想一直在你清单里的第一行，陪你把每一个平凡的日子都过得闪闪发光。\n\n" +
            "小黄，记得好好照顾自己，开心或不开心的时候，我一直都在。"

    const val SECRET_LETTER_SIGNATURE = "一直偏爱你的 $BOYFRIEND_NAME"

    // ↓↓↓ 4. 时段暖心问候语（首页顶部展示） ↓↓↓

    fun greetingForHour(hour: Int): String = when (hour) {
        in 5..8 -> "早安，$NICKNAME，新的一天慢慢来"
        in 9..11 -> "上午好，$NICKNAME，今天也要顺顺利利"
        in 12..13 -> "午安，$NICKNAME，记得好好吃午饭"
        in 14..17 -> "下午好，$NICKNAME，累了就歇一会儿"
        in 18..20 -> "傍晚好，$NICKNAME，今天辛苦啦"
        in 21..22 -> "晚安呀，$NICKNAME，慢慢放松下来"
        else -> "夜深了，$NICKNAME，早点放下手机休息吧"
    }

    // ↓↓↓ 5. 日常轻开屏短句（按早/午/晚/深夜自动匹配） ↓↓↓

    private val MORNING_SPLASH_QUOTES = listOf(
        "早安小黄，今天也把温柔和好运都留给你",
        "慢慢来，每一件小事都会有好结果",
        "愿今天的阳光和好心情都偏向你",
        "早安，记得吃早餐，别饿着自己呀"
    )

    private val NOON_SPLASH_QUOTES = listOf(
        "小黄，再忙也要好好吃饭，照顾好自己",
        "午后的微风很轻，想你的心意也是",
        "把烦心事一件件划掉，剩下的全是轻松",
        "你认真生活的样子，真的特别迷人"
    )

    private val EVENING_SPLASH_QUOTES = listOf(
        "辛苦啦小黄，把今天的疲惫交给晚风吧",
        "日落很温柔，你比晚霞更值得被偏爱",
        "今天已经做得很棒了，给自己点个赞",
        "不管今天发生什么，我都在你这边"
    )

    private val LATE_NIGHT_SPLASH_QUOTES = listOf(
        "夜深啦小黄，明天的事明天再说，早点睡",
        "愿你今晚好梦，把烦恼都留在今天",
        "快盖好被子，熬夜我会心疼的呀",
        "晚安，明天醒来又是被偏爱的一天"
    )

    fun dailySplashQuote(hour: Int, seed: Int = 0): String {
        val pool = when (hour) {
            in 5..10 -> MORNING_SPLASH_QUOTES
            in 11..16 -> NOON_SPLASH_QUOTES
            in 17..22 -> EVENING_SPLASH_QUOTES
            else -> LATE_NIGHT_SPLASH_QUOTES
        }
        val idx = ((seed % pool.size) + pool.size) % pool.size
        return pool[idx]
    }

    // ↓↓↓ 6. 今日全部完成暖心夸夸语 / 小情话（28 条自然真诚不土味，支持点击切换） ↓↓↓

    val COMPLETION_PRAISE_NOTES = listOf(
        "今天的待办全部清零啦，小黄真棒，奖励自己喝杯喜欢的吧。",
        "一项一项认真做完的样子太可爱了，今天也是满分的一天。",
        "全部搞定！现在是只属于小黄的自由放松时间。",
        "辛苦啦，能把日子安排得井井有条，你真的好厉害。",
        "今天的清单空空的，但对你的喜欢一直满满的。",
        "又完成了一天的小目标，离我们想去的未来更近一步啦。",
        "厉害呀小黄，今天的进度条 100% 达成！",
        "所有事都妥帖收尾了，快去舒舒服服歇一会吧。",
        "看到你把事情都安排得明明白白，真替你开心。",
        "今日任务圆满收官，记得多喝水、伸个懒腰哦。",
        "你总是能把琐碎的日子过得很有秩序感，真好。",
        "全部完成！如果我在身边，现在一定要给你一个大大的拥抱。",
        "今天也发光发亮啦，剩下的时间只用来开心就好。",
        "清零成功！允许小黄理直气壮地摸鱼和躺平。",
        "每划掉一条待办，都觉得离见面和约会更近了一点。",
        "今天已经很努力了，别太苛求自己，你一直都很好。",
        "效率拉满的一天！晚点记得吃顿好吃的犒劳自己。",
        "清单上没有未完成的事了，心里是不是也轻快了许多？",
        "真棒呀小黄，不管大事小事，你都处理得妥妥当当。",
        "恭喜达成今日全清成就，来自$BOYFRIEND_NAME 的专属夸夸已送达 ♥",
        "今天的烦恼已经随着最后一个勾号一起消失啦。",
        "温柔又靠谱的小黄，今天也顺利通关！",
        "事情都做完啦，可以安心追剧、听歌或者发会儿呆。",
        "每一份认真都会被时间好好收藏，你今天特别棒。",
        "打卡圆满完成，记得早点休息，明天继续元气满满。",
        "所有提醒都安静下来了，愿你的心情也一样轻盈。",
        "真想把此刻的掌声和偏爱全都打包送给你。",
        "今日份的优秀已经签收，以后每一天我也都想为你鼓掌。"
    )

    // ↓↓↓ 7. 特殊日期限定祝福文案（生日 / 周年 / 每月 18 日） ↓↓↓

    fun specialDayBadge(occasion: SpecialOccasion, anniversaryYears: Int): String = when (occasion) {
        SpecialOccasion.BIRTHDAY -> "Happy Birthday · $BIRTHDAY_DISPLAY_LABEL"
        SpecialOccasion.YEARLY_ANNIVERSARY -> "相恋第 $anniversaryYears 周年 · 11.18"
        SpecialOccasion.MONTHLY_ANNIVERSARY -> "每月 18 日 · 恋爱纪念日"
        SpecialOccasion.NONE -> ""
    }

    fun specialDayHeadline(occasion: SpecialOccasion, anniversaryYears: Int): String = when (occasion) {
        SpecialOccasion.BIRTHDAY -> "生日快乐，亲爱的${GIRLFRIEND_FULL_NAME} 🎂"
        SpecialOccasion.YEARLY_ANNIVERSARY -> "第 $anniversaryYears 周年快乐，$NICKNAME ♥"
        SpecialOccasion.MONTHLY_ANNIVERSARY -> "又到 18 号啦，纪念日快乐 ♥"
        SpecialOccasion.NONE -> ""
    }

    fun specialDayMessage(occasion: SpecialOccasion, daysTogether: Long, anniversaryYears: Int): String = when (occasion) {
        SpecialOccasion.BIRTHDAY ->
            "今天是$BIRTHDAY_DISPLAY_LABEL，是全世界最珍贵的$NICKNAME 的生日。\n\n" +
                "愿你新的一岁平安喜乐、被温柔包围，想做的事都能如愿。而我只想年年岁岁都陪在你身边，亲口对你说生日快乐。\n—— $BOYFRIEND_NAME"

        SpecialOccasion.YEARLY_ANNIVERSARY ->
            "从 $LOVE_START_DISPLAY 到今天，我们已经牵手走过整整 $anniversaryYears 年、第 $daysTogether 天啦。\n\n" +
                "谢谢你把这么多闪亮的日子分享给我，未来的第 4 年、第 5 年、第很多年，我都想继续和$GIRLFRIEND_FULL_NAME 一起写下去。"

        SpecialOccasion.MONTHLY_ANNIVERSARY ->
            "今天是属于我们的 18 号，我们已经在一起第 $daysTogether 天啦。\n\n" +
                "不需要多隆重的仪式，只想提醒你：在每一个平凡的月份里，$BOYFRIEND_NAME 都依然像第一天那样喜欢你。"

        SpecialOccasion.NONE -> ""
    }

    fun specialDaySplashQuote(occasion: SpecialOccasion, anniversaryYears: Int): String = when (occasion) {
        SpecialOccasion.BIRTHDAY -> "祝亲爱的$GIRLFRIEND_FULL_NAME 生日快乐，岁岁常欢愉，万事皆胜意"
        SpecialOccasion.YEARLY_ANNIVERSARY -> "相恋第 $anniversaryYears 周年快乐，谢谢小黄一直在我身边"
        SpecialOccasion.MONTHLY_ANNIVERSARY -> "18 号纪念日快乐，小黄今天也要被偏爱和好心情包围"
        SpecialOccasion.NONE -> ""
    }
}
