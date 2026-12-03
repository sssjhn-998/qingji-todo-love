package com.qingji.todo.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider as GlanceColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.qingji.todo.R
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.data.TodoCategory
import com.qingji.todo.data.TodoDatabase
import com.qingji.todo.data.TodoItem
import com.qingji.todo.love.LoveStatsCalculator
import com.qingji.todo.ui.MainActivity
import com.qingji.todo.ui.QuickAddActivity
import com.qingji.todo.ui.theme.LoveSkin
import com.qingji.todo.util.DateTimeUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TodoWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = TodoDatabase.getInstance(context).todoDao()
        val initialItems = withContext(Dispatchers.IO) { dao.getAllSync() }
        val opacityPercent = AppPreferences.getWidgetOpacityPercent(context)
        val categoryFilter = AppPreferences.getWidgetCategoryFilter(context)
        val skin = LoveSkin.fromId(AppPreferences.getSelectedSkinId(context))
        val showLoveBadge = AppPreferences.isWidgetLoveBadgeEnabled(context)
        val daysTogether = LoveStatsCalculator.calculate().daysTogether

        provideContent {
            val allItems by dao.observeAll().collectAsState(initial = initialItems)
            TodoWidgetContent(
                context = context,
                items = allItems,
                opacityPercent = opacityPercent,
                categoryFilter = categoryFilter,
                skin = skin,
                showLoveBadge = showLoveBadge,
                daysTogether = daysTogether
            )
        }
    }
}

private val WidgetRed = ColorProvider(day = Color(0xFFFF3B30), night = Color(0xFFFF453A))

