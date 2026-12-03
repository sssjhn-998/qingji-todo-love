package com.qingji.todo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingji.todo.love.LoveConfig
import com.qingji.todo.love.LoveStats
import com.qingji.todo.love.SpecialOccasion
import com.qingji.todo.love.SplashLaunchMode
import com.qingji.todo.ui.theme.LocalLoveSkin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

/**
 * 专属启动开屏欢迎页：
 * - FIRST_TIME：首次打开全屏仪式感欢迎页，等待点击底部按钮平滑淡出，不被权限弹窗打断
 * - DAILY：日常冷启动约 1.35 秒轻盈开屏，支持点击任意位置立即跳过；特殊日期自动切换限定视觉与祝福语
 */
@Composable
fun LoveSplashOverlay(
    mode: SplashLaunchMode,
    stats: LoveStats,
    onFinish: () -> Unit
) {
    if (mode == SplashLaunchMode.NONE) return

    val skin = LocalLoveSkin.current
    val dark = isSystemInDarkTheme()
    val scope = rememberCoroutineScope()

    val enterAlpha = remember(mode) { Animatable(0f) }
    val enterScale = remember(mode) { Animatable(0.95f) }
    val exitAlpha = remember(mode) { Animatable(1f) }
    var isExiting by remember(mode) { mutableStateOf(false) }

    val triggerExit: () -> Unit = remember(mode) {
        {
            if (!isExiting) {
                isExiting = true
                scope.launch {
                    exitAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                    )
                    onFinish()
                }
            }
        }
    }

    LaunchedEffect(mode) {
        launch {
            enterAlpha.animateTo(1f, tween(durationMillis = 520, easing = EaseOutCubic))
        }
        launch {
            enterScale.animateTo(1f, tween(durationMillis = 620, easing = EaseOutCubic))
        }
        if (mode == SplashLaunchMode.DAILY) {
            delay(1350L)
            triggerExit()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_shimmer")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_phase"
    )
    val heartPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heart_pulse"
    )

    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    val isSpecialDay = stats.specialOccasion != SpecialOccasion.NONE

    val bgGradient = if (dark) {
        skin.splashDarkGradient
    } else {
        skin.splashLightGradient
    }

    val hour = remember { LocalTime.now().hour }
    val quoteSeed = remember { (System.currentTimeMillis() / 1000L).toInt() }
    val dailyQuote = remember(stats.specialOccasion, hour, quoteSeed) {
        if (isSpecialDay) {
            LoveConfig.specialDaySplashQuote(stats.specialOccasion, stats.anniversaryYears)
        } else {
            LoveConfig.dailySplashQuote(hour, quoteSeed)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(Brush.verticalGradient(bgGradient))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (mode == SplashLaunchMode.DAILY) {
                        triggerExit()
                    }
                }
            )
    ) {
        // 纯 Compose 绘制细腻柔和光晕与星光微粒（60/120fps 顺滑无大图负担）
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val orb1 = Offset(
                x = w * 0.22f + cos(driftPhase) * 24f,
                y = h * 0.20f + sin(driftPhase) * 20f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = if (dark) 0.22f else 0.16f), Color.Transparent),
                    center = orb1,
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = orb1
            )

            val orb2 = Offset(
                x = w * 0.80f - sin(driftPhase) * 22f,
                y = h * 0.72f + cos(driftPhase) * 26f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = if (dark) 0.20f else 0.14f), Color.Transparent),
                    center = orb2,
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = orb2
            )

            // 细腻微光星点
            val sparkles = listOf(
                Triple(0.18f, 0.30f, 3.2f),
                Triple(0.82f, 0.24f, 4.0f),
                Triple(0.74f, 0.42f, 2.8f),
                Triple(0.24f, 0.64f, 3.4f),
                Triple(0.66f, 0.78f, 3.0f),
                Triple(0.36f, 0.18f, 2.6f)
            )
            sparkles.forEachIndexed { idx, (fx, fy, r) ->
                val twinkle = 0.35f + 0.55f * ((sin(driftPhase * 1.4f + idx * 1.1f) + 1f) * 0.5f)
                val sparkleColor = if (isSpecialDay && idx % 2 == 0) accent else primary
                drawCircle(
                    color = sparkleColor.copy(alpha = twinkle * (if (dark) 0.55f else 0.42f)),
                    radius = r.dp.toPx(),
                    center = Offset(w * fx, h * fy + sin(driftPhase + idx) * 8f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 30.dp, vertical = 32.dp)
                .alpha(enterAlpha.value)
                .scale(enterScale.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部留白 / 日常轻开屏右上角轻点跳过提示
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (mode == SplashLaunchMode.DAILY) {
                    Text(
                        text = "轻点跳过",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // 中央主视觉
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSpecialDay && mode == SplashLaunchMode.DAILY) {
                    Surface(
                        shape = CircleShape,
                        color = primary.copy(alpha = if (dark) 0.22f else 0.12f),
                        border = BorderStroke(0.8.dp, primary.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (stats.specialOccasion == SpecialOccasion.BIRTHDAY) {
                                    Icons.Rounded.Cake
                                } else {
                                    Icons.Rounded.AutoAwesome
                                },
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = LoveConfig.specialDayBadge(stats.specialOccasion, stats.anniversaryYears),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                // 极简定制爱心徽标
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (dark) 0.86f else 0.92f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.22f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(if (mode == SplashLaunchMode.FIRST_TIME) 76.dp else 64.dp)
                        .scale(heartPulse)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSpecialDay && stats.specialOccasion == SpecialOccasion.BIRTHDAY) {
                                Icons.Rounded.Cake
                            } else {
                                Icons.Rounded.Favorite
                            },
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(if (mode == SplashLaunchMode.FIRST_TIME) 34.dp else 28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                if (mode == SplashLaunchMode.FIRST_TIME) {
                    Text(
                        text = "Hi，${LoveConfig.NICKNAME}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = CircleShape,
                        color = primary.copy(alpha = if (dark) 0.20f else 0.10f),
                        border = BorderStroke(0.6.dp, primary.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = "${LoveConfig.COUPLE_SHORT}  ·  ${LoveConfig.LOVE_START_DISPLAY} → Today",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            color = primary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "我们已经在一起第 ${stats.daysTogether} 天 ♥",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = if (dark) 0.72f else 0.78f),
                        border = BorderStroke(0.6.dp, primary.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = LoveConfig.FIRST_WELCOME_MESSAGE,
                            fontSize = 15.sp,
                            lineHeight = 25.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp)
                        )
                    }
                } else {
                    // 日常轻盈开屏 / 特殊日期限定开屏
                    Text(
                        text = LoveConfig.APP_DISPLAY_NAME,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "在一起第 ${stats.daysTogether} 天 ♥",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = dailyQuote,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = if (isSpecialDay) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSpecialDay) FontWeight.Medium else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // 底部按钮 / 落款
            if (mode == SplashLaunchMode.FIRST_TIME) {
                Button(
                    onClick = triggerExit,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .height(52.dp)
                ) {
                    Text(
                        text = LoveConfig.FIRST_WELCOME_BUTTON_TEXT,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }
            } else {
                Text(
                    text = "${LoveConfig.LOVE_START_DISPLAY} · ${LoveConfig.COUPLE_SHORT}",
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            }
        }
    }
}
