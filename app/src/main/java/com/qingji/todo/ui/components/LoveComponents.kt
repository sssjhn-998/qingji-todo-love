package com.qingji.todo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qingji.todo.love.LoveConfig
import com.qingji.todo.love.LoveStats
import com.qingji.todo.love.SpecialOccasion
import com.qingji.todo.ota.OtaReleaseInfo
import com.qingji.todo.ota.OtaUiState
import com.qingji.todo.ui.theme.LocalLoveSkin
import com.qingji.todo.ui.theme.LoveSkin
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 首页顶部精致柔和的恋爱纪念日胶囊卡片：
 * - 单击卡片：弹出「我们的时光卡」
 * - 连续点击天数 / 爱心区域 5 次：触发震动并打开隐藏彩蛋「给你的小信」
 */
@Composable
fun LoveAnniversaryBannerCard(
    stats: LoveStats,
    onOpenTimeCard: () -> Unit,
    onTriggerSecretLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val skin = LocalLoveSkin.current
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val primary = MaterialTheme.colorScheme.primary

    var rapidTapCount by remember { mutableIntStateOf(0) }
    var lastTapMillis by remember { mutableLongStateOf(0L) }

    val handleHeartOrDayTap = {
        val now = System.currentTimeMillis()
        if (now - lastTapMillis > 2400L) {
            rapidTapCount = 1
        } else {
            rapidTapCount += 1
        }
        lastTapMillis = now

        if (rapidTapCount >= 5) {
            rapidTapCount = 0
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onTriggerSecretLetter()
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val cardGradient = if (dark) skin.loveCardDarkGradient else skin.loveCardLightGradient
    val subtitle = remember(stats) {
        when (stats.specialOccasion) {
            SpecialOccasion.BIRTHDAY -> "今天是${LoveConfig.BIRTHDAY_DISPLAY_LABEL}，生日快乐 🎂"
            SpecialOccasion.YEARLY_ANNIVERSARY -> "相恋第 ${stats.anniversaryYears} 周年纪念日快乐 ♥"
            SpecialOccasion.MONTHLY_ANNIVERSARY -> "每月 18 日纪念日 · ${stats.exactDurationText}"
            SpecialOccasion.NONE -> {
                val ms = stats.nextMilestone
                if (ms.daysRemaining == 0L) {
                    "${stats.exactDurationText} · 今天就是${ms.label}！"
                } else {
                    "${stats.exactDurationText} · 距${ms.label}还有 ${ms.daysRemaining} 天"
                }
            }
        }
    }

    Surface(
        onClick = onOpenTimeCard,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(0.8.dp, primary.copy(alpha = if (dark) 0.28f else 0.18f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(cardGradient))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧爱心徽章（连续轻点 5 次可触发隐藏小信）
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = if (dark) 0.24f else 0.14f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = handleHeartOrDayTap
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (stats.specialOccasion == SpecialOccasion.BIRTHDAY) {
                            Icons.Rounded.Cake
                        } else {
                            Icons.Rounded.Favorite
                        },
                        contentDescription = "恋爱纪念日",
                        tint = primary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "和你在一起的第 ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // 天数胶囊同样支持连点 5 次触发隐藏小信
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = primary.copy(alpha = if (dark) 0.26f else 0.14f),
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = handleHeartOrDayTap
                            )
                        ) {
                            Text(
                                text = "${stats.daysTogether}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = " 天 ♥",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "查看我们的时光卡",
                    tint = primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * 我们的时光卡（点击纪念日卡片弹出，展示年/月/日、小时数、起始日与下一个纪念日/生日倒计时）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OurTimeCardSheet(
    stats: LoveStats,
    onDismiss: () -> Unit,
    onTriggerSecretLetter: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val skin = LocalLoveSkin.current
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val primary = MaterialTheme.colorScheme.primary
    val dateFmt = remember { DateTimeFormatter.ofPattern("yyyy.MM.dd") }

    var rapidTapCount by remember { mutableIntStateOf(0) }
    var lastTapMillis by remember { mutableLongStateOf(0L) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶部主时光卡
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(0.8.dp, primary.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                if (dark) skin.loveCardDarkGradient else skin.loveCardLightGradient
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = primary.copy(alpha = if (dark) 0.24f else 0.14f),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        val now = System.currentTimeMillis()
                                        rapidTapCount = if (now - lastTapMillis > 2400L) 1 else rapidTapCount + 1
                                        lastTapMillis = now
                                        if (rapidTapCount >= 5) {
                                            rapidTapCount = 0
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onDismiss()
                                            onTriggerSecretLetter()
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "我们的时光卡 · ${LoveConfig.COUPLE_SHORT}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.0.sp,
                            color = primary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "第 ${stats.daysTogether} 天",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${LoveConfig.LOVE_START_DISPLAY}  →  ${stats.today.format(dateFmt)}",
                            fontSize = 12.sp,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 详细数据三宫格（精准时长 / 总小时数）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TimeStatCell(
                    label = "相伴精准时长",
                    value = stats.exactDurationText,
                    modifier = Modifier.weight(1f)
                )
                TimeStatCell(
                    label = "相伴小时数",
                    value = "${stats.hoursTogether} h",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 下一个纪念日倒计时
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "下一个纪念日 · ${stats.nextMilestone.label}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stats.nextMilestone.targetDate.format(dateFmt),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = primary.copy(alpha = if (dark) 0.24f else 0.12f)
                        ) {
                            Text(
                                text = if (stats.nextMilestone.daysRemaining == 0L) "就是今天" else "还有 ${stats.nextMilestone.daysRemaining} 天",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (stats.nextBirthdayDate != null && stats.daysUntilBirthday != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${LoveConfig.NICKNAME}的生日 · ${LoveConfig.BIRTHDAY_DISPLAY_LABEL}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "公历 ${stats.nextBirthdayDate.format(dateFmt)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = if (dark) 0.24f else 0.14f)
                            ) {
                                Text(
                                    text = if (stats.daysUntilBirthday == 0L) "生日快乐 🎂" else "还有 ${stats.daysUntilBirthday} 天",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * 隐藏彩蛋「给你的小信」信纸卡片（连点天数/爱心 5 次触发）
 */
@Composable
fun SecretLetterDialog(
    stats: LoveStats,
    onDismiss: () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val primary = MaterialTheme.colorScheme.primary
    val paperBg = if (dark) Color(0xFF241E1C) else Color(0xFFFFFBF6)
    val ruleLineColor = if (dark) Color(0xFF3A302C) else Color(0xFFF1E5DA)
    val inkColor = if (dark) Color(0xFFF6EDE6) else Color(0xFF3B2F2B)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = paperBg,
            border = BorderStroke(1.dp, primary.copy(alpha = 0.25f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // 细腻信纸横线底纹
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 28.dp.toPx()
                    var y = 78.dp.toPx()
                    while (y < size.height - 64.dp.toPx()) {
                        drawLine(
                            color = ruleLineColor.copy(alpha = 0.7f),
                            start = Offset(24.dp.toPx(), y),
                            end = Offset(size.width - 24.dp.toPx(), y),
                            strokeWidth = 0.8.dp.toPx()
                        )
                        y += step
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MarkEmailRead,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = LoveConfig.SECRET_LETTER_TITLE,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = inkColor
                                )
                                Text(
                                    text = "隐藏彩蛋 · 第 ${stats.daysTogether} 天的悄悄话",
                                    fontSize = 11.sp,
                                    color = primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = LoveConfig.SECRET_LETTER_BODY,
                        fontSize = 14.5.sp,
                        lineHeight = 26.sp,
                        color = inkColor.copy(alpha = 0.92f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "—— ${LoveConfig.SECRET_LETTER_SIGNATURE}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            color = primary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "始于 ${LoveConfig.LOVE_START_DISPLAY} · 已相伴 ${stats.exactDurationText}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("收好这封小信 ♥", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * 特殊日期限定祝福卡片（每月 18 日 / 每年 11 月 18 日 / 农历腊月二十生日，当天仅自动弹出一次）
 */
@Composable
fun SpecialDayBlessingDialog(
    stats: LoveStats,
    onDismiss: () -> Unit
) {
    val skin = LocalLoveSkin.current
    val dark = isSystemInDarkTheme()
    val primary = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, primary.copy(alpha = 0.28f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            if (dark) skin.splashDarkGradient else skin.splashLightGradient
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 26.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = primary.copy(alpha = if (dark) 0.25f else 0.14f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (stats.specialOccasion == SpecialOccasion.BIRTHDAY) {
                                    Icons.Rounded.Cake
                                } else {
                                    Icons.Rounded.AutoAwesome
                                },
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = LoveConfig.specialDayBadge(stats.specialOccasion, stats.anniversaryYears),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = LoveConfig.specialDayHeadline(stats.specialOccasion, stats.anniversaryYears),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = LoveConfig.specialDayMessage(
                            stats.specialOccasion,
                            stats.daysTogether,
                            stats.anniversaryYears
                        ),
                        fontSize = 14.sp,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("收下这份祝福 ♥", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * 换肤与专属外观弹窗（首页右上角一键打开，无需重启实时生效）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSkinSheet(
    currentSkin: LoveSkin,
    splashEnabled: Boolean,
    widgetLoveBadgeEnabled: Boolean,
    onSelectSkin: (LoveSkin) -> Unit,
    onToggleSplashEnabled: (Boolean) -> Unit,
    onToggleWidgetLoveBadge: (Boolean) -> Unit,
    onReplayFirstWelcome: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val primary = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
        ) {
            Text(
                text = "专属主题皮肤",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "切换后立即生效，并自动同步开屏欢迎页与桌面小组件配色",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LoveSkin.entries.forEach { skin ->
                    val selected = skin == currentSkin
                    Surface(
                        onClick = { onSelectSkin(skin) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = if (selected) {
                            BorderStroke(1.8.dp, primary)
                        } else {
                            BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 预览三色圆盘
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(skin.previewBg)
                                    .border(1.dp, skin.previewPrimary.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(skin.previewPrimary)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(skin.previewSecondary)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = skin.displayName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = skin.subtitle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "当前使用",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 欢迎页与小组件纪念日快捷控制
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("启动欢迎页", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "关闭后每次打开将直接秒进首页",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = splashEnabled, onCheckedChange = onToggleSplashEnabled)
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("桌面小组件显示恋爱天数", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "在卡片顶部一角低调展示「在一起第 XXXX 天 ♥」",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = widgetLoveBadgeEnabled, onCheckedChange = onToggleWidgetLoveBadge)
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                onReplayFirstWelcome()
                            }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "重温初次见面欢迎页",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 今日待办全部完成后的「暖心小纸条」（点击可切换下一条夸夸语）
 */
@Composable
fun AllDonePraiseCard(
    noteIndex: Int,
    onNextNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes = LoveConfig.COMPLETION_PRAISE_NOTES
    val safeIdx = ((noteIndex % notes.size) + notes.size) % notes.size
    val primary = MaterialTheme.colorScheme.primary
    val dark = isSystemInDarkTheme()

    Surface(
        onClick = onNextNote,
        shape = RoundedCornerShape(18.dp),
        color = primary.copy(alpha = if (dark) 0.16f else 0.09f),
        border = BorderStroke(0.7.dp, primary.copy(alpha = 0.22f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "今日待办已全部完成 ♥",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notes[safeIdx],
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "换一句",
                tint = primary.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private data class CelebrationParticle(
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val isHeart: Boolean,
    val colorIndex: Int,
    val startXFraction: Float
)

/**
 * 轻盈的爱心 / 星光庆祝粒子动效（纯 Compose Canvas，不阻塞交互）
 */
@Composable
fun CelebrationParticlesOverlay(
    triggerKey: Int,
    onFinished: () -> Unit
) {
    if (triggerKey <= 0) return

    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    val progress = remember(triggerKey) { Animatable(0f) }

    val particles = remember(triggerKey) {
        val rng = Random(triggerKey * 97 + 13)
        List(28) { idx ->
            CelebrationParticle(
                angleRad = (rng.nextFloat() * Math.PI * 2).toFloat(),
                speed = 180f + rng.nextFloat() * 340f,
                sizeDp = 5f + rng.nextFloat() * 6f,
                isHeart = idx % 3 != 0,
                colorIndex = idx % 3,
                startXFraction = 0.25f + rng.nextFloat() * 0.50f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = LinearOutSlowInEasing)
        )
        onFinished()
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        val originY = size.height * 0.38f
        val alpha = (1f - p).coerceIn(0f, 1f)
        val palette = listOf(primary, accent, Color(0xFFF3C57A))

        particles.forEach { item ->
            val originX = size.width * item.startXFraction
            val dx = cos(item.angleRad) * item.speed * p
            val dy = sin(item.angleRad) * item.speed * p - 160f * p + 260f * p * p
            val cx = originX + dx
            val cy = originY + dy
            val color = palette[item.colorIndex].copy(alpha = alpha * 0.9f)
            val r = item.sizeDp.dp.toPx() * (1f - p * 0.25f)

            if (item.isHeart) {
                val path = Path().apply {
                    moveTo(cx, cy + r * 0.7f)
                    cubicTo(cx - r * 1.2f, cy - r * 0.1f, cx - r * 0.7f, cy - r * 1.1f, cx, cy - r * 0.35f)
                    cubicTo(cx + r * 0.7f, cy - r * 1.1f, cx + r * 1.2f, cy - r * 0.1f, cx, cy + r * 0.7f)
                    close()
                }
                drawPath(path, color = color)
            } else {
                // 柔和四角星光
                drawCircle(color = color, radius = r * 0.55f, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * 打开软件自动检测到专属版新版本时弹出的柔和升级弹窗（一键高速下载并安装）
 */
@Composable
fun LoveUpdateDialog(
    otaUiState: OtaUiState,
    onUpdateNow: (OtaReleaseInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val info = when (otaUiState) {
        is OtaUiState.Available -> otaUiState.info
        is OtaUiState.Downloading -> otaUiState.info
        is OtaUiState.ReadyToInstall -> otaUiState.info
        else -> return
    }
    val primary = MaterialTheme.colorScheme.primary
    val isDownloading = otaUiState is OtaUiState.Downloading

    Dialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, primary.copy(alpha = 0.24f)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "发现新版本 v${info.versionName} ♥",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = info.releaseNotes.ifBlank { "为你准备了新的小优化，点击立即升级吧" },
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))

                when (otaUiState) {
                    is OtaUiState.Downloading -> {
                        LinearProgressIndicator(
                            progress = { otaUiState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "高速下载中… ${(otaUiState.progress * 100).toInt()}%",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primary
                        )
                    }
                    is OtaUiState.ReadyToInstall -> {
                        Button(
                            onClick = { onUpdateNow(info) },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("下载完成，立即安装", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    else -> {
                        Button(
                            onClick = { onUpdateNow(info) },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("立即更新 ♥", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = onDismiss) {
                            Text("稍后再说", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