@Composable
private fun TodoWidgetContent(
    context: Context,
    items: List<TodoItem>,
    opacityPercent: Int,
    categoryFilter: String,
    skin: LoveSkin,
    showLoveBadge: Boolean,
    daysTogether: Long
) {
    val size = LocalSize.current
    val isExpanded = size.height >= 210.dp
    val isCompactWidth = size.width < 220.dp

    val alpha = (opacityPercent / 100f).coerceIn(0.65f, 1.0f)
    val dynamicBg = ColorProvider(
        day = skin.lightSurface.copy(alpha = alpha),
        night = skin.darkSurface.copy(alpha = alpha)
    )
    val primaryColor = ColorProvider(day = skin.lightPrimary, night = skin.darkPrimary)
    val primarySoft = ColorProvider(day = skin.lightPrimaryContainer, night = skin.darkPrimaryContainer)
    val titleColor = ColorProvider(day = skin.lightOnBackground, night = skin.darkOnBackground)
    val subtleColor = ColorProvider(day = skin.lightOnSurfaceVariant, night = skin.darkOnSurfaceVariant)
    val doneColor = ColorProvider(
        day = skin.lightOnSurfaceVariant.copy(alpha = 0.6f),
        night = skin.darkOnSurfaceVariant.copy(alpha = 0.6f)
    )
    val pillInactive = ColorProvider(day = skin.lightSurfaceVariant, night = skin.darkSurfaceVariant)
    val hairlineColor = ColorProvider(day = skin.lightOutlineVariant, night = skin.darkOutlineVariant)

    val filteredItems = if (isExpanded && categoryFilter != "ALL") {
        items.filter { it.category == categoryFilter }
    } else {
        items
    }

    val pendingItems = filteredItems.filter { !it.isCompleted }
    val completedItems = filteredItems.filter { it.isCompleted }
    val recentCompleted = if (isExpanded) completedItems.take(2) else emptyList()

    val openAppIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val quickAddIntent = Intent(context, QuickAddActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(dynamicBg)
            .cornerRadius(24.dp)
            .padding(horizontal = 16.dp, vertical = if (isExpanded) 13.dp else 11.dp)
    ) {
        // 顶部栏（跟随当前皮肤主色，并在一角低调展示恋爱天数）
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(openAppIntent))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpanded) "提醒事项" else "今天",
                        style = TextStyle(
                            color = primaryColor,
                            fontSize = if (isExpanded) 17.sp else 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.width(7.dp))
                    Text(
                        text = "${pendingItems.size}",
                        style = TextStyle(
                            color = titleColor,
                            fontSize = if (isExpanded) 17.sp else 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    if (showLoveBadge && !isCompactWidth) {
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Box(
                            modifier = GlanceModifier
                                .background(primarySoft)
                                .cornerRadius(8.dp)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "在一起第 ${daysTogether} 天 ♥",
                                style = TextStyle(
                                    color = primaryColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
                if (isExpanded) {
                    val subtitle = if (showLoveBadge && isCompactWidth) {
                        "在一起第 ${daysTogether} 天 ♥"
                    } else {
                        DateTimeUtil.formatCompactHeaderDate()
                    }
                    Text(
                        text = subtitle,
                        style = TextStyle(color = subtleColor, fontSize = 11.sp),
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = GlanceModifier
                    .size(28.dp)
                    .background(primaryColor)
                    .cornerRadius(14.dp)
                    .clickable(actionStartActivity(quickAddIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_add),
                    contentDescription = "快速新建",
                    contentScale = ContentScale.Fit,
                    modifier = GlanceModifier.size(16.dp)
                )
            }
        }

        // 4×4 专属极简分组切换条（全部 / 工作 / 生活 / 购物）
        if (isExpanded && !isCompactWidth) {
            Spacer(modifier = GlanceModifier.height(8.dp))
            val tabs = listOf(
                "ALL" to "全部",
                TodoCategory.WORK.name to "工作",
                TodoCategory.LIFE.name to "生活",
                TodoCategory.SHOPPING.name to "购物"
            )
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { idx, (key, label) ->
                    val active = categoryFilter == key
                    Box(
                        modifier = GlanceModifier
                            .background(if (active) primarySoft else pillInactive)
                            .cornerRadius(10.dp)
                            .clickable(
                                actionRunCallback<SwitchWidgetCategoryAction>(
                                    actionParametersOf(TodoWidgetActionKeys.CategoryFilter to key)
                                )
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                color = if (active) primaryColor else subtleColor,
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                    if (idx < tabs.lastIndex) {
                        Spacer(modifier = GlanceModifier.width(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(1.dp)
                .background(hairlineColor)
        ) {}

        if (pendingItems.isEmpty() && recentCompleted.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity(quickAddIntent)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "今天已清零啦 ♥",
                        style = TextStyle(
                            color = subtleColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "点击右上角 + 随时记录",
                        style = TextStyle(color = subtleColor, fontSize = 11.sp)
                    )
                }
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                itemsIndexed(
                    items = pendingItems,
                    itemId = { _, item -> item.id }
                ) { index, item ->
                    AppleWidgetTodoRow(
                        context = context,
                        item = item,
                        isExpanded = isExpanded,
                        isCompactWidth = isCompactWidth,
                        showDivider = index < pendingItems.lastIndex || recentCompleted.isNotEmpty(),
                        titleColor = titleColor,
                        subtleColor = subtleColor,
                        doneColor = doneColor,
                        hairlineColor = hairlineColor
                    )
                }

                if (recentCompleted.isNotEmpty()) {
                    item(itemId = -1001L) {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp)
                        ) {
                            Text(
                                text = "已完成 · ${completedItems.size}",
                                style = TextStyle(
                                    color = subtleColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }

                    itemsIndexed(
                        items = recentCompleted,
                        itemId = { _, item -> item.id + 1_000_000L }
                    ) { index, item ->
                        AppleWidgetTodoRow(
                            context = context,
                            item = item,
                            isExpanded = isExpanded,
                            isCompactWidth = isCompactWidth,
                            showDivider = index < recentCompleted.lastIndex,
                            titleColor = titleColor,
                            subtleColor = subtleColor,
                            doneColor = doneColor,
                            hairlineColor = hairlineColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleWidgetTodoRow(
    context: Context,
    item: TodoItem,
    isExpanded: Boolean,
    isCompactWidth: Boolean,
    showDivider: Boolean,
    titleColor: GlanceColorProvider,
    subtleColor: GlanceColorProvider,
    doneColor: GlanceColorProvider,
    hairlineColor: GlanceColorProvider
) {
    val now = System.currentTimeMillis()
    val overdue = DateTimeUtil.isOverdue(item.dueAtMillis, item.isCompleted, now)
    val dueLabel = item.dueAtMillis?.let { DateTimeUtil.formatDueLabel(it, now) }
    val subs = item.subtasks()
    val subSummary = if (subs.isNotEmpty()) {
        val doneCount = subs.count { it.isDone }
        "子步骤 $doneCount/${subs.size}"
    } else null

    // 点击右侧标题直达编辑页，点击左侧圆圈热区原地勾选
    val editIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_EDIT_TODO_ID, item.id)
    }

    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = if (isExpanded) 5.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier
                    .size(32.dp)
                    .clickable(
                        actionRunCallback<ToggleTodoAction>(
                            actionParametersOf(TodoWidgetActionKeys.TodoId to item.id)
                        )
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Image(
                    provider = ImageProvider(
                        if (item.isCompleted) R.drawable.ic_widget_check_on
                        else R.drawable.ic_widget_check_off
                    ),
                    contentDescription = if (item.isCompleted) "已完成" else "标记完成",
                    modifier = GlanceModifier.size(19.dp)
                )
            }

            Row(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionStartActivity(editIntent)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = item.title,
                        style = TextStyle(
                            color = if (item.isCompleted) doneColor else titleColor,
                            fontSize = if (isExpanded) 14.sp else 13.sp,
                            fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        maxLines = 1
                    )

                    if (isExpanded && !item.isCompleted) {
                        val subLine = subSummary ?: item.note.takeIf { it.isNotBlank() }
                        if (subLine != null) {
                            Text(
                                text = subLine,
                                style = TextStyle(color = subtleColor, fontSize = 11.sp),
                                maxLines = 1
                            )
                        }
                    }
                }

                if (dueLabel != null && !item.isCompleted && !isCompactWidth) {
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = if (overdue) "逾期 $dueLabel" else dueLabel,
                        style = TextStyle(
                            color = if (overdue) WidgetRed else subtleColor,
                            fontSize = 11.sp,
                            fontWeight = if (overdue) FontWeight.Medium else FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        if (showDivider) {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(start = 32.dp)
                    .height(1.dp)
                    .background(hairlineColor)
            ) {}
        }
    }
}
