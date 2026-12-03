package com.qingji.todo.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.qingji.todo.BuildConfig
import com.qingji.todo.TodoApplication
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.data.TodoBackupManager
import com.qingji.todo.island.DynamicIslandOverlayService
import com.qingji.todo.island.IslandAccessibilityService
import com.qingji.todo.lockscreen.LockScreenTodoManager
import com.qingji.todo.lockscreen.LockScreenWakeService
import com.qingji.todo.lockscreen.LockScreenWidgetActivity
import com.qingji.todo.love.LoveStats
import com.qingji.todo.love.LoveStatsCalculator
import com.qingji.todo.love.SplashLaunchMode
import com.qingji.todo.oppo.CheckableSetting
import com.qingji.todo.oppo.ColorOsHealthStatus
import com.qingji.todo.oppo.ColorOsHelper
import com.qingji.todo.oppo.PermissionVerificationFeedback
import com.qingji.todo.ota.OtaCheckWorker
import com.qingji.todo.ota.OtaReleaseInfo
import com.qingji.todo.ota.OtaUiState
import com.qingji.todo.ota.OtaUpdateManager
import com.qingji.todo.ui.theme.LoveSkin
import com.qingji.todo.ui.theme.QingJiTheme
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val app = application as TodoApplication
        MainViewModel.Factory(app.repository)
    }

    private var healthStatus by mutableStateOf(
        ColorOsHealthStatus(
            isOppoDevice = true,
            notificationsGranted = true,
            exactAlarmsGranted = true,
            ignoringBatteryOptimizations = true
        )
    )
    private var selectedSkin by mutableStateOf(LoveSkin.SAKURA_CREAM)
    private var splashEnabled by mutableStateOf(true)
    private var splashMode by mutableStateOf(SplashLaunchMode.NONE)
    private var loveStats by mutableStateOf(LoveStatsCalculator.calculate())

    private var externalEditTodoId by mutableStateOf<Long?>(null)
    private var showStartupPermissionDialog by mutableStateOf(false)
    private var showSettingsSheet by mutableStateOf(false)
    private var showThemeSheet by mutableStateOf(false)
    private var showColorOsManualConfirmDialog by mutableStateOf(false)
    private var showSpecialDayDialog by mutableStateOf(false)
    private var showOtaUpdateDialog by mutableStateOf(false)
    private var lastVerificationFeedback by mutableStateOf<PermissionVerificationFeedback?>(null)

    private var pendingSettingCheck: CheckableSetting? = null
    private var widgetCountBeforePin: Int = 0
    private var pendingInstallApk: File? = null

    private var otaUiState by mutableStateOf<OtaUiState>(OtaUiState.Idle)
    private var otaAutoPushEnabled by mutableStateOf(true)
    private var lastAutoOtaCheckAtMs: Long = 0L

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            verifyPendingSettingIfAny()
            viewModel.refreshExternalSurfaces()
        }

    private val exportBackupLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) return@registerForActivityResult
            lifecycleScope.launch {
                val repo = (application as TodoApplication).repository
                val res = TodoBackupManager.exportToUri(this@MainActivity, uri, repo.getAllSync())
                res.fold(
                    onSuccess = { count ->
                        Toast.makeText(this@MainActivity, "✓ 已成功备份 $count 条提醒事项", Toast.LENGTH_LONG).show()
                    },
                    onFailure = { err ->
                        Toast.makeText(this@MainActivity, "备份失败：${err.message}", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }

    private val importBackupLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            lifecycleScope.launch {
                val repo = (application as TodoApplication).repository
                val res = TodoBackupManager.importFromUri(this@MainActivity, uri, repo)
                res.fold(
                    onSuccess = { count ->
                        Toast.makeText(this@MainActivity, "✓ 已成功恢复 $count 条新提醒事项", Toast.LENGTH_LONG).show()
                    },
                    onFailure = { err ->
                        Toast.makeText(this@MainActivity, "恢复失败：${err.message}", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        selectedSkin = LoveSkin.fromId(AppPreferences.getSelectedSkinId(this))
        splashEnabled = AppPreferences.isSplashEnabled(this)
        healthStatus = ColorOsHelper.inspectStatus(this)
        ColorOsHelper.applyExcludeFromRecents(this, AppPreferences.isExcludeFromRecents(this))
        loveStats = LoveStatsCalculator.calculate()
        otaAutoPushEnabled = AppPreferences.isOtaAutoPushEnabled(this)

        handleIncomingIntent(intent)

        // 从小组件点击编辑或通知直达时跳过开屏；否则根据首次标记与设置决定展示开屏
        val skipForDirectAction = externalEditTodoId != null ||
            intent?.getBooleanExtra(OtaUpdateManager.EXTRA_OPEN_OTA_UPDATE, false) == true

        splashMode = LoveStatsCalculator.decideSplashMode(
            hasSeenFirstWelcome = AppPreferences.hasSeenFirstWelcome(this),
            splashEnabled = splashEnabled,
            skipForDirectAction = skipForDirectAction
        )

        // 若无需开屏，直接按需弹出权限体检或特殊日期卡片；若正在开屏则等待开屏结束后再弹，绝不打断仪式感
        if (splashMode == SplashLaunchMode.NONE) {
            triggerPostSplashPrompts()
        }

        setContent {
            QingJiTheme(skin = selectedSkin) {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    // 每次打开软件自动检测专属固定高速源，发现新版本直接弹出升级提示
                    if (otaAutoPushEnabled) {
                        lastAutoOtaCheckAtMs = System.currentTimeMillis()
                        checkForOtaUpdate(silent = true)
                    }
                }

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            ColorOsHelper.applyExcludeFromRecents(
                                this@MainActivity,
                                AppPreferences.isExcludeFromRecents(this@MainActivity)
                            )
                            loveStats = LoveStatsCalculator.calculate()
                            verifyPendingSettingIfAny()
                            LockScreenWakeService.syncState(this@MainActivity)
                            lifecycleScope.launch {
                                (application as TodoApplication).repository.syncExternalSurfaces()
                            }
                            // 每次切回 App（间隔 >= 2 分钟）自动静默复检新版本
                            val now = System.currentTimeMillis()
                            if (otaAutoPushEnabled && now - lastAutoOtaCheckAtMs >= 120_000L) {
                                lastAutoOtaCheckAtMs = now
                                checkForOtaUpdate(silent = true)
                            }
                        } else if (event == Lifecycle.Event.ON_STOP) {
                            ColorOsHelper.applyExcludeFromRecents(
                                this@MainActivity,
                                AppPreferences.isExcludeFromRecents(this@MainActivity)
                            )
                            // 退后台或即将锁屏时静默刷新一次锁屏待办清单，确保 ColorOS 锁屏立即可见
                            lifecycleScope.launch {
                                val repo = (application as TodoApplication).repository
                                LockScreenTodoManager.refresh(this@MainActivity, repo.getAllSync(), forceRepush = false)
                            }
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                MainScreen(
                    uiState = uiState,
                    healthStatus = healthStatus,
                    loveStats = loveStats,
                    splashMode = splashMode,
                    splashEnabled = splashEnabled,
                    externalEditTodoId = externalEditTodoId,
                    onConsumedExternalEdit = { externalEditTodoId = null },
                    showStartupPermissionDialog = showStartupPermissionDialog,
                    showSettingsSheet = showSettingsSheet,
                    showThemeSheet = showThemeSheet,
                    showColorOsManualConfirmDialog = showColorOsManualConfirmDialog,
                    showSpecialDayDialog = showSpecialDayDialog,
                    showOtaUpdateDialog = showOtaUpdateDialog,
                    lastVerificationFeedback = lastVerificationFeedback,
                    otaUiState = otaUiState,
                    otaAutoPushEnabled = otaAutoPushEnabled,
                    onSplashFinished = {
                        if (splashMode == SplashLaunchMode.FIRST_TIME) {
                            AppPreferences.setHasSeenFirstWelcome(this, true)
                        }
                        splashMode = SplashLaunchMode.NONE
                        triggerPostSplashPrompts()
                    },
                    onSelectSkin = { skin ->
                        selectedSkin = skin
                        AppPreferences.setSelectedSkinId(this, skin.id)
                        viewModel.refreshExternalSurfaces()
                    },
                    onToggleSplashEnabled = { enabled ->
                        splashEnabled = enabled
                        AppPreferences.setSplashEnabled(this, enabled)
                    },
                    onReplayFirstWelcome = {
                        loveStats = LoveStatsCalculator.calculate()
                        splashMode = SplashLaunchMode.FIRST_TIME
                    },
                    onToggleWidgetLoveBadge = { enabled ->
                        AppPreferences.setWidgetLoveBadgeEnabled(this, enabled)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        viewModel.refreshExternalSurfaces()
                    },
                    onDismissStartupDialog = {
                        showStartupPermissionDialog = false
                        maybeShowSpecialDayPopup()
                    },
                    onDismissSpecialDayDialog = {
                        showSpecialDayDialog = false
                    },
                    onDismissOtaUpdateDialog = {
                        showOtaUpdateDialog = false
                    },
                    onSetShowSettingsSheet = { showSettingsSheet = it },
                    onSetShowThemeSheet = { showThemeSheet = it },
                    onConfirmColorOsBackground = { confirmed ->
                        AppPreferences.setColorOsBackgroundConfirmed(this, confirmed)
                        showColorOsManualConfirmDialog = false
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        lastVerificationFeedback = PermissionVerificationFeedback(
                            setting = CheckableSetting.COLOROS_BACKGROUND,
                            succeeded = confirmed,
                            message = "「ColorOS 后台保活与自启动」已确认完成"
                        )
                    },
                    onDismissColorOsConfirmDialog = { showColorOsManualConfirmDialog = false },
                    onLaunchSettingCheck = ::launchSettingWithVerification,
                    onSelectFilter = viewModel::selectFilter,
                    onSelectCategory = viewModel::selectCategory,
                    onAddTodo = viewModel::addTodo,
                    onUpdateTodo = viewModel::updateTodo,
                    onToggleComplete = viewModel::toggleComplete,
                    onPostponeOneDay = viewModel::postponeOneDay,
                    onDeleteTodo = viewModel::deleteTodo,
                    onRestoreTodo = viewModel::restoreTodo,
                    onClearCompleted = viewModel::clearCompleted,
                    onToggleDynamicIsland = { enabled ->
                        AppPreferences.setDynamicIslandEnabled(this, enabled)
                        if (!enabled) {
                            DynamicIslandOverlayService.dismiss(this)
                        }
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        lifecycleScope.launch {
                            (application as TodoApplication).repository.rescheduleAllPendingReminders()
                        }
                        if (enabled && !healthStatus.overlayPermissionGranted && !healthStatus.accessibilityIslandGranted) {
                            launchSettingWithVerification(CheckableSetting.OVERLAY)
                        }
                    },
                    onToggleDynamicIslandPreAlert = { enabled ->
                        AppPreferences.setDynamicIslandPreAlertEnabled(this, enabled)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        lifecycleScope.launch {
                            (application as TodoApplication).repository.rescheduleAllPendingReminders()
                        }
                    },
                    onAdjustIslandTopOffset = { offsetDp ->
                        AppPreferences.setIslandTopOffsetDp(this, offsetDp)
                        IslandAccessibilityService.dispatchSyncConfig(this, topOffsetDp = offsetDp)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        DynamicIslandOverlayService.showReminder(
                            context = this,
                            todoId = -1L,
                            title = "灵动岛位置微调",
                            note = "支持左右滑切待办、上滑关闭",
                            dueMillis = System.currentTimeMillis() + 9 * 60_000L,
                            isDemo = true,
                            isPreAlert = true
                        )
                    },
                    onPreviewDynamicIsland = { isPreAlertDemo ->
                        val dueTime = if (isPreAlertDemo) {
                            System.currentTimeMillis() + 9 * 60_000L + 45_000L
                        } else {
                            System.currentTimeMillis()
                        }
                        val shown = DynamicIslandOverlayService.showReminder(
                            context = this,
                            todoId = -1L,
                            title = if (isPreAlertDemo) "10分钟后记得喝水休息" else "灵动岛到时提醒演示",
                            note = "支持上滑收起/关闭，点击胶囊可展开操作",
                            dueMillis = dueTime,
                            isDemo = true,
                            isPreAlert = isPreAlertDemo
                        )
                        if (!shown) {
                            Toast.makeText(this, "请先开启「悬浮窗权限」后再体验桌面灵动岛", Toast.LENGTH_SHORT).show()
                            launchSettingWithVerification(CheckableSetting.OVERLAY)
                        }
                    },
                    onToggleLockScreenTodo = { enabled ->
                        AppPreferences.setLockScreenTodoEnabled(this, enabled)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        LockScreenWakeService.syncState(this)
                        lifecycleScope.launch {
                            val repo = (application as TodoApplication).repository
                            if (enabled) {
                                LockScreenTodoManager.refresh(this@MainActivity, repo.getAllSync(), forceRepush = true)
                            } else {
                                LockScreenTodoManager.cancel(this@MainActivity)
                            }
                        }
                    },
                    onToggleExcludeFromRecents = { enabled ->
                        AppPreferences.setExcludeFromRecents(this, enabled)
                        ColorOsHelper.applyExcludeFromRecents(this, enabled)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                    },
                    onTestLockScreenTodo = {
                        lifecycleScope.launch {
                            val repo = (application as TodoApplication).repository
                            LockScreenTodoManager.refresh(this@MainActivity, repo.getAllSync(), forceRepush = true)
                            startActivity(LockScreenWidgetActivity.createIntent(this@MainActivity, previewMode = true))
                            Toast.makeText(
                                this@MainActivity,
                                "✓ 已推送锁屏待办卡片；在 ColorOS「通知与状态栏」允许锁屏显示后即可亮屏直看",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    onOpenLockScreenChannelSettings = {
                        ColorOsHelper.openLockScreenChannelSettings(this)
                    },
                    onChangeWidgetOpacity = { percent ->
                        AppPreferences.setWidgetOpacityPercent(this, percent)
                        healthStatus = ColorOsHelper.inspectStatus(this)
                        viewModel.refreshExternalSurfaces()
                        Toast.makeText(this, "桌面小组件透明度已切换为 $percent%", Toast.LENGTH_SHORT).show()
                    },
                    onExportBackup = {
                        val stamp = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                        exportBackupLauncher.launch("森语轻记备份-$stamp.json")
                    },
                    onImportBackup = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onToggleOtaAutoPush = { enabled ->
                        AppPreferences.setOtaAutoPushEnabled(this, enabled)
                        otaAutoPushEnabled = enabled
                        if (enabled) {
                            OtaCheckWorker.schedulePeriodicCheck(this)
                        } else {
                            OtaCheckWorker.cancelPeriodicCheck(this)
                        }
                    },
                    onCheckOtaNow = { checkForOtaUpdate(silent = false) },
                    onDownloadAndInstallOta = ::handleDownloadAndInstallOta
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun triggerPostSplashPrompts() {
        if (!healthStatus.coreReady) {
            showStartupPermissionDialog = true
        } else {
            maybeShowSpecialDayPopup()
        }
    }

    private fun maybeShowSpecialDayPopup() {
        val lastShown = AppPreferences.getLastSpecialDayShownDate(this)
        if (LoveStatsCalculator.shouldShowSpecialDayPopup(loveStats.specialOccasion, loveStats.today, lastShown)) {
            AppPreferences.setLastSpecialDayShownDate(this, loveStats.today.toString())
            showSpecialDayDialog = true
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(OtaUpdateManager.EXTRA_OPEN_OTA_UPDATE, false)) {
            showSettingsSheet = true
        }
        val editId = intent.getLongExtra(EXTRA_EDIT_TODO_ID, -1L)
        if (editId > 0L) {
            externalEditTodoId = editId
        }
    }

    private fun launchSettingWithVerification(setting: CheckableSetting) {
        pendingSettingCheck = setting
        widgetCountBeforePin = healthStatus.widgetPinnedCount

        if (setting == CheckableSetting.NOTIFICATIONS && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        if (setting == CheckableSetting.PIN_WIDGET) {
            val requested = ColorOsHelper.requestPinTodoWidget(this)
            if (!requested) {
                pendingSettingCheck = null
                lastVerificationFeedback = PermissionVerificationFeedback(
                    setting = setting,
                    succeeded = false,
                    message = setting.retryHint
                )
            } else {
                Toast.makeText(this, "请在系统弹窗点击确认添加，返回后自动校验", Toast.LENGTH_SHORT).show()
            }
            return
        }

        ColorOsHelper.openSetting(this, setting)
    }

    private fun verifyPendingSettingIfAny() {
        val updated = ColorOsHelper.inspectStatus(this)
        healthStatus = updated

        val pending = pendingSettingCheck ?: return
        pendingSettingCheck = null

        val feedback = ColorOsHelper.verifySettingReturn(
            setting = pending,
            newStatus = updated,
            previousWidgetCount = widgetCountBeforePin
        )

        if (feedback.requiresManualConfirm) {
            showColorOsManualConfirmDialog = true
            return
        }

        lastVerificationFeedback = feedback

        if (feedback.succeeded) {
            Toast.makeText(this, "✓ ${feedback.message}", Toast.LENGTH_SHORT).show()
            if (pending == CheckableSetting.EXACT_ALARM) {
                lifecycleScope.launch {
                    (application as TodoApplication).repository.rescheduleAllPendingReminders()
                }
            }
            if (pending == CheckableSetting.NOTIFICATIONS) {
                viewModel.refreshExternalSurfaces()
            }
            if (pending == CheckableSetting.INSTALL_PACKAGES) {
                pendingInstallApk?.let { apkFile ->
                    pendingInstallApk = null
                    OtaUpdateManager.launchApkInstaller(this, apkFile)
                }
            }
            if (updated.coreReady && showStartupPermissionDialog) {
                showStartupPermissionDialog = false
                maybeShowSpecialDayPopup()
            }
        }
    }

    private fun checkForOtaUpdate(silent: Boolean) {
        val url = AppPreferences.DEFAULT_OTA_FEED_URL
        lifecycleScope.launch {
            if (!silent) otaUiState = OtaUiState.Checking
            val result = OtaUpdateManager.checkForUpdate(url)
            result.fold(
                onSuccess = { release ->
                    if (release != null) {
                        otaUiState = OtaUiState.Available(release)
                        showOtaUpdateDialog = true
                        if (otaAutoPushEnabled) {
                            OtaUpdateManager.pushUpdateNotification(this@MainActivity, release)
                        }
                    } else if (!silent) {
                        otaUiState = OtaUiState.UpToDate(BuildConfig.VERSION_NAME)
                    }
                },
                onFailure = { err ->
                    if (!silent) {
                        otaUiState = OtaUiState.Error(err.message ?: "检查更新失败，请确认网络连接")
                    }
                }
            )
        }
    }

    private fun handleDownloadAndInstallOta(info: OtaReleaseInfo) {
        val currentState = otaUiState
        if (currentState is OtaUiState.ReadyToInstall && currentState.apkFile.exists()) {
            triggerInstallOrRequestPermission(currentState.apkFile)
            return
        }

        lifecycleScope.launch {
            otaUiState = OtaUiState.Downloading(info, 0f, 0L, -1L)
            val result = OtaUpdateManager.downloadApk(this@MainActivity, info) { progress, downloaded, total ->
                otaUiState = OtaUiState.Downloading(info, progress, downloaded, total)
            }
            result.fold(
                onSuccess = { apkFile ->
                    otaUiState = OtaUiState.ReadyToInstall(info, apkFile)
                    triggerInstallOrRequestPermission(apkFile)
                },
                onFailure = { err ->
                    otaUiState = OtaUiState.Error(err.message ?: "下载安装包失败")
                }
            )
        }
    }

    private fun triggerInstallOrRequestPermission(apkFile: File) {
        if (!packageManager.canRequestPackageInstalls()) {
            pendingInstallApk = apkFile
            Toast.makeText(this, "请先授予「应用内安装权限」，授权返回后自动安装", Toast.LENGTH_LONG).show()
            launchSettingWithVerification(CheckableSetting.INSTALL_PACKAGES)
            return
        }
        val launched = OtaUpdateManager.launchApkInstaller(this, apkFile)
        if (!launched) {
            otaUiState = OtaUiState.Error("无法拉起系统安装器，请检查安装未知应用权限")
        }
    }

    companion object {
        const val EXTRA_EDIT_TODO_ID = "extra_edit_todo_id"
    }
}
