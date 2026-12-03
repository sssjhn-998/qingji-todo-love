package com.qingji.todo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingji.todo.data.RepeatRule
import com.qingji.todo.data.SubTask
import com.qingji.todo.data.SubTaskCodec
import com.qingji.todo.data.TodoCategory
import com.qingji.todo.data.TodoItem
import com.qingji.todo.love.LoveConfig
import com.qingji.todo.love.LoveStats
import com.qingji.todo.love.SplashLaunchMode
import com.qingji.todo.oppo.CheckableSetting
import com.qingji.todo.oppo.ColorOsHealthStatus
import com.qingji.todo.oppo.PermissionVerificationFeedback
import com.qingji.todo.ota.OtaReleaseInfo
import com.qingji.todo.ota.OtaUiState
import com.qingji.todo.ui.components.AllDonePraiseCard
import com.qingji.todo.ui.components.CelebrationParticlesOverlay
import com.qingji.todo.ui.components.ColorOsGuideSheet
import com.qingji.todo.ui.components.ColorOsManualConfirmDialog
import com.qingji.todo.ui.components.LoveAnniversaryBannerCard
import com.qingji.todo.ui.components.LoveSplashOverlay
import com.qingji.todo.ui.components.LoveUpdateDialog
import com.qingji.todo.ui.components.OurTimeCardSheet
import com.qingji.todo.ui.components.SecretLetterDialog
import com.qingji.todo.ui.components.SpecialDayBlessingDialog
import com.qingji.todo.ui.components.StartupPermissionCheckDialog
import com.qingji.todo.ui.components.ThemeSkinSheet
import com.qingji.todo.ui.components.TodoEditorSheet
import com.qingji.todo.ui.theme.AppleGreen
import com.qingji.todo.ui.theme.AppleGreenDark
import com.qingji.todo.ui.theme.AppleOrange
import com.qingji.todo.ui.theme.AppleOrangeDark
import com.qingji.todo.ui.theme.AppleRed
import com.qingji.todo.ui.theme.AppleRedDark
import com.qingji.todo.ui.theme.LocalLoveSkin
import com.qingji.todo.ui.theme.LoveSkin
import com.qingji.todo.util.DateTimeUtil
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.random.Random

@Composable
fun MainScreen(
    uiState: MainUiState,
    healthStatus: ColorOsHealthStatus,
    loveStats: LoveStats,
    splashMode: SplashLaunchMode,
    splashEnabled: Boolean,
    externalEditTodoId: Long?,
    onConsumedExternalEdit: () -> Unit,
    showStartupPermissionDialog: Boolean,
    showSettingsSheet: Boolean,
    showThemeSheet: Boolean,
    showColorOsManualConfirmDialog: Boolean,
    showSpecialDayDialog: Boolean,
    showOtaUpdateDialog: Boolean,
    lastVerificationFeedback: PermissionVerificationFeedback?,
    otaUiState: OtaUiState,
    otaAutoPushEnabled: Boolean,
    onSplashFinished: () -> Unit,
    onSelectSkin: (LoveSkin) -> Unit,
    onToggleSplashEnabled: (Boolean) -> Unit,
    onReplayFirstWelcome: () -> Unit,
    onToggleWidgetLoveBadge: (Boolean) -> Unit,
    onDismissStartupDialog: () -> Unit,
    onDismissSpecialDayDialog: () -> Unit,
    onDismissOtaUpdateDialog: () -> Unit,
    onSetShowSettingsSheet: (Boolean) -> Unit,
    onSetShowThemeSheet: (Boolean) -> Unit,
    onConfirmColorOsBackground: (Boolean) -> Unit,
    onDismissColorOsConfirmDialog: () -> Unit,
    onLaunchSettingCheck: (CheckableSetting) -> Unit,
    onSelectFilter: (TodoFilter) -> Unit,
    onSelectCategory: (TodoCategory?) -> Unit,
    onAddTodo: (String, String, Long?, Boolean, RepeatRule, TodoCategory, List<SubTask>) -> Unit,
    onUpdateTodo: (TodoItem) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onPostponeOneDay: (Long, (Long?) -> Unit) -> Unit,
    onDeleteTodo: (TodoItem) -> Unit,
    onRestoreTodo: (TodoItem) -> Unit,
    onClearCompleted: () -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onToggleDynamicIslandPreAlert: (Boolean) -> Unit,
    onAdjustIslandTopOffset: (Int) -> Unit,
    onPreviewDynamicIsland: (Boolean) -> Unit,
    onToggleLockScreenTodo: (Boolean) -> Unit,
    onToggleExcludeFromRecents: (Boolean) -> Unit,
    onTestLockScreenTodo: () -> Unit,
    onOpenLockScreenChannelSettings: () -> Unit,
    onChangeWidgetOpacity: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onToggleOtaAutoPush: (Boolean) -> Unit,
    onCheckOtaNow: () -> Unit,
    onDownloadAndInstallOta: (OtaReleaseInfo) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val currentSkin = LocalLoveSkin.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditor by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<TodoItem?>(null) }
    var showTimeCardSheet by remember { mutableStateOf(false) }
    var showSecretLetterDialog by remember { mutableStateOf(false) }

    // 今日全部完成庆祝动效 + 暖心夸夸小纸条状态
    var previousTodayPending by remember { mutableIntStateOf(-1) }
    var previousAllPending by remember { mutableIntStateOf(-1) }
    var celebrationTrigger by remember { mutableIntStateOf(0) }
    var praiseNoteIndex by remember {
        mutableIntStateOf(Random.nextInt(LoveConfig.COMPLETION_PRAISE_NOTES.size))
    }

    LaunchedEffect(uiState.todayPendingCount, uiState.pendingCount, uiState.completedCount) {
        val clearedToday = previousTodayPending > 0 && uiState.todayPendingCount == 0 && uiState.completedCount > 0
        val clearedAll = previousAllPending > 0 && uiState.pendingCount == 0 && uiState.completedCount > 0
        if (clearedToday || clearedAll) {
            celebrationTrigger += 1
            praiseNoteIndex = (praiseNoteIndex + 1 + Random.nextInt(3)) % LoveConfig.COMPLETION_PRAISE_NOTES.size
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        previousTodayPending = uiState.todayPendingCount
        previousAllPending = uiState.pendingCount
    }

    // 支持从桌面小组件点击标题直达指定待办编辑页
    LaunchedEffect(externalEditTodoId, uiState.allItems) {
        val targetId = externalEditTodoId ?: return@LaunchedEffect
        val matched = uiState.allItems.firstOrNull { it.id == targetId }
        if (matched != null) {
            editingItem = matched
            showEditor = true
            onConsumedExternalEdit()
        }
    }

    val handleDeleteWithUndo: (TodoItem) -> Unit = { target ->
        onDeleteTodo(target)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "已删除「${target.title}」",
                actionLabel = "撤销",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreTodo(target)
            }
        }
    }

    val handlePostpone: (TodoItem) -> Unit = { target ->
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onPostponeOneDay(target.id) { newDue ->
            val label = newDue?.let { DateTimeUtil.formatDueLabel(it) } ?: "明天"
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = "已顺延「${target.title}」至 $label",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val primaryAccent = MaterialTheme.colorScheme.primary
    val redAccent = if (dark) AppleRedDark else AppleRed
    val greenAccent = if (dark) AppleGreenDark else AppleGreen
    val orangeAccent = if (dark) AppleOrangeDark else AppleOrange
    val allAccent = MaterialTheme.colorScheme.secondary

    val currentHour = remember(loveStats.today) { LocalTime.now().hour }
    val greetingText = remember(currentHour) { LoveConfig.greetingForHour(currentHour) }
    val allTodayCleared = uiState.todayPendingCount == 0 && uiState.completedCount > 0 && uiState.pendingCount == 0

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingItem = null
                        showEditor = true
                    },
                    shape = CircleShape,
                    containerColor = primaryAccent,
                    contentColor = Color.White,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "新提醒", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(text = "新提醒", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                // 1. 专属时段问候大标题栏 + 换肤 / 设置按钮
                item(key = "love_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${DateTimeUtil.formatHeaderDate()} · $greetingText",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "提醒事项",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 一键换肤按钮
                            Surface(
                                onClick = { onSetShowThemeSheet(true) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "切换专属皮肤",
                                        tint = primaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // 锁屏、小组件与提醒设置按钮
                            Box {
                                Surface(
                                    onClick = { onSetShowSettingsSheet(true) },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = "小组件、锁屏与提醒设置",
                                            tint = primaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (!healthStatus.coreReady || otaUiState is OtaUiState.Available) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(1.dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(if (otaUiState is OtaUiState.Available) redAccent else orangeAccent)
                                    )
                                }
                            }
                        }
                    }
                }

                // 1.2 恋爱纪念日精致胶囊卡片（单击打开时光卡，连点天数/爱心 5 次触发隐藏小信）
                item(key = "love_anniversary_card") {
                    LoveAnniversaryBannerCard(
                        stats = loveStats,
                        onOpenTimeCard = { showTimeCardSheet = true },
                        onTriggerSecretLetter = { showSecretLetterDialog = true }
                    )
                }

                // 1.4 今日全部完成暖心夸夸小纸条（点击可切换下一条）
                if (allTodayCleared || (uiState.filter == TodoFilter.TODAY && uiState.todayPendingCount == 0 && uiState.completedCount > 0)) {
                    item(key = "all_done_praise") {
                        AllDonePraiseCard(
                            noteIndex = praiseNoteIndex,
                            onNextNote = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                praiseNoteIndex = (praiseNoteIndex + 1) % LoveConfig.COMPLETION_PRAISE_NOTES.size
                            }
                        )
                    }
                }

                // 1.5 手动配置专属源后若发现新版本显示升级条
                if (otaUiState is OtaUiState.Available) {
                    item(key = "ota_banner") {
                        Surface(
                            onClick = { onSetShowSettingsSheet(true) },
                            shape = RoundedCornerShape(16.dp),
                            color = primaryAccent.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.SystemUpdate, null, tint = primaryAccent, modifier = Modifier.size(19.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "发现专属版新版本 v${otaUiState.info.versionName}，点击查看",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primaryAccent
                                    )
                                }
                                Text("升级", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = primaryAccent)
                            }
                        }
                    }
                }

                // 1.6 权限回检即时状态条
                if (lastVerificationFeedback != null && !showStartupPermissionDialog && !showSettingsSheet) {
                    item(key = "verification_feedback") {
                        val fbColor = if (lastVerificationFeedback.succeeded) greenAccent else orangeAccent
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = fbColor.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (lastVerificationFeedback.succeeded) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = fbColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = lastVerificationFeedback.message,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = fbColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!lastVerificationFeedback.succeeded) {
                                    TextButton(onClick = { onLaunchSettingCheck(lastVerificationFeedback.setting) }) {
                                        Text("重试", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fbColor)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. 2×2 智能汇总网格（配色随皮肤柔和协调）
                item(key = "apple_bento_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppleSummaryTile(
                                title = TodoFilter.TODAY.label,
                                count = uiState.todayPendingCount,
                                icon = Icons.Rounded.Today,
                                accentColor = primaryAccent,
                                selected = uiState.filter == TodoFilter.TODAY,
                                onClick = { onSelectFilter(TodoFilter.TODAY) },
                                modifier = Modifier.weight(1f)
                            )
                            AppleSummaryTile(
                                title = TodoFilter.SCHEDULED.label,
                                count = uiState.scheduledCount,
                                icon = Icons.Rounded.CalendarMonth,
                                accentColor = redAccent,
                                selected = uiState.filter == TodoFilter.SCHEDULED,
                                onClick = { onSelectFilter(TodoFilter.SCHEDULED) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppleSummaryTile(
                                title = TodoFilter.ALL.label,
                                count = uiState.pendingCount,
                                icon = Icons.Rounded.Inbox,
                                accentColor = allAccent,
                                selected = uiState.filter == TodoFilter.ALL,
                                onClick = { onSelectFilter(TodoFilter.ALL) },
                                modifier = Modifier.weight(1f)
                            )
                            AppleSummaryTile(
                                title = TodoFilter.COMPLETED.label,
                                count = uiState.completedCount,
                                icon = Icons.Rounded.CheckCircle,
                                accentColor = greenAccent,
                                selected = uiState.filter == TodoFilter.COMPLETED,
                                onClick = { onSelectFilter(TodoFilter.COMPLETED) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. 分区标题 + 分组极简胶囊筛选条
                item(key = "section_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = uiState.filter.sectionTitle,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (uiState.overdueCount > 0 && uiState.filter != TodoFilter.COMPLETED) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${uiState.overdueCount} 项逾期",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = redAccent
                                    )
                                }
                            }

                            when {
                                uiState.filter == TodoFilter.COMPLETED && uiState.completedCount > 0 -> {
                                    TextButton(
                                        onClick = onClearCompleted,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "清除全部", fontSize = 13.sp, color = redAccent)
                                    }
                                }

                                healthStatus.widgetPinnedCount == 0 -> {
                                    TextButton(
                                        onClick = { onLaunchSettingCheck(CheckableSetting.PIN_WIDGET) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "+ 桌面小组件",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = primaryAccent
                                        )
                                    }
                                }
                            }
                        }

                        // 极简分组胶囊（全部分组 / 工作 / 生活 / 购物）
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            CategoryPill(
                                label = "全部分组",
                                dotColor = null,
                                selected = uiState.selectedCategory == null,
                                onClick = { onSelectCategory(null) }
                            )
                            listOf(TodoCategory.WORK, TodoCategory.LIFE, TodoCategory.SHOPPING).forEach { cat ->
                                CategoryPill(
                                    label = cat.label,
                                    dotColor = cat.dotColor(),
                                    selected = uiState.selectedCategory == cat,
                                    onClick = { onSelectCategory(if (uiState.selectedCategory == cat) null else cat) }
                                )
                            }
                        }
                    }
                }

                // 4. 纯净分组列表（支持左滑删除 / 右滑顺延 1 天）
                item(key = "apple_grouped_list") {
                    if (uiState.visibleItems.isEmpty()) {
                        AppleEmptyCard(
                            filter = uiState.filter,
                            onCreateClick = {
                                editingItem = null
                                showEditor = true
                            }
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                uiState.visibleItems.forEachIndexed { index, item ->
                                    key(item.id) {
                                        SwipeableAppleTodoRow(
                                            item = item,
                                            redAccent = redAccent,
                                            orangeAccent = orangeAccent,
                                            onToggle = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onToggleComplete(item.id)
                                            },
                                            onClick = {
                                                editingItem = item
                                                showEditor = true
                                            },
                                            onSwipeDelete = { handleDeleteWithUndo(item) },
                                            onSwipePostpone = { handlePostpone(item) }
                                        )
                                        if (index < uiState.visibleItems.lastIndex) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(start = 52.dp),
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "提示：右滑顺延 1 天 · 左滑删除（支持撤销）",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }

        // 轻盈爱心 / 星光粒子庆祝层
        CelebrationParticlesOverlay(
            triggerKey = celebrationTrigger,
            onFinished = {}
        )

        // 全屏启动欢迎页（首次仪式感 / 日常轻开屏 / 特殊日期限定）
        if (splashMode != SplashLaunchMode.NONE) {
            LoveSplashOverlay(
                mode = splashMode,
                stats = loveStats,
                onFinish = onSplashFinished
            )
        }
    }

    if (showEditor) {
        TodoEditorSheet(
            editingItem = editingItem,
            onDismiss = { showEditor = false },
            onSave = { title, note, dueAt, reminder, repeat, category, subtasks ->
                val current = editingItem
                if (current == null) {
                    onAddTodo(title, note, dueAt, reminder, repeat, category, subtasks)
                } else {
                    onUpdateTodo(
                        current.copy(
                            title = title,
                            note = note,
                            dueAtMillis = dueAt,
                            reminderEnabled = reminder,
                            repeatRule = repeat.name,
                            category = category.name,
                            subtasksJson = SubTaskCodec.encode(subtasks)
                        )
                    )
                }
                showEditor = false
            },
            onDelete = if (editingItem != null) {
                { target ->
                    showEditor = false
                    handleDeleteWithUndo(target)
                }
            } else null
        )
    }

    if (showTimeCardSheet) {
        OurTimeCardSheet(
            stats = loveStats,
            onDismiss = { showTimeCardSheet = false },
            onTriggerSecretLetter = { showSecretLetterDialog = true }
        )
    }

    if (showSecretLetterDialog) {
        SecretLetterDialog(
            stats = loveStats,
            onDismiss = { showSecretLetterDialog = false }
        )
    }

    if (showSpecialDayDialog && splashMode == SplashLaunchMode.NONE) {
        SpecialDayBlessingDialog(
            stats = loveStats,
            onDismiss = onDismissSpecialDayDialog
        )
    }

    if (showOtaUpdateDialog && splashMode == SplashLaunchMode.NONE && !showStartupPermissionDialog && !showSpecialDayDialog) {
        LoveUpdateDialog(
            otaUiState = otaUiState,
            onUpdateNow = onDownloadAndInstallOta,
            onDismiss = onDismissOtaUpdateDialog
        )
    }

    if (showThemeSheet) {
        ThemeSkinSheet(
            currentSkin = currentSkin,
            splashEnabled = splashEnabled,
            widgetLoveBadgeEnabled = healthStatus.widgetLoveBadgeEnabled,
            onSelectSkin = onSelectSkin,
            onToggleSplashEnabled = onToggleSplashEnabled,
            onToggleWidgetLoveBadge = onToggleWidgetLoveBadge,
            onReplayFirstWelcome = onReplayFirstWelcome,
            onDismiss = { onSetShowThemeSheet(false) }
        )
    }

    if (showStartupPermissionDialog && splashMode == SplashLaunchMode.NONE) {
        StartupPermissionCheckDialog(
            status = healthStatus,
            lastFeedback = lastVerificationFeedback,
            onLaunchSetting = onLaunchSettingCheck,
            onDismiss = onDismissStartupDialog
        )
    }

    if (showSettingsSheet) {
        ColorOsGuideSheet(
            status = healthStatus,
            currentSkin = currentSkin,
            splashEnabled = splashEnabled,
            lastFeedback = lastVerificationFeedback,
            otaUiState = otaUiState,
            otaAutoPushEnabled = otaAutoPushEnabled,
            onDismiss = { onSetShowSettingsSheet(false) },
            onOpenSkinPicker = { onSetShowThemeSheet(true) },
            onToggleSplashEnabled = onToggleSplashEnabled,
            onReplayFirstWelcome = onReplayFirstWelcome,
            onToggleWidgetLoveBadge = onToggleWidgetLoveBadge,
            onLaunchSettingCheck = onLaunchSettingCheck,
            onToggleDynamicIsland = onToggleDynamicIsland,
            onToggleDynamicIslandPreAlert = onToggleDynamicIslandPreAlert,
            onAdjustIslandTopOffset = onAdjustIslandTopOffset,
            onPreviewDynamicIsland = onPreviewDynamicIsland,
            onToggleLockScreenTodo = onToggleLockScreenTodo,
            onToggleExcludeFromRecents = onToggleExcludeFromRecents,
            onTestLockScreenTodo = onTestLockScreenTodo,
            onOpenLockScreenChannelSettings = onOpenLockScreenChannelSettings,
            onChangeWidgetOpacity = onChangeWidgetOpacity,
            onExportBackup = onExportBackup,
            onImportBackup = onImportBackup,
            onToggleOtaAutoPush = onToggleOtaAutoPush,
            onCheckOtaNow = onCheckOtaNow,
            onDownloadAndInstallOta = onDownloadAndInstallOta
        )
    }

    if (showColorOsManualConfirmDialog) {
        ColorOsManualConfirmDialog(
            onConfirmed = { onConfirmColorOsBackground(true) },
            onRetry = {
                onDismissColorOsConfirmDialog()
                onLaunchSettingCheck(CheckableSetting.COLOROS_BACKGROUND)
            },
            onDismiss = onDismissColorOsConfirmDialog
        )
    }
}

@Composable
private fun CategoryPill(
    label: String,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else dotColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableAppleTodoRow(
    item: TodoItem,
    redAccent: Color,
    orangeAccent: Color,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onSwipeDelete: () -> Unit,
    onSwipePostpone: () -> Unit
) {
    val latestDelete by rememberUpdatedState(onSwipeDelete)
    val latestPostpone by rememberUpdatedState(onSwipePostpone)
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    latestDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    latestPostpone()
                    false
                }
                SwipeToDismissBoxValue.Settled -> true
            }
        }
    )

    LaunchedEffect(item.id) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val dir = dismissState.dismissDirection
            val bg = when (dir) {
                SwipeToDismissBoxValue.EndToStart -> redAccent
                SwipeToDismissBoxValue.StartToEnd -> orangeAccent
                else -> Color.Transparent
            }
            val align = if (dir == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bg)
                    .padding(horizontal = 20.dp),
                contentAlignment = align
            ) {
                if (dir == SwipeToDismissBoxValue.EndToStart) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("删除", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else if (dir == SwipeToDismissBoxValue.StartToEnd) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("顺延1天", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    ) {
        AppleTodoRowContent(item = item, onToggle = onToggle, onClick = onClick)
    }
}

@Composable
private fun AppleTodoRowContent(
    item: TodoItem,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val now = System.currentTimeMillis()
    val overdue = DateTimeUtil.isOverdue(item.dueAtMillis, item.isCompleted, now)
    val dueText = item.dueAtMillis?.let { DateTimeUtil.formatDueLabel(it, now) }
    val repeat = item.repeatEnum()
    val category = item.categoryEnum()
    val subtasks = remember(item.subtasksJson) { item.subtasks() }

    val ringColor by animateColorAsState(
        targetValue = when {
            item.isCompleted -> MaterialTheme.colorScheme.primary
            overdue -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        },
        label = "apple_radio_ring"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(1.8.dp, ringColor, CircleShape)
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                if (item.isCompleted) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "已完成", tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                    color = if (item.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (category != TodoCategory.GENERAL) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(category.dotColor())
                    )
                }
            }

            if (item.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.note,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (item.isCompleted) 0.55f else 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (dueText != null || subtasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(5.dp))
                val timeColor = when {
                    item.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    overdue -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (dueText != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (item.reminderEnabled) {
                                Icon(Icons.Rounded.Alarm, null, tint = timeColor, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = if (overdue) "已逾期 · $dueText" else dueText,
                                fontSize = 12.sp,
                                fontWeight = if (overdue) FontWeight.SemiBold else FontWeight.Normal,
                                color = timeColor
                            )
                        }
                    }

                    if (repeat != RepeatRule.NONE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Repeat, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = repeat.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (subtasks.isNotEmpty()) {
                        val doneCount = subtasks.count { it.isDone }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Checklist, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "$doneCount/${subtasks.size}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleSummaryTile(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) BorderStroke(1.5.dp, accentColor) else null,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = count.toString(),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AppleEmptyCard(
    filter: TodoFilter,
    onCreateClick: () -> Unit
) {
    val (title, subtitle) = when (filter) {
        TodoFilter.TODAY -> "今天没有到期提醒" to "享受轻松惬意的一天，或点击右下角新建"
        TodoFilter.SCHEDULED -> "暂无定时计划" to "输入“明天下午3点开会”可智能解析提醒时间"
        TodoFilter.ALL -> "暂无提醒事项" to "点击右下角「新提醒」或下拉控制中心「轻记快记」磁贴记录"
        TodoFilter.COMPLETED -> "暂无已完成事项" to "勾选完成后的待办将收纳在这里"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (filter != TodoFilter.COMPLETED) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onCreateClick) {
                    Text("+ 立即新建", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
