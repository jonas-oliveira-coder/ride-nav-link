package com.custom.ridenavlink

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.app.DatePickerDialog
import android.app.Dialog
import android.bluetooth.BluetoothDevice
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MainActivity : Activity() {

    companion object {
        private const val KEY_ACTIVE_TAB = "active_tab"
        private const val KEY_SCROLL_Y = "scroll_y"
        private const val REQ_EXPORT_DEBUG_LOGS = 4091
    }

    private lateinit var app: BajajBridgeApp
    private lateinit var bleManager: BajajBleManager
    private lateinit var maintenanceManager: MaintenanceManager
    private lateinit var preferences: AppPreferences
    private lateinit var scheme: M3ColorScheme

    private val discoveredDevices = LinkedHashMap<String, BluetoothDevice>()

    private var isWideLayout = false
    private var animationsEnabled = true

    // Estado persistente de UI
    private var activeTabIndex = 0
    private var savedScrollY = 0
    private var welcomeDialogShownThisSession = false
    private var alwaysLocationPromptShownThisSession = false
    private var notificationListenerPromptShownThisSession = false
    private var pendingReturnFromNotificationSettings = false
    private var pendingGuidedOnboardingFlow = false

    // Top App Bar & Status
    private lateinit var statusChipContainer: LinearLayout
    private lateinit var statusChipIcon: ImageView
    private lateinit var statusBadge: TextView
    private var lastStatusVisualKey: String? = null
    private var lastTelemetryUiKey: String? = null
    private var lastPinnedBikeSignature: String? = null
    private var lastDeviceListSignature: String? = null
    private var lastScheduleSignature: String? = null
    private var lastProgressPct: Int = -1

    // Expressive Virtual Cluster HUD
    private lateinit var hudClusterCard: LinearLayout
    private lateinit var hudClusterTag: TextView
    private lateinit var hudArrowIcon: ImageView
    private lateinit var hudDistanceValue: TextView
    private lateinit var hudDistanceUnit: TextView
    private lateinit var hudStreetIcon: ImageView
    private lateinit var hudStreetText: TextView
    private lateinit var hudManeuverSubtext: TextView
    private lateinit var hudSourceBadge: LinearLayout
    private lateinit var hudSourceBadgeIcon: ImageView
    private lateinit var hudSourceBadgeText: TextView
    private lateinit var hudCallBanner: LinearLayout
    private lateinit var hudCallerNameText: TextView
    private var arrowBlinkAnimator: ObjectAnimator? = null

    // Telemetria Dinâmica
    private lateinit var battIcon: ImageView
    private lateinit var battValueText: TextView
    private lateinit var battFillView: View
    private lateinit var battEmptyView: View
    private lateinit var signalIcon: ImageView
    private lateinit var signalValueText: TextView
    private val signalBars = mutableListOf<View>()
    private lateinit var callIcon: ImageView
    private lateinit var callValueText: TextView
    private lateinit var callStatusDot: View

    // Navegação & Conteúdo Adaptativo (2 abas: Cockpit e Perfil)
    private lateinit var rootLayout: FrameLayout
    private lateinit var compactScrollView: ScrollView
    private lateinit var compactContentColumn: LinearLayout
    private var wideLeftScrollView: ScrollView? = null
    private var wideRightScrollView: ScrollView? = null
    private var wideNavRail: LinearLayout? = null
    private var bottomNavWrapper: LinearLayout? = null

    private lateinit var tabCockpitContent: LinearLayout
    private lateinit var tabProfileContent: LinearLayout

    // Cockpit Views
    private lateinit var cockpitMaintenanceNoticeCard: LinearLayout
    private lateinit var cockpitMaintenanceNoticeIcon: ImageView
    private lateinit var cockpitMaintenanceNoticeTitle: TextView
    private lateinit var cockpitMaintenanceNoticeDetail: TextView
    private lateinit var cockpitMaintenanceNoticeChevron: ImageView
    private lateinit var cockpitLocationWarningCard: LinearLayout
    private lateinit var cockpitLocationWarningTitle: TextView
    private lateinit var cockpitLocationWarningDetail: TextView
    private lateinit var pinnedBikeContainer: LinearLayout
    private lateinit var deviceContainer: LinearLayout
    private lateinit var scanDevicesButton: LinearLayout
    private lateinit var scanDevicesButtonLabel: TextView
    private lateinit var mapsListenerStatusText: TextView
    private lateinit var mapsLastCaptureText: TextView
    private lateinit var btnEnableListenerInCockpit: LinearLayout

    // Perfil & Manutenção Views
    private lateinit var profileAlertBanner: LinearLayout
    private lateinit var profileAlertIcon: ImageView
    private lateinit var profileAlertTitle: TextView
    private lateinit var profileAlertDetail: TextView
    private lateinit var profileAlertActionBtn: LinearLayout
    private lateinit var profileAlertActionLabel: TextView
    private lateinit var profileAvatarCircle: FrameLayout
    private lateinit var profileAvatarText: TextView
    private lateinit var profileAvatarIcon: ImageView
    private lateinit var profileRiderNameText: TextView
    private lateinit var profileBikeNameText: TextView
    private lateinit var profileBikeSubText: TextView
    private lateinit var profileOdometerValueText: TextView
    private lateinit var profileGpsStatusPill: LinearLayout
    private lateinit var profileGpsStatusIcon: ImageView
    private lateinit var profileGpsStatusText: TextView
    private lateinit var profileGpsNoticeText: TextView
    private lateinit var profileProgressFill: View
    private lateinit var profileProgressEmpty: View
    private lateinit var profileNextServiceKmText: TextView
    private lateinit var profileNextServiceRemText: TextView
    private lateinit var profileNextServiceDateText: TextView
    private lateinit var profileNextServiceDaysText: TextView
    private lateinit var profileDateOnlyModeChip: LinearLayout
    private lateinit var profileDateOnlyModeLabel: TextView
    private lateinit var profileGpsAndDateModeChip: LinearLayout
    private lateinit var profileGpsAndDateModeLabel: TextView
    private lateinit var profileGpsOnlyConnectedDivider: View
    private lateinit var profileGpsOnlyConnectedRow: LinearLayout
    private lateinit var profileGpsOnlyConnectedSwitch: M3SwitchView
    private lateinit var profileScheduleListContainer: LinearLayout
    private lateinit var profileMaintenanceContainer: LinearLayout
    private lateinit var maintenanceFeaturesSwitch: M3SwitchView
    private var lastMaintenanceSnapshot: MaintenanceSnapshot? = null

    private data class AlertModeRowViews(
        val row: LinearLayout,
        val leadIcon: ImageView,
        val label: TextView,
        val desc: TextView,
        val checkBadge: ImageView
    )

    // Notificações & Alertas
    private lateinit var selectedAppsSummaryText: TextView
    private lateinit var bikeModelSummaryText: TextView
    private lateinit var integrationsSectionHeader: TextView
    private lateinit var integrationsCardContainer: LinearLayout
    private lateinit var mapsRoadAlertsSwitch: M3SwitchView

    // Configurações recomendadas & Diagnóstico
    private lateinit var autoStartSwitch: M3SwitchView
    private lateinit var autoStartSubtitleText: TextView
    private lateinit var clusterControlsSwitch: M3SwitchView
    private lateinit var nativeSmsSwitch: M3SwitchView
    private lateinit var autoSmsRejectSwitch: M3SwitchView
    private lateinit var quickReplySmsSummaryText: TextView
    private lateinit var homeNavSummaryText: TextView
    private lateinit var preferredMediaSummaryText: TextView
    private lateinit var recBatteryStatusText: TextView
    private lateinit var recBatteryIcon: ImageView
    private lateinit var recListenerStatusText: TextView
    private lateinit var recListenerIcon: ImageView
    private lateinit var recContactsStatusText: TextView
    private lateinit var recContactsIcon: ImageView
    private lateinit var recSmsAndControlsStatusText: TextView
    private lateinit var recSmsAndControlsIcon: ImageView
    private lateinit var recLocationStatusText: TextView
    private lateinit var recLocationIcon: ImageView

    private val navTabLabels = mutableListOf<TextView>()
    private val navTabPills = mutableListOf<LinearLayout>()
    private val navTabIcons = mutableListOf<ImageView>()
    private val navTabContainers = mutableListOf<LinearLayout>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }

        app = BajajBridgeApp.get(this)
        bleManager = app.bleManager
        maintenanceManager = app.maintenanceManager
        preferences = app.preferences

        if (savedInstanceState != null) {
            activeTabIndex = savedInstanceState.getInt(KEY_ACTIVE_TAB, 0).coerceIn(0, 1)
            savedScrollY = savedInstanceState.getInt(KEY_SCROLL_Y, 0)
        }

        val requestedTab = intent?.getIntExtra(MaintenanceManager.EXTRA_OPEN_TAB, -1) ?: -1
        if (requestedTab in 0..1) {
            activeTabIndex = requestedTab
        }

        scheme = M3Theme.resolveColorScheme(this)
        animationsEnabled = M3Theme.areAnimationsEnabled(this)
        isWideLayout = resources.configuration.screenWidthDp >= 600

        if (preferences.isAutoStartEnabled()) {
            BajajForegroundService.startService(this)
        }
        val showWelcomeFirst = preferences.shouldShowWelcomeDialog()

        buildUserInterface()
        setupEdgeToEdgeWindow()
        rootLayout.requestApplyInsets()

        applyTabSelectionUi(activeTabIndex, animate = false)
        setupBleCallbacks()
        bleManager.pushCurrentStateToUi()
        maintenanceManager.refreshTrackingAndNotify()
        refreshMaintenanceUi(maintenanceManager.getSnapshot())
        refreshPinnedBikeUi()
        refreshSelectedAppsSummary()
        refreshBikeModelUi()
        refreshDiagnosticsUi()

        if (savedScrollY > 0) {
            val targetScroll = if (isWideLayout) wideRightScrollView else compactScrollView
            targetScroll?.post { targetScroll.scrollTo(0, savedScrollY) }
        }

        if (checkBlePermissions()) {
            val autoConnectingPinned = bleManager.tryAutoConnectPinned(preferPassiveAutoConnect = true)
            if (!autoConnectingPinned && !bleManager.isConnected()) {
                startScan()
            } else {
                refreshDeviceListUi()
            }
        } else {
            showDeviceEmptyState(
                message = "Permissões Bluetooth pendentes para localizar ou conectar ao painel da moto.",
                actionLabel = "Permitir acesso"
            ) {
                requestBlePermissions()
            }
            if (!showWelcomeFirst) {
                requestBlePermissions()
            }
        }

        rootLayout.post {
            if (!showWelcomeNoticeDialogIfNeeded()) {
                continueGuidedPermissionPrompts()
            }
            handleIncomingDeepLink(intent)
        }
    }

    override fun onStop() {
        super.onStop()
        bleManager.stopScan()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingDeepLink(intent)
        val requestedTab = intent?.getIntExtra(MaintenanceManager.EXTRA_OPEN_TAB, -1) ?: -1
        if (requestedTab in 0..1 && activeTabIndex != requestedTab) {
            switchTab(requestedTab)
        }
    }

    private fun handleIncomingDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "ridenavlink" && data.host == "home") {
            val query = data.getQueryParameter("q")?.trim().orEmpty()
            if (query.isNotEmpty()) {
                preferences.setHomeNavigationQuery(query)
            }
            bleManager.triggerTakeMeHomeAction()
            toast("Rotina \"Ir para casa\" acionada")
        }
    }

    override fun onResume() {
        super.onResume()
        val resolvedScheme = M3Theme.resolveColorScheme(this)
        if (
            resolvedScheme.isDark != scheme.isDark ||
            resolvedScheme.primary != scheme.primary ||
            resolvedScheme.surface != scheme.surface ||
            resolvedScheme.primaryContainer != scheme.primaryContainer ||
            resolvedScheme.surfaceContainer != scheme.surfaceContainer
        ) {
            recreate()
            return
        }
        animationsEnabled = M3Theme.areAnimationsEnabled(this)
        if (preferences.isAutoStartEnabled() && !BajajForegroundService.isRunning) {
            BajajForegroundService.startService(this)
        }
        MapsNotificationListener.requestRebindIfEnabled(this)
        maintenanceManager.refreshTrackingAndNotify()
        refreshMaintenanceUi(maintenanceManager.getSnapshot())
        refreshPinnedBikeUi()
        refreshSelectedAppsSummary()
        refreshBikeModelUi()
        refreshDiagnosticsUi()
        bleManager.pushCurrentStateToUi()

        if (pendingReturnFromNotificationSettings) {
            pendingReturnFromNotificationSettings = false
            if (MapsNotificationListener.isEnabledInSettings(this)) {
                toast("Leitura de notificações ativada!")
            }
            rootLayout.post {
                continueGuidedPermissionPrompts()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_ACTIVE_TAB, activeTabIndex)
        val scrollY = if (isWideLayout) (wideRightScrollView?.scrollY ?: 0) else compactScrollView.scrollY
        outState.putInt(KEY_SCROLL_Y, scrollY)
    }

    // =========================================================================
    // 1. ARQUITETURA ADAPTATIVA (Compact vs Medium/Expanded) — 2 MENUS
    // =========================================================================
    private fun buildUserInterface() {
        navTabLabels.clear()
        navTabPills.clear()
        navTabIcons.clear()
        navTabContainers.clear()
        signalBars.clear()

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(scheme.surface)
        }

        tabCockpitContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (activeTabIndex == 0) View.VISIBLE else View.GONE
        }
        tabProfileContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (activeTabIndex == 1) View.VISIBLE else View.GONE
        }

        if (isWideLayout) {
            buildWideAdaptiveShell()
        } else {
            buildCompactShell()
        }

        applyWindowInsets(rootLayout)
        setContentView(rootLayout)
    }

    private fun buildCompactShell() {
        compactScrollView = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }

        compactContentColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(96))
        }
        compactScrollView.addView(compactContentColumn)
        rootLayout.addView(compactScrollView)

        buildTopAppBar(compactContentColumn)
        buildVirtualClusterCard(compactContentColumn)
        hudClusterCard.visibility = if (activeTabIndex == 1) View.GONE else View.VISIBLE

        buildTelemetryStrip(tabCockpitContent)
        buildCockpitTab(tabCockpitContent)
        buildProfileTab(tabProfileContent)

        compactContentColumn.addView(tabCockpitContent)
        compactContentColumn.addView(tabProfileContent)

        buildDockedBottomNav(rootLayout)
    }

    private fun buildWideAdaptiveShell() {
        val horizontalRoot = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // 1. Navigation Rail (2 menus: Cockpit e Perfil)
        val rail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(scheme.surfaceContainer)
            setPadding(dp(6), dp(16), dp(6), dp(16))
            layoutParams = LinearLayout.LayoutParams(dp(88), LinearLayout.LayoutParams.MATCH_PARENT)
        }
        rail.addView(createNavItem("Cockpit", R.drawable.ic_nav_dashboard, 0, isRail = true))
        rail.addView(createNavItem("Perfil", R.drawable.ic_person, 1, isRail = true))
        wideNavRail = rail
        horizontalRoot.addView(rail)

        horizontalRoot.addView(View(this).apply {
            setBackgroundColor(scheme.outlineVariant)
            layoutParams = LinearLayout.LayoutParams(dp(1), LinearLayout.LayoutParams.MATCH_PARENT)
        })

        // 2. Supporting Pane Esquerdo (TopBar + Cluster Virtual + Telemetria)
        val leftScroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.44f)
        }
        val leftPane = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(12), dp(24))
        }
        buildTopAppBar(leftPane)
        buildVirtualClusterCard(leftPane)
        buildTelemetryStrip(leftPane)
        leftScroll.addView(leftPane)
        wideLeftScrollView = leftScroll
        horizontalRoot.addView(leftScroll)

        // 3. Pane Principal Direito
        val rightScroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.56f)
        }
        val rightWrapper = FrameLayout(this).apply {
            setPadding(dp(12), dp(16), dp(20), dp(24))
        }
        val rightMaxColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }

        buildCockpitTab(tabCockpitContent)
        buildProfileTab(tabProfileContent)

        rightMaxColumn.addView(tabCockpitContent)
        rightMaxColumn.addView(tabProfileContent)
        rightWrapper.addView(rightMaxColumn)
        rightScroll.addView(rightWrapper)
        wideRightScrollView = rightScroll
        horizontalRoot.addView(rightScroll)

        rightWrapper.post {
            val maxPx = dp(620)
            if (rightMaxColumn.width > maxPx) {
                val lp = rightMaxColumn.layoutParams as FrameLayout.LayoutParams
                lp.width = maxPx
                lp.gravity = Gravity.CENTER_HORIZONTAL
                rightMaxColumn.layoutParams = lp
            }
        }

        rootLayout.addView(horizontalRoot)
    }

    private fun setupEdgeToEdgeWindow() {
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val lightMask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(
                if (scheme.isDark) 0 else lightMask,
                lightMask
            )
        } else {
            @Suppress("DEPRECATION")
            var flags = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
            if (!scheme.isDark && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = flags
        }
    }

    private fun applyWindowInsets(targetRoot: View) {
        targetRoot.setOnApplyWindowInsetsListener { _, insets ->
            val leftInset: Int
            val topInset: Int
            val rightInset: Int
            val bottomInset: Int
            val imeBottom: Int

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val sys = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                val ime = insets.getInsets(WindowInsets.Type.ime())
                leftInset = sys.left
                topInset = sys.top
                rightInset = sys.right
                bottomInset = sys.bottom
                imeBottom = ime.bottom
            } else {
                @Suppress("DEPRECATION")
                leftInset = insets.systemWindowInsetLeft
                @Suppress("DEPRECATION")
                topInset = insets.systemWindowInsetTop
                @Suppress("DEPRECATION")
                rightInset = insets.systemWindowInsetRight
                @Suppress("DEPRECATION")
                bottomInset = insets.systemWindowInsetBottom
                imeBottom = 0
            }

            val isImeOpen = imeBottom > bottomInset + dp(80)
            val effectiveBottom = maxOf(bottomInset, imeBottom)

            if (isWideLayout) {
                wideNavRail?.setPadding(leftInset + dp(8), topInset + dp(16), dp(8), bottomInset + dp(16))
                wideLeftScrollView?.setPadding(0, topInset, 0, effectiveBottom)
                wideRightScrollView?.setPadding(0, topInset, rightInset, effectiveBottom)
            } else {
                bottomNavWrapper?.let { nav ->
                    nav.visibility = if (isImeOpen) View.GONE else View.VISIBLE
                    nav.setPadding(leftInset, 0, rightInset, bottomInset)
                }
                val extraForNav = if (isImeOpen) dp(16) else dp(96)
                compactContentColumn.setPadding(
                    leftInset + dp(16),
                    topInset + dp(8),
                    rightInset + dp(16),
                    effectiveBottom + extraForNav
                )
            }

            insets
        }
    }

    // =========================================================================
    // 2. TOP APP BAR
    // =========================================================================
    private fun buildTopAppBar(parent: LinearLayout) {
        val appBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(56)
            setPadding(0, dp(4), 0, dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val brandIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_brand_mark)
            setColorFilter(scheme.primary)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = LinearLayout.LayoutParams(dp(26), dp(26)).apply {
                setMargins(0, 0, dp(10), 0)
            }
        }
        appBar.addView(brandIcon)

        val title = TextView(this).apply {
            text = "RideNav Link"
            M3Theme.applyRole(this, M3TypeRole.HEADLINE, scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        M3Theme.markAccessibilityHeading(title)
        appBar.addView(title)

        val statusHitArea = FrameLayout(this).apply {
            minimumHeight = dp(48)
            minimumWidth = dp(48)
            isClickable = true
            isFocusable = true
            contentDescription = "Estado da conexão Bluetooth"
            setOnClickListener {
                if (!checkBlePermissions()) {
                    requestBlePermissions()
                } else {
                    if (activeTabIndex != 0) {
                        switchTab(0)
                    }
                    if (!bleManager.isConnected() && !bleManager.isConnecting() && !bleManager.isPassiveWaiting()) {
                        bleManager.tryAutoConnectPinned(preferPassiveAutoConnect = false)
                    }
                    toast(bleManager.getStatusMessage())
                }
            }
        }

        statusChipContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(32)
            setPadding(dp(10), dp(6), dp(12), dp(6))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(999).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = scheme.outlineVariant,
                normalStrokeWidthPx = dp(1)
            )
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }
        }

        statusChipIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_bluetooth, 15, scheme.primary)
        (statusChipIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(6), 0)
        statusChipContainer.addView(statusChipIcon)

        statusBadge = TextView(this).apply {
            text = "Desconectado"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurface)
            includeFontPadding = false
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        statusChipContainer.addView(statusBadge)
        statusHitArea.addView(statusChipContainer)
        appBar.addView(statusHitArea)

        parent.addView(appBar)
    }

    // =========================================================================
    // 3. EXPRESSIVE HERO: PRÉVIA DO PAINEL (Reflete Maps ao vivo)
    // =========================================================================
    private fun buildVirtualClusterCard(parent: LinearLayout) {
        hudClusterCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(M3Shape.EXTRA_LARGE_DP).toFloat()
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(16)) }
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }

        hudClusterTag = TextView(this).apply {
            text = "Prévia do painel"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        M3Theme.markAccessibilityHeading(hudClusterTag)
        topRow.addView(hudClusterTag)

        hudSourceBadge = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(4), dp(10), dp(4))
            background = M3Theme.roundedSurface(scheme.surfaceContainerHighest, dp(M3Shape.FULL_DP).toFloat())
        }
        hudSourceBadgeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_map, 14, scheme.onSurfaceVariant)
        (hudSourceBadgeIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(5), 0)
        hudSourceBadgeText = TextView(this).apply {
            text = "Inativo"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            includeFontPadding = false
            maxLines = 1
        }
        hudSourceBadge.addView(hudSourceBadgeIcon)
        hudSourceBadge.addView(hudSourceBadgeText)
        topRow.addView(hudSourceBadge)
        hudClusterCard.addView(topRow)

        val centerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }

        hudArrowIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_arrow_straight, 44, scheme.onSurfaceVariant)
        (hudArrowIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(16), 0)
        centerRow.addView(hudArrowIcon)

        val distCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }

        val distRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
        }

        hudDistanceValue = TextView(this).apply {
            text = "--"
            M3Theme.applyRole(this, M3TypeRole.DISPLAY_NUMERAL, scheme.onSurface)
            fontFeatureSettings = "tnum"
            includeFontPadding = false
            maxLines = 1
        }
        distRow.addView(hudDistanceValue)

        hudDistanceUnit = TextView(this).apply {
            text = ""
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.primary)
            setPadding(dp(2), 0, 0, dp(4))
            includeFontPadding = false
            maxLines = 1
        }
        distRow.addView(hudDistanceUnit)
        distCol.addView(distRow)

        hudManeuverSubtext = TextView(this).apply {
            text = "Sem rota ativa"
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurfaceVariant)
            setPadding(0, dp(2), 0, 0)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        distCol.addView(hudManeuverSubtext)
        centerRow.addView(distCol)
        hudClusterCard.addView(centerRow)

        val streetRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        hudStreetIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 18, scheme.onSurfaceVariant)
        (hudStreetIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(8), 0)
        streetRow.addView(hudStreetIcon)

        hudStreetText = TextView(this).apply {
            text = "Aguardando rota no Google Maps"
            M3Theme.applyRole(this, M3TypeRole.TITLE_SMALL, scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        streetRow.addView(hudStreetText)
        hudClusterCard.addView(streetRow)

        hudCallBanner = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = M3Theme.roundedSurface(scheme.errorContainer, dp(M3Shape.MEDIUM_DP).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, 0) }
            visibility = View.GONE
        }

        val callBannerIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_phone_call, 18, scheme.onErrorContainer)
        (callBannerIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(8), 0)
        hudCallBanner.addView(callBannerIcon)

        hudCallerNameText = TextView(this).apply {
            text = "Chamada"
            M3Theme.applyRole(this, M3TypeRole.TITLE_SMALL, scheme.onErrorContainer)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        hudCallBanner.addView(hudCallerNameText)

        val callStateTag = TextView(this).apply {
            text = "Tocando"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onErrorContainer)
            maxLines = 1
        }
        hudCallBanner.addView(callStateTag)
        hudClusterCard.addView(hudCallBanner)

        parent.addView(hudClusterCard)
    }

    // =========================================================================
    // 4. FAIXA DE TELEMETRIA
    // =========================================================================
    private fun buildTelemetryStrip(parent: LinearLayout) {
        addSectionHeader(parent, "Telemetria")

        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(14), dp(8), dp(14))
            background = M3Theme.roundedSurface(scheme.surfaceContainer, dp(M3Shape.LARGE_DP).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }

        val col1 = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(6), 0, dp(6), 0)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        battIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_battery, 18, scheme.onSurfaceVariant)
        col1.addView(battIcon)
        battValueText = TextView(this).apply {
            text = "100%"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            fontFeatureSettings = "tnum"
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, dp(6), 0, dp(5))
        }
        col1.addView(battValueText)

        val barTrack = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 100f
            background = M3Theme.roundedSurface(scheme.outlineVariant, dp(2).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(4))
        }
        battFillView = View(this).apply {
            background = M3Theme.roundedSurface(scheme.primary, dp(2).toFloat())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 100f)
        }
        battEmptyView = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0f)
        }
        barTrack.addView(battFillView)
        barTrack.addView(battEmptyView)
        col1.addView(barTrack)

        val battLabel = TextView(this).apply {
            text = "Bateria"
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, dp(5), 0, 0)
        }
        col1.addView(battLabel)
        strip.addView(col1)

        strip.addView(createVerticalHairline())

        val col2 = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(6), 0, dp(6), 0)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        signalIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_signal, 18, scheme.onSurfaceVariant)
        col2.addView(signalIcon)
        signalValueText = TextView(this).apply {
            text = "4/4"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            fontFeatureSettings = "tnum"
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, dp(6), 0, dp(4))
        }
        col2.addView(signalValueText)

        val signalBarsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(10))
        }
        signalBars.clear()
        val heights = intArrayOf(dp(4), dp(6), dp(8), dp(10))
        for (i in 0..3) {
            val bar = View(this).apply {
                background = M3Theme.roundedSurface(scheme.primary, dp(1).toFloat())
                layoutParams = LinearLayout.LayoutParams(dp(4), heights[i]).apply {
                    setMargins(dp(1), 0, dp(1), 0)
                }
            }
            signalBars.add(bar)
            signalBarsRow.addView(bar)
        }
        col2.addView(signalBarsRow)

        val sigLabel = TextView(this).apply {
            text = "Sinal"
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, dp(4), 0, 0)
        }
        col2.addView(sigLabel)
        strip.addView(col2)

        strip.addView(createVerticalHairline())

        val col3 = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(6), 0, dp(6), 0)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        callIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_phone_call, 18, scheme.onSurfaceVariant)
        col3.addView(callIcon)
        callValueText = TextView(this).apply {
            text = "Livre"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(6), 0, dp(4))
        }
        col3.addView(callValueText)

        callStatusDot = View(this).apply {
            background = M3Theme.roundedSurface(scheme.outline, dp(4).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(8), dp(8))
        }
        col3.addView(callStatusDot)

        val callLabel = TextView(this).apply {
            text = "Chamadas"
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(0, dp(5), 0, 0)
        }
        col3.addView(callLabel)
        strip.addView(col3)

        parent.addView(strip)
    }

    // =========================================================================
    // 5. ABA 1: COCKPIT (Sub-aviso Revisão + Moto Fixada + BLE + Maps + Notif)
    // =========================================================================
    private fun buildCockpitTab(parent: LinearLayout) {
        cockpitMaintenanceNoticeCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(54)
            setPadding(dp(14), dp(10), dp(12), dp(10))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.warningContainer,
                radiusPx = dp(14).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(4), 0, dp(4)) }
            visibility = View.GONE
            isClickable = true
            isFocusable = true
            setOnClickListener { switchTab(1) }
        }
        applyTactileFeedback(cockpitMaintenanceNoticeCard)

        cockpitMaintenanceNoticeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_warning, 18, scheme.onWarningContainer)
        (cockpitMaintenanceNoticeIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(10), 0)
        cockpitMaintenanceNoticeCard.addView(cockpitMaintenanceNoticeIcon)

        val noticeTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        cockpitMaintenanceNoticeTitle = TextView(this).apply {
            M3Theme.applyRole(this, M3TypeRole.TITLE_SMALL, scheme.onWarningContainer)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        noticeTextCol.addView(cockpitMaintenanceNoticeTitle)

        cockpitMaintenanceNoticeDetail = TextView(this).apply {
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onWarningContainer)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(1), 0, 0)
        }
        noticeTextCol.addView(cockpitMaintenanceNoticeDetail)
        cockpitMaintenanceNoticeCard.addView(noticeTextCol)

        cockpitMaintenanceNoticeChevron = M3Theme.makeTintedIcon(this, R.drawable.ic_chevron_right, 18, scheme.onWarningContainer)
        cockpitMaintenanceNoticeCard.addView(cockpitMaintenanceNoticeChevron)
        parent.addView(cockpitMaintenanceNoticeCard)

        // Banner de aviso quando "Localização o tempo todo" não está ativa
        cockpitLocationWarningCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(12), dp(10))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.warningContainer,
                radiusPx = dp(16).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(4), 0, dp(4)) }
            visibility = View.GONE
            isClickable = true
            isFocusable = true
            setOnClickListener { requestAlwaysLocationPermission() }
        }
        applyTactileFeedback(cockpitLocationWarningCard)

        val locationWarningIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 18, scheme.onWarningContainer)
        (locationWarningIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(10), 0)
        cockpitLocationWarningCard.addView(locationWarningIcon)

        val locationWarningTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        cockpitLocationWarningTitle = TextView(this).apply {
            M3Theme.applyRole(this, M3TypeRole.TITLE_SMALL, scheme.onWarningContainer)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        locationWarningTextCol.addView(cockpitLocationWarningTitle)

        cockpitLocationWarningDetail = TextView(this).apply {
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onWarningContainer)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(1), 0, 0)
        }
        locationWarningTextCol.addView(cockpitLocationWarningDetail)
        cockpitLocationWarningCard.addView(locationWarningTextCol)

        val locationWarningChevron = M3Theme.makeTintedIcon(this, R.drawable.ic_chevron_right, 18, scheme.onWarningContainer)
        cockpitLocationWarningCard.addView(locationWarningChevron)
        parent.addView(cockpitLocationWarningCard)

        addSectionHeader(parent, "Moto fixada")
        pinnedBikeContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        parent.addView(pinnedBikeContainer)

        addSectionHeader(parent, "Dispositivos Bluetooth")
        deviceContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        parent.addView(deviceContainer)

        scanDevicesButton = createM3Button(
            btnText = "Buscar painel",
            iconRes = R.drawable.ic_sync,
            bgColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            rippleColor = scheme.rippleOnSurface,
            bottomMarginDp = 8
        ) {
            if (checkBlePermissions()) {
                startScan()
                toast("Buscando painel da moto...")
            } else {
                requestBlePermissions()
            }
        }
        scanDevicesButtonLabel = scanDevicesButton.getChildAt(1) as TextView
        parent.addView(scanDevicesButton)

        addSectionHeader(parent, "Navegação e alertas")
        val mapsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val mapsHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(6)) }
        }
        val mapsIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_map, 20, scheme.onSurfaceVariant)
        (mapsIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(10), 0)
        mapsHeader.addView(mapsIcon)

        val mapsTitle = TextView(this).apply {
            text = "Espelhamento automático"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        mapsHeader.addView(mapsTitle)
        mapsCard.addView(mapsHeader)

        mapsListenerStatusText = TextView(this).apply {
            text = "Verificando acesso às notificações..."
            M3Theme.applyType(this, 13f, bold = true, color = scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(4))
        }
        mapsCard.addView(mapsListenerStatusText)

        mapsLastCaptureText = TextView(this).apply {
            text = "Última captura: Nenhuma rota capturada"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(14))
            setLineSpacing(0f, 1.25f)
        }
        mapsCard.addView(mapsLastCaptureText)

        val btnOpenMaps = createM3Button(
            btnText = "Abrir Google Maps",
            iconRes = R.drawable.ic_map,
            bgColor = scheme.primary,
            contentColor = scheme.onPrimary,
            rippleColor = scheme.rippleOnPrimary,
            bottomMarginDp = 8
        ) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=posto+de+gasolina")).apply {
                setPackage("com.google.android.apps.maps")
            }
            try {
                startActivity(intent)
            } catch (_: Exception) {
                toast("Google Maps não encontrado")
            }
        }
        mapsCard.addView(btnOpenMaps)

        /*
        // [FUTURAS MELHORIAS: MAPA LIVRE ALTERNATIVO (OSM / LEAFLET)]
        val btnOpenFreeMap = createM3Button(
            btnText = "Mapa Livre (OSM)",
            iconRes = R.drawable.ic_map,
            bgColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            rippleColor = scheme.rippleOnSurface,
            bottomMarginDp = 8
        ) {
            openFreeCommercialMapDialog()
        }
        mapsCard.addView(btnOpenFreeMap)
        */

        btnEnableListenerInCockpit = createM3Button(
            btnText = "Ativar captura de notificações",
            iconRes = R.drawable.ic_notifications,
            bgColor = scheme.errorContainer,
            contentColor = scheme.onErrorContainer,
            rippleColor = scheme.rippleOnSurface,
            bottomMarginDp = 8
        ) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        mapsCard.addView(btnEnableListenerInCockpit)

        val roadAlertsPair = createM3SwitchRow(
            title = "Alertas de trânsito e polícia (Maps)",
            subtitle = "Exibe polícia, radar, acidente e obras como breve chamada (10s) no painel",
            iconRes = R.drawable.ic_warning,
            checked = preferences.isMapsRoadAlertsEnabled(),
            contentDesc = "Ativar alertas de trânsito, radar e polícia do Google Maps no painel"
        ) { checked ->
            preferences.setMapsRoadAlertsEnabled(checked)
            toast(if (checked) "Alertas viários do Maps ativados" else "Alertas viários do Maps pausados")
            refreshDiagnosticsUi()
        }
        (roadAlertsPair.first.layoutParams as? LinearLayout.LayoutParams)?.topMargin = dp(6)
        mapsRoadAlertsSwitch = roadAlertsPair.second
        mapsCard.addView(roadAlertsPair.first)
        mapsCard.addView(createHorizontalHairline())

        val selectorRow = createListActionRow(
            title = "Aplicativos permitidos no painel",
            subtitle = "Carregando aplicativos...",
            iconRes = R.drawable.ic_apps,
            iconTint = scheme.onSurfaceVariant
        ) {
            openInstalledAppsSelectorDialog()
        }
        val selectorTextCol = selectorRow.getChildAt(1) as LinearLayout
        selectedAppsSummaryText = selectorTextCol.getChildAt(1) as TextView
        mapsCard.addView(selectorRow)
        parent.addView(mapsCard)

        // ---------------------------------------------------------------------
        // CONTROLES DO GUIDÃO, MÍDIA E SMS (Somente modelos compatíveis)
        // ---------------------------------------------------------------------
        integrationsSectionHeader = addSectionHeader(parent, "Controles e integrações")
        val integrationsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        integrationsCardContainer = integrationsCard

        val controlsPair = createM3SwitchRow(
            title = "Comandos do guidão",
            subtitle = "Volume, atender ou recusar chamadas, música e ir para casa",
            iconRes = R.drawable.ic_two_wheeler,
            checked = preferences.isClusterControlsEnabled(),
            contentDesc = "Ativar ou desativar leitura de comandos do guidão"
        ) { checked ->
            preferences.setClusterControlsEnabled(checked)
            if (checked) bleManager.nudgeControlsPolling()
            toast(if (checked) "Comandos do guidão ativados" else "Comandos do guidão pausados")
            refreshDiagnosticsUi()
        }
        clusterControlsSwitch = controlsPair.second
        integrationsCard.addView(controlsPair.first)
        integrationsCard.addView(createHorizontalHairline())

        val nativeSmsPair = createM3SwitchRow(
            title = "Alertas de SMS",
            subtitle = "Mostra novas mensagens de texto diretamente no painel",
            iconRes = R.drawable.ic_sms,
            checked = preferences.isNativeSmsEnabled(),
            contentDesc = "Ativar alertas de SMS no painel"
        ) { checked ->
            preferences.setNativeSmsEnabled(checked)
            if (checked && checkSelfPermission(Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
                requestSmsAndCallControlPermissions()
            } else {
                toast(if (checked) "Alertas de SMS ativados" else "Alertas de SMS pausados")
            }
            refreshDiagnosticsUi()
        }
        nativeSmsSwitch = nativeSmsPair.second
        integrationsCard.addView(nativeSmsPair.first)
        integrationsCard.addView(createHorizontalHairline())

        val autoSmsRejectPair = createM3SwitchRow(
            title = "Enviar SMS automático ao recusar",
            subtitle = "Dispara resposta rápida ao recusar uma ligação pelo guidão",
            iconRes = R.drawable.ic_call_end,
            checked = preferences.isAutoSmsOnRejectEnabled(),
            contentDesc = "Ativar envio automático de SMS ao recusar chamada"
        ) { checked ->
            preferences.setAutoSmsOnRejectEnabled(checked)
            if (checked && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                requestSmsAndCallControlPermissions()
            } else {
                toast(if (checked) "Resposta automática por SMS ativada" else "Resposta automática desativada")
            }
            refreshDiagnosticsUi()
        }
        autoSmsRejectSwitch = autoSmsRejectPair.second
        integrationsCard.addView(autoSmsRejectPair.first)
        integrationsCard.addView(createHorizontalHairline())

        val quickSmsRow = createListActionRow(
            title = "Mensagem rápida de recusa",
            subtitle = preferences.getQuickReplySmsText(),
            iconRes = R.drawable.ic_chat_message,
            iconTint = scheme.onSurfaceVariant
        ) {
            openTextSettingDialog(
                title = "Mensagem rápida de recusa",
                subtitle = "Texto enviado via SMS quando você recusa uma ligação pelo guidão.",
                fieldHint = "Ex.: Estou pilotando, ligo assim que possível.",
                initialValue = preferences.getQuickReplySmsText(),
                neutralText = "Padrão"
            ) { newText ->
                preferences.setQuickReplySmsText(newText)
                refreshDiagnosticsUi()
                toast("Mensagem de recusa salva")
            }
        }
        quickReplySmsSummaryText = (quickSmsRow.getChildAt(1) as LinearLayout).getChildAt(1) as TextView
        integrationsCard.addView(quickSmsRow)
        integrationsCard.addView(createHorizontalHairline())

        val homeNavRow = createListActionRow(
            title = "Destino \"Ir para casa\"",
            subtitle = preferences.getHomeNavigationQuery().ifBlank { "Não definido (busca \"casa\" no Maps)" },
            iconRes = R.drawable.ic_location_pin,
            iconTint = scheme.onSurfaceVariant
        ) {
            openTextSettingDialog(
                title = "Destino \"Ir para casa\"",
                subtitle = "Endereço ou local aberto no Google Maps ao acionar Ir para casa no painel.",
                fieldHint = "Rua, número, cidade ou CEP",
                initialValue = preferences.getHomeNavigationQuery(),
                neutralText = "Limpar"
            ) { newQuery ->
                preferences.setHomeNavigationQuery(newQuery)
                refreshDiagnosticsUi()
                toast(if (newQuery.isBlank()) "Destino padrão restaurado" else "Destino salvo")
            }
        }
        homeNavSummaryText = (homeNavRow.getChildAt(1) as LinearLayout).getChildAt(1) as TextView
        integrationsCard.addView(homeNavRow)
        integrationsCard.addView(createHorizontalHairline())

        lateinit var homeRoutineModeSubtitle: TextView
        val homeRoutineModeRow = createListActionRow(
            title = "Ação \"Ir para casa\"",
            subtitle = preferences.getHomeRoutineActionMode().label,
            iconRes = R.drawable.ic_apps,
            iconTint = scheme.onSurfaceVariant
        ) {
            val modes = HomeRoutineActionMode.values()
            val labels = modes.map { it.label }.toTypedArray()
            val currentIdx = modes.indexOf(preferences.getHomeRoutineActionMode()).coerceAtLeast(0)
            android.app.AlertDialog.Builder(this)
                .setTitle("Ação do botão \"Ir para casa\"")
                .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                    val chosen = modes[which]
                    preferences.setHomeRoutineActionMode(chosen)
                    homeRoutineModeSubtitle.text = chosen.label
                    dialog.dismiss()
                    toast("Modo salvo: ${chosen.label}")
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        homeRoutineModeSubtitle = (homeRoutineModeRow.getChildAt(1) as LinearLayout).getChildAt(1) as TextView
        integrationsCard.addView(homeRoutineModeRow)
        integrationsCard.addView(createHorizontalHairline())

        lateinit var homeWebhookSubtitle: TextView
        val homeWebhookRow = createListActionRow(
            title = "Webhook da Rotina (Google Home)",
            subtitle = preferences.getHomeRoutineWebhookUrl().ifBlank { "Opcional: sem URL (abre Assistente/Google Home)" },
            iconRes = R.drawable.ic_sync,
            iconTint = scheme.onSurfaceVariant
        ) {
            openTextSettingDialog(
                title = "Webhook da Rotina (Google Home)",
                subtitle = "URL HTTP/HTTPS (ex.: Home Assistant, IFTTT, Voice Monkey) disparada em segundo plano ao acionar Ir para casa. Deixe vazio para abrir o Assistente/Google Home.",
                fieldHint = "https://...",
                initialValue = preferences.getHomeRoutineWebhookUrl(),
                neutralText = "Limpar"
            ) { newUrl ->
                preferences.setHomeRoutineWebhookUrl(newUrl)
                homeWebhookSubtitle.text = newUrl.ifBlank { "Opcional: sem URL (abre Assistente/Google Home)" }
                toast(if (newUrl.isBlank()) "Webhook removido" else "Webhook salvo")
            }
        }
        homeWebhookSubtitle = (homeWebhookRow.getChildAt(1) as LinearLayout).getChildAt(1) as TextView
        integrationsCard.addView(homeWebhookRow)
        integrationsCard.addView(createHorizontalHairline())

        val atalhoRow = createListActionRow(
            title = "Atalho",
            subtitle = "Abrir Google Home (rotina)",
            iconRes = R.drawable.ic_apps,
            iconTint = scheme.onSurfaceVariant
        ) {
            val launchIntent = packageManager.getLaunchIntentForPackage("com.google.android.apps.chromecast.app")
            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                toast("Google Home não encontrado neste aparelho")
            }
        }
        integrationsCard.addView(atalhoRow)
        integrationsCard.addView(createHorizontalHairline())

        val mediaPkgRow = createListActionRow(
            title = "Player padrão de música",
            subtitle = resolveMediaPackageDisplay(preferences.getPreferredMediaPackage()),
            iconRes = R.drawable.ic_apps,
            iconTint = scheme.onSurfaceVariant
        ) {
            openPreferredMediaDialog()
        }
        preferredMediaSummaryText = (mediaPkgRow.getChildAt(1) as LinearLayout).getChildAt(1) as TextView
        integrationsCard.addView(mediaPkgRow)

        parent.addView(integrationsCard)

        buildDonationSection(parent)
    }

    private fun refreshPinnedBikeUi() {
        if (!::pinnedBikeContainer.isInitialized) return

        val pinnedAddr = preferences.getPinnedAddress()
        val pinnedName = preferences.getPinnedName()
        val isConnectedToPinned = pinnedAddr != null &&
            bleManager.isConnected() &&
            pinnedAddr.equals(bleManager.getConnectedAddress(), ignoreCase = true)
        val isConnectingPinned = pinnedAddr != null &&
            bleManager.isConnecting() &&
            pinnedAddr.equals(bleManager.getConnectedAddress(), ignoreCase = true)
        val isWaitingPinned = pinnedAddr != null &&
            bleManager.isPassiveWaiting() &&
            pinnedAddr.equals(bleManager.getConnectedAddress(), ignoreCase = true)

        val rawName = pinnedName ?: "Moto Bajaj"
        val customName = pinnedAddr?.let { preferences.getCustomDeviceName(it) }
        val displayName = pinnedAddr?.let { preferences.getDisplayName(it, rawName) } ?: ""

        val signature = "$pinnedAddr|$rawName|$displayName|$isConnectedToPinned|$isConnectingPinned|$isWaitingPinned"
        if (signature == lastPinnedBikeSignature) return
        lastPinnedBikeSignature = signature

        pinnedBikeContainer.removeAllViews()

        if (pinnedAddr == null) {
            val emptyRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            val icon = M3Theme.makeTintedIcon(this, R.drawable.ic_pin, 20, scheme.onSurfaceVariant)
            (icon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(12), 0)
            emptyRow.addView(icon)

            val txt = TextView(this).apply {
                text = "Nenhuma moto fixada. Toque em Fixar em um dispositivo abaixo para salvar e reconectar automaticamente."
                M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
                setLineSpacing(0f, 1.25f)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            }
            emptyRow.addView(txt)
            pinnedBikeContainer.addView(emptyRow)
            return
        }

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val infoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        val leadView: View = if (isConnectingPinned) {
            M3ExpressiveLoadingIndicator(this, scheme, sizeDp = 32, contained = true).apply {
                layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                    setMargins(0, 0, dp(12), 0)
                }
            }
        } else {
            M3Theme.makeTintedIcon(
                this,
                R.drawable.ic_two_wheeler,
                24,
                if (isConnectedToPinned) scheme.tertiary else scheme.primary
            ).apply {
                (layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(12), 0)
            }
        }
        infoRow.addView(leadView)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }
        val nameTv = TextView(this).apply {
            text = displayName
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        col.addView(nameTv)

        val statusLabel = when {
            isConnectedToPinned -> "Conectada • reconexão automática ativa"
            isConnectingPinned -> "Conectando..."
            isWaitingPinned -> "Aguardando moto ligar"
            else -> "$pinnedAddr • desconectada"
        }
        val fullSub = if (customName != null && !customName.equals(rawName, ignoreCase = true)) {
            "$statusLabel • Painel: $rawName"
        } else {
            statusLabel
        }
        val subTv = TextView(this).apply {
            text = fullSub
            M3Theme.applyType(
                this,
                12f,
                bold = isConnectedToPinned,
                color = if (isConnectedToPinned) scheme.tertiary else scheme.onSurfaceVariant
            )
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        col.addView(subTv)
        infoRow.addView(col)

        val renameBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Alterar nome da moto"
            setOnClickListener {
                openRenameDeviceDialog(pinnedAddr, rawName)
            }
        }
        val renameIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_edit, 20, scheme.onSurfaceVariant)
        renameIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        renameBtn.addView(renameIcon)
        infoRow.addView(renameBtn)

        body.addView(infoRow)

        val btnRow = createTwoColRow(bottomMarginDp = 0)
        val connectBtn = createM3Button(
            btnText = if (isConnectedToPinned || isConnectingPinned) "Desconectar" else "Conectar agora",
            iconRes = if (isConnectedToPinned || isConnectingPinned) R.drawable.ic_bluetooth_disabled else R.drawable.ic_bluetooth,
            bgColor = if (isConnectedToPinned || isConnectingPinned) scheme.secondaryContainer else scheme.primary,
            contentColor = if (isConnectedToPinned || isConnectingPinned) scheme.onSecondaryContainer else scheme.onPrimary,
            rippleColor = if (isConnectedToPinned || isConnectingPinned) scheme.rippleOnSurface else scheme.rippleOnPrimary,
            bottomMarginDp = 0
        ) {
            if (isConnectedToPinned || isConnectingPinned) {
                bleManager.disconnect(userInitiated = true)
                toast("Desconectado manualmente")
            } else {
                if (!checkBlePermissions()) {
                    requestBlePermissions()
                } else {
                    bleManager.connectByAddress(pinnedAddr, rawName, autoConnect = false, isReconnect = false)
                }
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(0, 0, dp(4), 0)
            }
        }

        val unpinBtn = createM3Button(
            btnText = "Desafixar",
            iconRes = R.drawable.ic_pin,
            bgColor = Color.TRANSPARENT,
            contentColor = scheme.error,
            rippleColor = scheme.rippleOnSurface,
            strokeColor = scheme.outline,
            bottomMarginDp = 0
        ) {
            preferences.unpinDevice()
            refreshPinnedBikeUi()
            refreshDeviceListUi()
            refreshMaintenanceUi(maintenanceManager.getSnapshot())
            toast("Moto desafixada")
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(dp(4), 0, 0, 0)
            }
        }
        btnRow.addView(connectBtn)
        btnRow.addView(unpinBtn)
        body.addView(btnRow)

        pinnedBikeContainer.addView(body)
    }

    private fun showDeviceEmptyState(
        message: String,
        actionLabel: String? = null,
        isLoading: Boolean = false,
        onAction: (() -> Unit)? = null
    ) {
        lastDeviceListSignature = null
        deviceContainer.removeAllViews()
        val emptyBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val leadIndicator: View = if (isLoading) {
            M3ExpressiveLoadingIndicator(this, scheme, sizeDp = 36, contained = true).apply {
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply {
                    setMargins(0, 0, dp(12), 0)
                }
            }
        } else {
            M3Theme.makeTintedIcon(this, R.drawable.ic_bluetooth, 20, scheme.onSurfaceVariant).apply {
                (layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(12), 0)
            }
        }
        row.addView(leadIndicator)

        val msgText = TextView(this).apply {
            text = message
            M3Theme.applyType(this, 14f, bold = false, color = scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.2f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        row.addView(msgText)
        emptyBlock.addView(row)

        if (actionLabel != null && onAction != null) {
            val actionBtn = createM3Button(
                btnText = actionLabel,
                iconRes = R.drawable.ic_bluetooth,
                bgColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                rippleColor = scheme.rippleOnSurface,
                bottomMarginDp = 0
            ) {
                onAction()
            }
            (actionBtn.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(12), 0, 0)
            emptyBlock.addView(actionBtn)
        }
        deviceContainer.addView(emptyBlock)
    }

    private fun refreshDeviceListUi() {
        if (!::deviceContainer.isInitialized) return
        if (discoveredDevices.isEmpty()) {
            showDeviceEmptyState(
                message = "Toque em Buscar painel abaixo para procurar sua moto por perto."
            )
            return
        }

        val sorted = discoveredDevices.values.sortedByDescending { dev ->
            val n = dev.name ?: ""
            val isBajaj = n.contains("DOMINAR", ignoreCase = true) ||
                n.contains("BAJAJ", ignoreCase = true) ||
                n.contains("PULSAR", ignoreCase = true)
            val pinnedBonus = if (preferences.isPinned(dev.address)) 2 else 0
            pinnedBonus + if (isBajaj) 1 else 0
        }

        val devSig = sorted.joinToString("|") { d ->
            "${d.address}:${preferences.getDisplayName(d.address, d.name)}:${preferences.isPinned(d.address)}"
        }
        if (devSig == lastDeviceListSignature) return
        lastDeviceListSignature = devSig

        deviceContainer.removeAllViews()
        sorted.forEachIndexed { idx, device ->
            if (idx > 0) {
                deviceContainer.addView(createHorizontalHairline())
            }
            deviceContainer.addView(buildDeviceRow(device))
        }
    }

    private fun buildDeviceRow(device: BluetoothDevice): LinearLayout {
        val bleName = device.name?.takeIf { it.isNotBlank() } ?: "Dispositivo Bluetooth"
        val addr = device.address
        val displayName = preferences.getDisplayName(addr, bleName)
        val customName = preferences.getCustomDeviceName(addr)
        val isBajaj = bleName.contains("DOMINAR", ignoreCase = true) ||
            bleName.contains("BAJAJ", ignoreCase = true) ||
            bleName.contains("PULSAR", ignoreCase = true)
        val isPinned = preferences.isPinned(addr)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(14), dp(10), dp(10), dp(10))
            background = M3Theme.roundedSurface(
                bgColor = if (isBajaj && !isPinned) scheme.surfaceContainer else Color.TRANSPARENT,
                radiusPx = 0f
            )
            isLongClickable = true
            setOnLongClickListener {
                openRenameDeviceDialog(addr, bleName)
                true
            }
        }

        val leadIcon = if (isBajaj || isPinned) {
            M3Theme.makeTintedIcon(
                this,
                R.drawable.ic_two_wheeler,
                24,
                scheme.primary
            ).apply {
                (layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(12), 0)
            }
        } else {
            M3Theme.makeTintedIcon(this, R.drawable.ic_bluetooth, 20, scheme.onSurfaceVariant).apply {
                (layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(12), 0)
            }
        }
        row.addView(leadIcon)

        val infoCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }
        val devName = TextView(this).apply {
            text = if (isPinned) "$displayName (Fixada)" else displayName
            M3Theme.applyType(this, 14f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        infoCol.addView(devName)

        val devAddr = TextView(this).apply {
            text = if (customName != null && !customName.equals(bleName, ignoreCase = true)) {
                "$addr • Original: $bleName"
            } else {
                addr
            }
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        infoCol.addView(devAddr)
        row.addView(infoCol)

        // Botão Fixar / Fixada (48dp x 48dp)
        val pinBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                setMargins(0, 0, dp(4), 0)
            }
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = if (isPinned) scheme.primaryContainer else Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = if (isPinned) "Desafixar $displayName" else "Fixar $displayName"
            setOnClickListener {
                if (isPinned) {
                    preferences.unpinDevice()
                    toast("$displayName desafixada")
                } else {
                    preferences.pinDevice(addr, bleName)
                    toast("$displayName fixada como moto principal")
                }
                refreshPinnedBikeUi()
                refreshDeviceListUi()
                refreshMaintenanceUi(maintenanceManager.getSnapshot())
            }
        }
        val pinIcon = M3Theme.makeTintedIcon(
            this,
            R.drawable.ic_pin,
            19,
            if (isPinned) scheme.onPrimaryContainer else scheme.onSurfaceVariant
        )
        pinIcon.layoutParams = FrameLayout.LayoutParams(dp(19), dp(19)).apply { gravity = Gravity.CENTER }
        pinBtn.addView(pinIcon)
        row.addView(pinBtn)

        // Botão Conectar (alvo >= 48dp altura)
        val connectBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            minimumWidth = dp(76)
            minimumHeight = dp(48)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.secondaryContainer,
                radiusPx = dp(999).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Conectar a $displayName"
            setOnClickListener {
                bleManager.connect(device)
                refreshPinnedBikeUi()
            }
        }
        val connectTxt = TextView(this).apply {
            text = "Conectar"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSecondaryContainer)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        connectBtn.addView(connectTxt)
        row.addView(connectBtn)

        return row
    }


    private fun createM3SwitchRow(
        title: String,
        subtitle: String,
        iconRes: Int,
        checked: Boolean,
        contentDesc: String,
        onCheckedChanged: (Boolean) -> Unit
    ): Pair<LinearLayout, M3SwitchView> {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
        }
        val icon = M3Theme.makeTintedIcon(this, iconRes, 22, scheme.onSurfaceVariant)
        (icon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(14), 0)
        row.addView(icon)

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(10), 0)
            }
        }
        textCol.addView(TextView(this).apply {
            text = title
            M3Theme.applyType(this, 15f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        textCol.addView(TextView(this).apply {
            text = subtitle
            M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        })
        row.addView(textCol)

        val sw = M3SwitchView(this, scheme).apply {
            isChecked = checked
            contentDescription = contentDesc
            setOnCheckedChangeListener { _, isNowChecked ->
                onCheckedChanged(isNowChecked)
            }
        }
        row.addView(sw)
        row.setOnClickListener { sw.toggle() }
        return row to sw
    }

    private fun openTextSettingDialog(
        title: String,
        subtitle: String,
        fieldHint: String,
        initialValue: String,
        neutralText: String,
        onSave: (String) -> Unit
    ) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val fieldRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            background = M3Theme.textFieldSurface(this@MainActivity, scheme, dp(12).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val edit = EditText(this).apply {
            setText(initialValue)
            setSelection(initialValue.length)
            hint = fieldHint
            setTextColor(scheme.onSurface)
            setHintTextColor(scheme.onSurfaceVariant)
            M3Theme.applyType(this, 15f, bold = false, color = scheme.onSurface)
            background = null
            setPadding(dp(14), dp(10), dp(14), dp(10))
            maxLines = 2
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        fieldRow.addView(edit)
        content.addView(fieldRow)

        val handle = createM3Dialog(
            title = title,
            subtitle = subtitle,
            content = content,
            neutralText = neutralText,
            onNeutral = { dlg ->
                onSave("")
                dlg.dismiss()
            },
            confirmText = "Salvar"
        ) { dlg ->
            onSave(edit.text?.toString()?.trim().orEmpty())
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    private fun resolveMediaPackageDisplay(pkg: String): String {
        if (pkg.isBlank()) return "Automático (Spotify, YT Music, Deezer...)"
        return try {
            val info = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(info)?.toString()?.trim().orEmpty().ifBlank { pkg }
        } catch (_: Exception) {
            pkg
        }
    }

    private fun openPreferredMediaDialog() {
        val knownPlayers = listOf(
            "" to "Automático (sessão ativa / padrão)",
            "com.spotify.music" to "Spotify",
            "com.google.android.apps.youtube.music" to "YouTube Music",
            "deezer.android.app" to "Deezer",
            "com.amazon.mp3" to "Amazon Music",
            "com.sec.android.app.music" to "Samsung Music",
            "com.apple.android.music" to "Apple Music",
            "com.soundcloud.android" to "SoundCloud"
        )
        var selectedPkg = preferences.getPreferredMediaPackage()

        val listCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val rowBadges = mutableListOf<Pair<String, Pair<LinearLayout, ImageView>>>()

        knownPlayers.forEachIndexed { idx, (pkg, label) ->
            if (idx > 0) {
                listCol.addView(View(this).apply {
                    setBackgroundColor(scheme.outlineVariant)
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
                })
            }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(48)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                isClickable = true
                isFocusable = true
            }
            val tv = TextView(this).apply {
                text = label
                M3Theme.applyType(this, 14f, bold = true, color = scheme.onSurface)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            }
            row.addView(tv)
            val check = M3Theme.makeTintedIcon(this, R.drawable.ic_check, 18, scheme.primary)
            row.addView(check)
            rowBadges.add(pkg to (row to check))
            row.setOnClickListener {
                selectedPkg = pkg
                for ((p, pair) in rowBadges) {
                    val isSel = p == selectedPkg
                    pair.first.background = M3Theme.interactiveSurface(
                        context = this,
                        bgColor = if (isSel) scheme.secondaryContainer else Color.TRANSPARENT,
                        radiusPx = dp(10).toFloat(),
                        rippleColor = scheme.rippleOnSurface,
                        focusStrokeColor = scheme.primary
                    )
                    pair.second.visibility = if (isSel) View.VISIBLE else View.INVISIBLE
                }
            }
            listCol.addView(row)
        }

        for ((p, pair) in rowBadges) {
            val isSel = p == selectedPkg
            pair.first.background = M3Theme.interactiveSurface(
                context = this,
                bgColor = if (isSel) scheme.secondaryContainer else Color.TRANSPARENT,
                radiusPx = dp(10).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            pair.second.visibility = if (isSel) View.VISIBLE else View.INVISIBLE
        }

        val handle = createM3Dialog(
            title = "Player padrão de música",
            subtitle = "Aplicativo aberto ao acionar \"Abrir player\" pelo guidão quando nenhuma sessão estiver ativa.",
            content = listCol,
            confirmText = "Salvar"
        ) { dlg ->
            preferences.setPreferredMediaPackage(selectedPkg)
            refreshDiagnosticsUi()
            toast("Player padrão atualizado")
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    private fun createRecommendedRow(
        title: String,
        iconRes: Int,
        iconTint: Int,
        onClick: () -> Unit
    ): Triple<LinearLayout, TextView, ImageView> {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(60)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        val icon = M3Theme.makeTintedIcon(this, iconRes, 22, iconTint)
        (icon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(14), 0)
        row.addView(icon)

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        val titleTv = TextView(this).apply {
            text = title
            M3Theme.applyType(this, 15f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        textCol.addView(titleTv)

        val statusTv = TextView(this).apply {
            text = "Verificando..."
            M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        textCol.addView(statusTv)
        row.addView(textCol)

        val trailingIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_chevron_right, 18, scheme.onSurfaceVariant)
        row.addView(trailingIcon)
        return Triple(row, statusTv, trailingIcon)
    }

    // =========================================================================
    // DIÁLOGOS MATERIAL 3 (SELETOR DE APPS & RENOMEAR MOTO NO DISPOSITIVO)
    // =========================================================================
    private data class M3DialogHandle(
        val dialog: Dialog,
        val subtitleView: TextView?
    )

    private fun createM3Dialog(
        title: String,
        subtitle: String? = null,
        content: View,
        neutralText: String? = null,
        onNeutral: ((Dialog) -> Unit)? = null,
        cancelText: String = "Cancelar",
        confirmText: String = "Salvar",
        onConfirm: (Dialog) -> Unit
    ): M3DialogHandle {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val widthPx = minOf(resources.displayMetrics.widthPixels - dp(32), dp(520))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(20))
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(M3Shape.EXTRA_LARGE_DP).toFloat()
            )
            elevation = dp(6).toFloat()
            clipToOutline = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                isForceDarkAllowed = false
            }
            layoutParams = FrameLayout.LayoutParams(widthPx, FrameLayout.LayoutParams.WRAP_CONTENT)
        }

        val titleTv = TextView(this).apply {
            text = title
            M3Theme.applyType(this, 20f, bold = true, color = scheme.onSurface)
        }
        M3Theme.markAccessibilityHeading(titleTv)
        card.addView(titleTv)

        var subtitleTv: TextView? = null
        if (subtitle != null) {
            subtitleTv = TextView(this).apply {
                text = subtitle
                M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
                setLineSpacing(0f, 1.25f)
                setPadding(0, dp(4), 0, 0)
            }
            card.addView(subtitleTv)
        }

        val maxContentHeight = (resources.displayMetrics.heightPixels * 0.58f).toInt()
        val contentWrapper = object : FrameLayout(this) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val mode = View.MeasureSpec.getMode(heightMeasureSpec)
                val size = View.MeasureSpec.getSize(heightMeasureSpec)
                val cappedSpec = if (mode == View.MeasureSpec.UNSPECIFIED || size > maxContentHeight) {
                    View.MeasureSpec.makeMeasureSpec(maxContentHeight, View.MeasureSpec.AT_MOST)
                } else {
                    heightMeasureSpec
                }
                super.onMeasure(widthMeasureSpec, cappedSpec)
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(16), 0, dp(16)) }
        }
        contentWrapper.addView(content)
        card.addView(contentWrapper)

        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        if (neutralText != null && onNeutral != null) {
            val neutralBtn = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                minimumHeight = dp(48)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                background = M3Theme.interactiveSurface(
                    context = this@MainActivity,
                    bgColor = Color.TRANSPARENT,
                    radiusPx = dp(999).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary
                )
                isClickable = true
                isFocusable = true
                setOnClickListener { onNeutral(dialog) }
            }
            neutralBtn.addView(TextView(this).apply {
                text = neutralText
                M3Theme.applyType(this, 13f, bold = true, color = scheme.error)
                maxLines = 1
            })
            actionsRow.addView(neutralBtn)

            actionsRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, 0, 1.0f)
            })
        }

        val cancelBtn = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(48)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(999).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, dp(8), 0) }
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
        }
        cancelBtn.addView(TextView(this).apply {
            text = cancelText
            M3Theme.applyType(this, 14f, bold = true, color = scheme.primary)
            maxLines = 1
        })
        actionsRow.addView(cancelBtn)

        val confirmBtn = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(48)
            setPadding(dp(20), dp(10), dp(20), dp(10))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.primary,
                radiusPx = dp(999).toFloat(),
                rippleColor = scheme.rippleOnPrimary,
                focusStrokeColor = scheme.primaryContainer
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { onConfirm(dialog) }
        }
        confirmBtn.addView(TextView(this).apply {
            text = confirmText
            M3Theme.applyType(this, 14f, bold = true, color = scheme.onPrimary)
            maxLines = 1
        })
        actionsRow.addView(confirmBtn)
        card.addView(actionsRow)

        dialog.setContentView(card)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.50f)
            setLayout(widthPx, WindowManager.LayoutParams.WRAP_CONTENT)
        }

        return M3DialogHandle(dialog, subtitleTv)
    }

    private fun openRenameDeviceDialog(address: String, originalBleName: String) {
        val currentCustom = preferences.getCustomDeviceName(address)
        val initialText = currentCustom ?: originalBleName

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val fieldRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            background = M3Theme.textFieldSurface(this@MainActivity, scheme, dp(12).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }

        val edit = EditText(this).apply {
            setText(initialText)
            setSelection(initialText.length)
            hint = "Nome exibido no aplicativo"
            setTextColor(scheme.onSurface)
            setHintTextColor(scheme.onSurfaceVariant)
            M3Theme.applyType(this, 15f, bold = false, color = scheme.onSurface)
            background = null
            setPadding(dp(14), dp(10), dp(4), dp(10))
            maxLines = 1
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        fieldRow.addView(edit)

        val clearBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Limpar nome"
            visibility = if (initialText.isNotEmpty()) View.VISIBLE else View.GONE
            setOnClickListener {
                edit.setText("")
                edit.requestFocus()
            }
        }
        val clearIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_close, 18, scheme.onSurfaceVariant)
        clearIcon.layoutParams = FrameLayout.LayoutParams(dp(18), dp(18)).apply { gravity = Gravity.CENTER }
        clearBtn.addView(clearIcon)
        fieldRow.addView(clearBtn)

        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                clearBtn.visibility = if (!s.isNullOrEmpty()) View.VISIBLE else View.GONE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        content.addView(fieldRow)

        content.addView(TextView(this).apply {
            text = "Código do aparelho: $address"
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
        })

        val handle = createM3Dialog(
            title = "Alterar nome da moto",
            subtitle = "Define o nome exibido para esta moto dentro do aplicativo ($originalBleName).",
            content = content,
            neutralText = if (currentCustom != null) "Restaurar" else null,
            onNeutral = if (currentCustom != null) { dlg: Dialog ->
                preferences.setCustomDeviceName(address, "")
                bleManager.refreshDisplayNames()
                refreshPinnedBikeUi()
                refreshDeviceListUi()
                refreshMaintenanceUi(maintenanceManager.getSnapshot())
                toast("Nome original restaurado ($originalBleName)")
                dlg.dismiss()
            } else null,
            confirmText = "Salvar"
        ) { dlg ->
            val typed = edit.text?.toString()?.trim().orEmpty()
            preferences.setCustomDeviceName(address, typed)
            bleManager.refreshDisplayNames()
            refreshPinnedBikeUi()
            refreshDeviceListUi()
            refreshMaintenanceUi(maintenanceManager.getSnapshot())
            val shown = preferences.getDisplayName(address, originalBleName)
            toast("Nome salvo: $shown")
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    private data class InstalledAppEntry(
        val packageName: String,
        val label: String,
        val icon: Drawable?
    )

    private fun openInstalledAppsSelectorDialog() {
        val currentSelection = preferences.getSelectedNotificationPackages().toMutableSet()

        val dialogContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Campo de busca Outlined M3 com ícone leading e botão limpar
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
            background = M3Theme.textFieldSurface(this@MainActivity, scheme, dp(14).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        val searchIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_search, 18, scheme.onSurfaceVariant)
        (searchIcon.layoutParams as LinearLayout.LayoutParams).setMargins(dp(14), 0, dp(8), 0)
        searchRow.addView(searchIcon)

        val searchBox = EditText(this).apply {
            hint = "Buscar aplicativo..."
            setTextColor(scheme.onSurface)
            setHintTextColor(scheme.onSurfaceVariant)
            M3Theme.applyType(this, 15f, bold = false, color = scheme.onSurface)
            background = null
            setPadding(0, dp(10), dp(4), dp(10))
            maxLines = 1
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        searchRow.addView(searchBox)

        val clearSearchBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Limpar busca"
            visibility = View.GONE
            setOnClickListener {
                searchBox.setText("")
                searchBox.requestFocus()
            }
        }
        val clearSearchIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_close, 16, scheme.onSurfaceVariant)
        clearSearchIcon.layoutParams = FrameLayout.LayoutParams(dp(16), dp(16)).apply { gravity = Gravity.CENTER }
        clearSearchBtn.addView(clearSearchIcon)
        searchRow.addView(clearSearchBtn)
        dialogContent.addView(searchRow)

        // Chips compactos M3 (altura visual 34dp dentro de alvo de toque 48dp)
        val presetScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        val presetRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        presetScroll.addView(presetRow)
        dialogContent.addView(presetScroll)

        val listShell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerLow,
                radiusPx = dp(14).toFloat(),
                strokeColor = M3Theme.withAlpha(scheme.outlineVariant, 0x77),
                strokeWidthPx = dp(1)
            )
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val adaptiveListHeight = (resources.displayMetrics.heightPixels * 0.46f).toInt().coerceIn(dp(260), dp(420))
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = true
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(dp(24))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                adaptiveListHeight
            )
        }
        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(4))
        }
        val loadingWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(40), dp(16), dp(40))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        loadingWrap.addView(M3ExpressiveLoadingIndicator(this, scheme, sizeDp = 48, contained = true).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                setMargins(0, 0, 0, dp(14))
            }
        })
        loadingWrap.addView(TextView(this).apply {
            text = "Carregando aplicativos instalados..."
            gravity = Gravity.CENTER
            M3Theme.applyType(this, 14f, bold = false, color = scheme.onSurfaceVariant)
        })
        listContainer.addView(loadingWrap)
        scroll.addView(listContainer)
        listShell.addView(scroll)
        dialogContent.addView(listShell)

        var subtitleRef: TextView? = null
        val formatSelectedCount = { count: Int ->
            when (count) {
                0 -> "Nenhum app selecionado"
                1 -> "1 app selecionado para o painel"
                else -> "$count apps selecionados para o painel"
            }
        }
        val updateSubtitleCount = {
            subtitleRef?.text = formatSelectedCount(currentSelection.size)
        }

        val handle = createM3Dialog(
            title = "Selecionar apps para notificação",
            subtitle = formatSelectedCount(currentSelection.size),
            content = dialogContent,
            confirmText = "Salvar"
        ) { dlg ->
            preferences.setSelectedNotificationPackages(currentSelection)
            refreshSelectedAppsSummary()
            val savedText = when (currentSelection.size) {
                0 -> "Nenhum app selecionado"
                1 -> "1 app salvo"
                else -> "${currentSelection.size} apps salvos"
            }
            toast(savedText)
            dlg.dismiss()
        }
        subtitleRef = handle.subtitleView

        var allApps: List<InstalledAppEntry> = emptyList()

        val createM3CheckboxVisual = { checked: Boolean ->
            val box = FrameLayout(this).apply {
                layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
            }
            val checkIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_check, 14, scheme.onPrimary)
            checkIcon.layoutParams = FrameLayout.LayoutParams(dp(14), dp(14)).apply { gravity = Gravity.CENTER }
            box.addView(checkIcon)

            val applyState: (Boolean) -> Unit = { isChecked ->
                box.background = if (isChecked) {
                    M3Theme.roundedSurface(scheme.primary, dp(4).toFloat())
                } else {
                    M3Theme.roundedSurface(
                        bgColor = Color.TRANSPARENT,
                        radiusPx = dp(4).toFloat(),
                        strokeColor = scheme.onSurfaceVariant,
                        strokeWidthPx = dp(2)
                    )
                }
                checkIcon.visibility = if (isChecked) View.VISIBLE else View.GONE
            }
            applyState(checked)
            Pair(box, applyState)
        }

        val renderApps: (String) -> Unit = { query ->
            listContainer.removeAllViews()
            val q = query.trim().lowercase(Locale.getDefault())
            val filtered = allApps.filter {
                q.isEmpty() || it.label.lowercase(Locale.getDefault()).contains(q) ||
                    it.packageName.lowercase(Locale.getDefault()).contains(q)
            }.sortedWith(
                compareByDescending<InstalledAppEntry> { currentSelection.contains(it.packageName) }
                    .thenBy { it.label.lowercase(Locale.getDefault()) }
            )

            if (filtered.isEmpty()) {
                val emptyTv = TextView(this).apply {
                    text = "Nenhum aplicativo encontrado."
                    M3Theme.applyType(this, 14f, bold = false, color = scheme.onSurfaceVariant)
                    setPadding(dp(4), dp(16), dp(4), dp(16))
                }
                listContainer.addView(emptyTv)
            } else {
                filtered.forEachIndexed { index, entry ->
                    if (index > 0) {
                        listContainer.addView(View(this).apply {
                            setBackgroundColor(M3Theme.withAlpha(scheme.outlineVariant, 0x55))
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(1)
                            ).apply { setMargins(dp(56), 0, dp(12), 0) }
                        })
                    }

                    var isSelected = currentSelection.contains(entry.packageName)

                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        minimumHeight = dp(56)
                        setPadding(dp(12), dp(8), dp(6), dp(8))
                        background = M3Theme.interactiveSurface(
                            context = this@MainActivity,
                            bgColor = Color.TRANSPARENT,
                            radiusPx = dp(12).toFloat(),
                            rippleColor = scheme.rippleOnSurface,
                            focusStrokeColor = scheme.primary
                        )
                        isClickable = true
                        isFocusable = true
                    }

                    val iconView = ImageView(this).apply {
                        if (entry.icon != null) setImageDrawable(entry.icon)
                        else setImageResource(R.drawable.ic_apps)
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                        layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                            setMargins(0, 0, dp(12), 0)
                        }
                    }
                    row.addView(iconView)

                    val col = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                            setMargins(0, 0, dp(8), 0)
                        }
                    }
                    col.addView(TextView(this).apply {
                        text = entry.label
                        M3Theme.applyType(this, 14f, bold = true, color = scheme.onSurface)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    })
                    col.addView(TextView(this).apply {
                        text = entry.packageName
                        M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    })
                    row.addView(col)

                    val (checkboxBox, applyCheckState) = createM3CheckboxVisual(isSelected)
                    val checkTouchWrapper = FrameLayout(this).apply {
                        layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
                    }
                    checkTouchWrapper.addView(checkboxBox)
                    row.addView(checkTouchWrapper)

                    val updateRowAccessibility = {
                        row.contentDescription = "${entry.label}, ${if (isSelected) "selecionado" else "não selecionado"}"
                    }
                    updateRowAccessibility()

                    row.setOnClickListener {
                        isSelected = !isSelected
                        if (isSelected) currentSelection.add(entry.packageName)
                        else currentSelection.remove(entry.packageName)
                        applyCheckState(isSelected)
                        updateRowAccessibility()
                        updateSubtitleCount()
                    }
                    listContainer.addView(row)
                }
            }
        }

        val addPresetChip = { title: String, iconRes: Int, emphasized: Boolean, onClick: () -> Unit ->
            val touchWrapper = FrameLayout(this).apply {
                minimumHeight = dp(48)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(48)
                ).apply { setMargins(0, 0, dp(8), 0) }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    onClick()
                    updateSubtitleCount()
                    renderApps(searchBox.text?.toString() ?: "")
                }
            }
            val pill = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(34)
                setPadding(dp(12), dp(6), dp(14), dp(6))
                background = M3Theme.interactiveSurface(
                    context = this@MainActivity,
                    bgColor = if (emphasized) scheme.secondaryContainer else scheme.surfaceContainer,
                    radiusPx = dp(M3Shape.SMALL_DP).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary,
                    normalStrokeColor = if (emphasized) 0 else scheme.outlineVariant,
                    normalStrokeWidthPx = if (emphasized) 0 else dp(1)
                )
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER_VERTICAL }
            }
            val chipTint = if (emphasized) scheme.onSecondaryContainer else scheme.onSurfaceVariant
            val chipIcon = M3Theme.makeTintedIcon(this, iconRes, 16, chipTint)
            (chipIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(6), 0)
            pill.addView(chipIcon)
            pill.addView(TextView(this).apply {
                text = title
                M3Theme.applyType(
                    this,
                    13f,
                    bold = true,
                    color = if (emphasized) scheme.onSecondaryContainer else scheme.onSurface
                )
                maxLines = 1
            })
            touchWrapper.addView(pill)
            presetRow.addView(touchWrapper)
        }

        addPresetChip("Apps de mensagem", R.drawable.ic_chat_message, true) {
            currentSelection.addAll(AppPreferences.DEFAULT_NOTIFICATION_PACKAGES)
        }
        addPresetChip("Desmarcar todos", R.drawable.ic_close, false) {
            currentSelection.clear()
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val str = s?.toString() ?: ""
                clearSearchBtn.visibility = if (str.isNotEmpty()) View.VISIBLE else View.GONE
                if (allApps.isNotEmpty()) {
                    renderApps(str)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        handle.dialog.show()

        Thread {
            val loaded = loadInstalledLauncherApps()
            runOnUiThread {
                allApps = loaded
                renderApps(searchBox.text?.toString() ?: "")
            }
        }.start()
    }

    /*
    // =========================================================================
    // [FUTURAS MELHORIAS: MAPA LIVRE ALTERNATIVO (OSM / LEAFLET / OSRM)]
    // Mantido comentado a pedido para futuras melhorias e implementações.
    // =========================================================================

    private fun resolveOsmManeuver(modifierOrType: String, counterClockwise: Boolean): Byte {
        val m = modifierOrType.lowercase(Locale.US).trim()
        return when {
            m.contains("sharp right") -> BajajProtocol.ARROW_SHARP_RIGHT_SOLID
            m.contains("slight right") -> BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID
            m.contains("right") -> BajajProtocol.ARROW_RIGHT_SOLID
            m.contains("sharp left") -> BajajProtocol.ARROW_SHARP_LEFT_SOLID
            m.contains("slight left") -> BajajProtocol.ARROW_SLIGHT_LEFT_SOLID
            m.contains("left") -> BajajProtocol.ARROW_LEFT_SOLID
            m.contains("uturn") || m.contains("u-turn") -> BajajProtocol.ARROW_UTURN_LEFT_SOLID
            m.contains("roundabout") || m.contains("rotary") -> {
                if (counterClockwise) BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID
                else BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID
            }
            m.contains("fork") -> BajajProtocol.ARROW_FORK_RIGHT_SOLID
            m.contains("merge") -> BajajProtocol.ARROW_MERGE
            m.contains("ramp") -> BajajProtocol.ARROW_RAMP_RIGHT_SOLID
            m.contains("arrive") || m.contains("destination") -> BajajProtocol.ARROW_DESTINATION_SOLID
            else -> BajajProtocol.ARROW_STRAIGHT_SOLID
        }
    }

    private fun maneuverCodeToDrawableRes(code: Byte): Int = when (code) {
        BajajProtocol.ARROW_LEFT_SOLID -> R.drawable.ic_arrow_left
        BajajProtocol.ARROW_RIGHT_SOLID -> R.drawable.ic_arrow_right
        BajajProtocol.ARROW_SLIGHT_LEFT_SOLID -> R.drawable.ic_arrow_slight_left
        BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID -> R.drawable.ic_arrow_slight_right
        BajajProtocol.ARROW_SHARP_LEFT_SOLID -> R.drawable.ic_arrow_sharp_left
        BajajProtocol.ARROW_SHARP_RIGHT_SOLID -> R.drawable.ic_arrow_sharp_right
        BajajProtocol.ARROW_UTURN_LEFT_SOLID, BajajProtocol.ARROW_UTURN_RIGHT_SOLID -> R.drawable.ic_arrow_uturn
        BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID, BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID -> R.drawable.ic_arrow_roundabout
        BajajProtocol.ARROW_FORK_LEFT_SOLID -> R.drawable.ic_arrow_fork_left
        BajajProtocol.ARROW_FORK_RIGHT_SOLID -> R.drawable.ic_arrow_fork_right
        BajajProtocol.ARROW_RAMP_LEFT_SOLID -> R.drawable.ic_arrow_ramp_left
        BajajProtocol.ARROW_RAMP_RIGHT_SOLID -> R.drawable.ic_arrow_ramp_right
        BajajProtocol.ARROW_MERGE -> R.drawable.ic_arrow_merge
        BajajProtocol.ARROW_DESTINATION_SOLID -> R.drawable.ic_flag_destination
        else -> R.drawable.ic_arrow_straight
    }

    private inner class OsmMapJsBridge(
        private val onRouteReady: (Int, Int, Int, String, String, Int) -> Unit,
        private val onRouteReset: () -> Unit
    ) {
        @JavascriptInterface
        fun onRouteCalculated(totalM: Int, durationSec: Int, stepDist: Int, modifier: String, street: String, exit: Int) {
            runOnUiThread {
                onRouteReady(totalM, durationSec, stepDist, modifier, street, exit)
            }
        }

        @JavascriptInterface
        fun onRouteCleared() {
            runOnUiThread {
                onRouteReset()
            }
        }

        @JavascriptInterface
        fun showToast(msg: String) {
            runOnUiThread { toast(msg) }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openFreeCommercialMapDialog() {
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val rootLayout = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }

        // --- LAYER 0: MAP VIEW (FULLSCREEN) ---
        val webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor("#121212"))
        }
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
            setUserAgentString("Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")
        }
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        rootLayout.addView(webView)

        // Navigation state
        var cachedStepDist = 0
        var cachedArrowCode: Byte = BajajProtocol.ARROW_STRAIGHT_SOLID
        var cachedStreet = ""
        var cachedTotalDist = 0
        var cachedEtaSec = -1
        var cachedExit = 0
        var isNavActive = false

        // --- LAYER 1: TOP FLOATING BAR (Search + Chips) ---
        val topFloatingContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP
                val statusBarInset = dp(48)
                setMargins(dp(16), statusBarInset, dp(16), 0)
            }
        }

        val searchPill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(dp(8), dp(4), dp(8), dp(4))
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(26).toFloat()
            )
            elevation = dp(6).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val backBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(20).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Fechar mapa"
            setOnClickListener { dialog.dismiss() }
        }
        val backIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_close, 20, scheme.onSurface)
        backIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        backBtn.addView(backIcon)
        searchPill.addView(backBtn)

        val searchInput = EditText(this).apply {
            hint = "Para onde vamos? (ex: Posto, rua...)"
            setTextColor(scheme.onSurface)
            setHintTextColor(scheme.onSurfaceVariant)
            background = null
            M3Theme.applyType(this, 15f, bold = false, color = scheme.onSurface)
            setPadding(dp(10), dp(8), dp(6), dp(8))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        searchPill.addView(searchInput)

        val clearInputBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(18).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            visibility = View.GONE
            contentDescription = "Limpar busca"
            setOnClickListener {
                searchInput.setText("")
                visibility = View.GONE
            }
        }
        val clearIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_close, 16, scheme.outline)
        clearIcon.layoutParams = FrameLayout.LayoutParams(dp(16), dp(16)).apply { gravity = Gravity.CENTER }
        clearInputBtn.addView(clearIcon)
        searchPill.addView(clearInputBtn)

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                clearInputBtn.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val searchBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.primary,
                radiusPx = dp(20).toFloat(),
                rippleColor = scheme.rippleOnPrimary,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Buscar destino"
        }
        val searchIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_search, 18, scheme.onPrimary)
        searchIcon.layoutParams = FrameLayout.LayoutParams(dp(18), dp(18)).apply { gravity = Gravity.CENTER }
        searchBtn.addView(searchIcon)
        searchPill.addView(searchBtn)
        topFloatingContainer.addView(searchPill)

        // Chips row
        val chipsScroll = HorizontalScrollView(this).apply {
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(8), 0, 0) }
        }
        val chipsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val addMapChip = { label: String, query: String ->
            val chip = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(8), dp(14), dp(8))
                background = M3Theme.interactiveSurface(
                    context = this@MainActivity,
                    bgColor = scheme.surfaceContainerHigh,
                    radiusPx = dp(999).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary
                )
                elevation = dp(3).toFloat()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                isClickable = true
                isFocusable = true
            }
            chip.addView(TextView(this).apply {
                text = label
                M3Theme.applyType(this, 13f, bold = true, color = scheme.onSurface)
                maxLines = 1
            })
            chip.setOnClickListener {
                searchInput.setText(query)
                searchBtn.performClick()
            }
            chipsRow.addView(chip)
        }
        addMapChip("⛽ Posto", "Posto de combustível")
        addMapChip("🔧 Oficina", "Oficina moto")
        addMapChip("🍽️ Restaurante", "Restaurante")
        addMapChip("🏪 Farmácia", "Farmácia")
        addMapChip("🅿️ Estacionamento", "Estacionamento")

        val addActionChip = { label: String, onClick: () -> Unit ->
            val chip = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(8), dp(14), dp(8))
                background = M3Theme.interactiveSurface(
                    context = this@MainActivity,
                    bgColor = scheme.surfaceContainerHigh,
                    radiusPx = dp(999).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary
                )
                elevation = dp(3).toFloat()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(8), 0) }
                isClickable = true
                isFocusable = true
                setOnClickListener { onClick() }
            }
            chip.addView(TextView(this).apply {
                text = label
                M3Theme.applyType(this, 13f, bold = true, color = scheme.primary)
                maxLines = 1
            })
            chipsRow.addView(chip)
        }
        addActionChip("🛰️ Satélite") {
            webView.evaluateJavascript("switchLayer('satellite');", null)
        }
        addActionChip("🗺️ Google") {
            webView.evaluateJavascript("switchLayer('google');", null)
        }
        addActionChip("🌍 Esri") {
            webView.evaluateJavascript("switchLayer('esri');", null)
        }
        chipsScroll.addView(chipsRow)
        topFloatingContainer.addView(chipsScroll)
        rootLayout.addView(topFloatingContainer)

        // --- LAYER 2: FLOATING GPS RECENTER FAB ---
        val recenterFab = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(48), dp(48)).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, dp(16), dp(190))
            }
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            elevation = dp(6).toFloat()
            isClickable = true
            isFocusable = true
            contentDescription = "Recentralizar minha posição"
            setOnClickListener {
                webView.evaluateJavascript("recenterMap();", null)
            }
        }
        val recenterIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 22, scheme.primary)
        recenterIcon.layoutParams = FrameLayout.LayoutParams(dp(22), dp(22)).apply { gravity = Gravity.CENTER }
        recenterFab.addView(recenterIcon)
        rootLayout.addView(recenterFab)

        // --- LAYER 3: BOTTOM FLOATING NAVIGATION CARD ---
        val bottomNavCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(20).toFloat()
            )
            elevation = dp(8).toFloat()
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                setMargins(dp(16), 0, dp(16), dp(20))
            }
        }

        // Idle state inside bottom card
        val idleLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val idleIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 20, scheme.primary)
        (idleIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(10), 0)
        idleLayout.addView(idleIcon)

        val idleText = TextView(this).apply {
            text = "Toque no mapa ou use a busca para traçar sua rota"
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        idleLayout.addView(idleText)
        bottomNavCard.addView(idleLayout)

        // Active route state inside bottom card
        val activeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val maneuverHeaderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(12)) }
        }

        val maneuverIconContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
            background = M3Theme.roundedSurface(scheme.primaryContainer, dp(14).toFloat())
        }
        val maneuverIconView = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(26), dp(26)).apply { gravity = Gravity.CENTER }
            setImageResource(R.drawable.ic_arrow_straight)
            setColorFilter(scheme.onPrimaryContainer, PorterDuff.Mode.SRC_IN)
        }
        maneuverIconContainer.addView(maneuverIconView)
        maneuverHeaderRow.addView(maneuverIconContainer)

        val maneuverInfoCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(dp(12), 0, 0, 0)
            }
        }
        val stepTitleTv = TextView(this).apply {
            text = "Próxima manobra"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val tripSummaryTv = TextView(this).apply {
            text = "Calculando rota..."
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            maxLines = 1
        }
        maneuverInfoCol.addView(stepTitleTv)
        maneuverInfoCol.addView(tripSummaryTv)
        maneuverHeaderRow.addView(maneuverInfoCol)
        activeLayout.addView(maneuverHeaderRow)

        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        var btnStartNav: LinearLayout? = null
        btnStartNav = createM3Button(
            btnText = "Navegar no Painel",
            iconRes = R.drawable.ic_two_wheeler,
            bgColor = scheme.primary,
            contentColor = scheme.onPrimary,
            rippleColor = scheme.rippleOnPrimary,
            bottomMarginDp = 0
        ) {
            if (cachedTotalDist <= 0) {
                toast("Selecione um destino no mapa primeiro")
                return@createM3Button
            }
            isNavActive = true
            webView.evaluateJavascript("setNavigating(true);", null)
            bleManager.sendNavigation(
                distanceMeters = cachedStepDist,
                maneuverCode = cachedArrowCode,
                text = cachedStreet.ifBlank { "OpenStreetMap" },
                totalDistanceMeters = cachedTotalDist,
                roundaboutExit = cachedExit,
                etaSeconds = cachedEtaSec,
                sourceLabel = "OpenStreetMap"
            )
            toast("Navegação transmitida para o painel Bajaj!")
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(0, 0, dp(4), 0)
            }
        }

        val btnStopNav = createM3Button(
            btnText = "Encerrar",
            iconRes = R.drawable.ic_close,
            bgColor = Color.TRANSPARENT,
            contentColor = scheme.error,
            rippleColor = scheme.rippleOnSurface,
            strokeColor = scheme.outline,
            bottomMarginDp = 0
        ) {
            isNavActive = false
            bleManager.stopNavigation()
            webView.evaluateJavascript("clearRoute();", null)
            activeLayout.visibility = View.GONE
            idleLayout.visibility = View.VISIBLE
            toast("Navegação encerrada")
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0.75f).apply {
                setMargins(dp(4), 0, 0, 0)
            }
        }

        actionsRow.addView(btnStartNav)
        actionsRow.addView(btnStopNav)
        activeLayout.addView(actionsRow)
        bottomNavCard.addView(activeLayout)
        rootLayout.addView(bottomNavCard)

        // Setup JS Bridge
        val jsBridge = OsmMapJsBridge(
            onRouteReady = { totalM, durationSec, stepDist, modifier, street, exit ->
                val distStr = if (totalM >= 1000) String.format(Locale.US, "%.1f km", totalM / 1000.0) else "$totalM m"
                val min = (durationSec + 59) / 60
                val streetLabel = if (street.isNotBlank()) street else "Próxima via"
                val stepDistStr = if (stepDist >= 1000) String.format(Locale.US, "%.1f km", stepDist / 1000.0) else "$stepDist m"

                stepTitleTv.text = "Em $stepDistStr: $streetLabel"
                tripSummaryTv.text = "$distStr ($min min restantes)"

                val arrowCode = resolveOsmManeuver(modifier, preferences.isRoundaboutCounterClockwise())
                val clusterArrow = if (stepDist > 3000 && arrowCode != BajajProtocol.ARROW_DESTINATION_SOLID) {
                    BajajProtocol.ARROW_STRAIGHT_SOLID
                } else {
                    arrowCode
                }

                maneuverIconView.setImageResource(maneuverCodeToDrawableRes(clusterArrow))

                cachedStepDist = stepDist
                cachedArrowCode = clusterArrow
                cachedStreet = streetLabel
                cachedTotalDist = totalM
                cachedEtaSec = durationSec
                cachedExit = if (exit > 0) GoogleMapsNotificationParser.mapOrdinalExitToClusterSpoke(exit) else 0

                idleLayout.visibility = View.GONE
                activeLayout.visibility = View.VISIBLE

                if (isNavActive) {
                    bleManager.sendNavigation(
                        distanceMeters = cachedStepDist,
                        maneuverCode = cachedArrowCode,
                        text = cachedStreet,
                        totalDistanceMeters = cachedTotalDist,
                        roundaboutExit = cachedExit,
                        etaSeconds = cachedEtaSec,
                        sourceLabel = "OpenStreetMap"
                    )
                }
            },
            onRouteReset = {
                cachedTotalDist = 0
                cachedStepDist = 0
                isNavActive = false
                activeLayout.visibility = View.GONE
                idleLayout.visibility = View.VISIBLE
            }
        )
        webView.addJavascriptInterface(jsBridge, "AndroidNav")

        // Search action
        val triggerSearch = {
            val q = searchInput.text.toString().trim()
            if (q.isNotEmpty()) {
                val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(searchInput.windowToken, 0)
                val escaped = q.replace("'", "\\'")
                webView.evaluateJavascript("searchAddress('$escaped');", null)
            }
        }
        searchBtn.setOnClickListener { triggerSearch() }
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch()
                true
            } else false
        }

        // Location acquisition
        val lm = getSystemService(LOCATION_SERVICE) as? LocationManager
        val mmLoc = try {
            maintenanceManager.getLastLocation()
        } catch (_: Exception) {
            null
        }
        val lastFix = mmLoc ?: try {
            lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
        } catch (_: SecurityException) {
            null
        }

        val hasInitFix = (lastFix != null)
        val initLat = lastFix?.latitude ?: -14.2350
        val initLng = lastFix?.longitude ?: -51.9253

        val htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
              <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
              <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
              <style>
                body, html, #map { margin: 0; padding: 0; height: 100%; width: 100%; background: #121212; font-family: sans-serif; }
                .leaflet-control-attribution { font-size: 9px !important; background: rgba(0,0,0,0.6) !important; color: #AAA !important; border-radius: 4px; }
                .leaflet-control-attribution a { color: #80D8FF !important; }
                .leaflet-popup-content-wrapper { border-radius: 14px; background: #212121; color: #FFF; box-shadow: 0 4px 16px rgba(0,0,0,0.5); }
                .leaflet-popup-tip { background: #212121; }
                .leaflet-popup-content { margin: 10px 14px; font-size: 13px; line-height: 1.4; }
                .user-puck {
                  position: relative;
                  width: 18px; height: 18px;
                  background: #00E5FF;
                  border: 3px solid #FFFFFF;
                  border-radius: 50%;
                  box-shadow: 0 0 10px rgba(0, 229, 255, 0.8), 0 2px 6px rgba(0,0,0,0.5);
                }
                .user-ring {
                  position: absolute;
                  top: -7px; left: -7px;
                  width: 32px; height: 32px;
                  border-radius: 50%;
                  background: rgba(0, 229, 255, 0.25);
                  animation: pulse 2s infinite ease-out;
                }
                @keyframes pulse {
                  0% { transform: scale(0.5); opacity: 1; }
                  100% { transform: scale(1.6); opacity: 0; }
                }
                .dest-pin-box {
                  width: 24px; height: 24px;
                  background: #FF3D00;
                  border: 2px solid #FFFFFF;
                  border-radius: 50% 50% 50% 0;
                  transform: rotate(-45deg);
                  box-shadow: 0 3px 8px rgba(0,0,0,0.5);
                }
              </style>
            </head>
            <body>
              <div id="map"></div>
              <script>
                var hasGpsLock = $hasInitFix;
                var userLat = hasGpsLock ? $initLat : null;
                var userLng = hasGpsLock ? $initLng : null;
                var destLat = null;
                var destLng = null;
                var isNavigating = false;

                var startViewLat = hasGpsLock ? userLat : -14.2350;
                var startViewLng = hasGpsLock ? userLng : -51.9253;
                var startZoom = hasGpsLock ? 16 : 4;

                var map = L.map('map', { zoomControl: false, attributionControl: false }).setView([startViewLat, startViewLng], startZoom);

                // Google Streets - 100% free, fast, familiar, zero watermarks, zero API keys
                var googleStreets = L.tileLayer('https://{s}.google.com/vt/lyrs=m&x={x}&y={y}&z={z}', {
                  maxZoom: 20,
                  subdomains: ['mt0', 'mt1', 'mt2', 'mt3']
                });

                // Google Satellite + Street labels (Hybrid)
                var googleHybrid = L.tileLayer('https://{s}.google.com/vt/lyrs=y&x={x}&y={y}&z={z}', {
                  maxZoom: 20,
                  subdomains: ['mt0', 'mt1', 'mt2', 'mt3']
                });

                // Esri World Street Map - reliable commercial alternative
                var esriStreets = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', {
                  maxZoom: 19
                });

                var currentBaseLayer = googleStreets;
                currentBaseLayer.addTo(map);

                function switchLayer(type) {
                  if (currentBaseLayer) map.removeLayer(currentBaseLayer);
                  if (type === 'satellite') {
                    currentBaseLayer = googleHybrid;
                  } else if (type === 'esri') {
                    currentBaseLayer = esriStreets;
                  } else {
                    currentBaseLayer = googleStreets;
                  }
                  currentBaseLayer.addTo(map);
                }

                var userIcon = L.divIcon({
                  className: 'user-icon-container',
                  html: '<div class="user-puck"><div class="user-ring"></div></div>',
                  iconSize: [18, 18],
                  iconAnchor: [9, 9]
                });

                var destIcon = L.divIcon({
                  className: 'dest-icon-container',
                  html: '<div class="dest-pin-box"></div>',
                  iconSize: [24, 24],
                  iconAnchor: [12, 24],
                  popupAnchor: [0, -26]
                });

                var userMarker = null;
                if (hasGpsLock) {
                  userMarker = L.marker([userLat, userLng], { icon: userIcon }).addTo(map);
                }

                var destMarker = null;
                var routeBacking = null;
                var routePolyline = null;

                function setUserLocation(lat, lng) {
                  var isFirst = !hasGpsLock;
                  hasGpsLock = true;
                  userLat = lat;
                  userLng = lng;

                  if (!userMarker) {
                    userMarker = L.marker([lat, lng], { icon: userIcon }).addTo(map);
                  } else {
                    userMarker.setLatLng([lat, lng]);
                  }

                  if (isFirst) {
                    map.setView([lat, lng], 16, { animate: true });
                    if (destLat !== null && destLng !== null) {
                      calculateRoute(userLat, userLng, destLat, destLng);
                    }
                  } else if (isNavigating && destLat !== null && destLng !== null) {
                    calculateRoute(userLat, userLng, destLat, destLng);
                  }
                }

                function recenterMap() {
                  if (hasGpsLock && userLat !== null && userLng !== null) {
                    map.setView([userLat, userLng], 16, { animate: true });
                  } else {
                    if (window.AndroidNav) window.AndroidNav.showToast('Aguardando sinal GPS...');
                  }
                }

                function searchAddress(query) {
                  var url = 'https://nominatim.openstreetmap.org/search?format=json&limit=5&q=' + encodeURIComponent(query);
                  if (hasGpsLock && userLat !== null && userLng !== null) {
                    var delta = 0.35;
                    var minLon = userLng - delta;
                    var maxLon = userLng + delta;
                    var minLat = userLat - delta;
                    var maxLat = userLat + delta;
                    url += '&viewbox=' + minLon + ',' + maxLat + ',' + maxLon + ',' + minLat + '&bounded=0';
                  }

                  fetch(url, { headers: { 'Accept-Language': 'pt-BR,pt;q=0.9,en;q=0.8' } })
                    .then(function(r){ return r.json(); })
                    .then(function(data){
                      if (data && data.length > 0) {
                        var best = data[0];
                        var lat = parseFloat(best.lat);
                        var lon = parseFloat(best.lon);
                        var title = best.display_name.split(',')[0];
                        setDestination(lat, lon, title || query);
                      } else {
                        if (window.AndroidNav) window.AndroidNav.showToast('Nenhum local encontrado por perto');
                      }
                    }).catch(function(e){
                      if (window.AndroidNav) window.AndroidNav.showToast('Erro ao buscar local');
                    });
                }

                function setDestination(lat, lng, name) {
                  destLat = lat;
                  destLng = lng;
                  if (destMarker) map.removeLayer(destMarker);
                  destMarker = L.marker([lat, lng], { icon: destIcon }).addTo(map);
                  if (name) destMarker.bindPopup('<b>' + name + '</b>').openPopup();

                  if (hasGpsLock && userLat !== null && userLng !== null) {
                    calculateRoute(userLat, userLng, lat, lng);
                  } else {
                    map.setView([lat, lng], 15, { animate: true });
                    if (window.AndroidNav) window.AndroidNav.showToast('Destino marcado. Aguardando sinal GPS...');
                  }
                }

                map.on('click', function(e) {
                  setDestination(e.latlng.lat, e.latlng.lng, 'Destino selecionado');
                });

                function calculateRoute(lat1, lon1, lat2, lon2) {
                  var url = 'https://router.project-osrm.org/route/v1/driving/' + lon1 + ',' + lat1 + ';' + lon2 + ',' + lat2 + '?overview=full&geometries=geojson&steps=true';
                  fetch(url)
                    .then(function(r){ return r.json(); })
                    .then(function(data){
                      if (data.code === 'Ok' && data.routes && data.routes.length > 0) {
                        var route = data.routes[0];
                        if (routeBacking) map.removeLayer(routeBacking);
                        if (routePolyline) map.removeLayer(routePolyline);

                        var coords = route.geometry.coordinates.map(function(c){ return [c[1], c[0]]; });
                        routeBacking = L.polyline(coords, { color: '#005088', weight: 11, opacity: 0.6, lineJoin: 'round' }).addTo(map);
                        routePolyline = L.polyline(coords, { color: '#00E5FF', weight: 7, opacity: 0.95, lineJoin: 'round' }).addTo(map);

                        if (!isNavigating) {
                          map.fitBounds(routePolyline.getBounds(), { padding: [70, 70] });
                        }

                        var steps = (route.legs && route.legs[0] && route.legs[0].steps) ? route.legs[0].steps : [];
                        var totalM = Math.round(route.distance);
                        var durationSec = Math.round(route.duration);
                        var nextStep = (steps.length > 1) ? steps[1] : (steps[0] || {});
                        var nextDist = Math.round(nextStep.distance || 0);
                        var nextMod = (nextStep.maneuver && nextStep.maneuver.modifier) || (nextStep.maneuver && nextStep.maneuver.type) || 'straight';
                        var nextStreet = nextStep.name || 'Próxima via';
                        var nextExit = (nextStep.maneuver && nextStep.maneuver.exit) || 0;

                        if (window.AndroidNav) {
                          window.AndroidNav.onRouteCalculated(totalM, durationSec, nextDist, nextMod, nextStreet, nextExit);
                        }
                      } else {
                        if (window.AndroidNav) window.AndroidNav.showToast('Não foi possível traçar rota');
                      }
                    }).catch(function(e){
                      if (window.AndroidNav) window.AndroidNav.showToast('Falha ao obter rota OSRM');
                    });
                }

                function setNavigating(navigating) {
                  isNavigating = navigating;
                }

                function clearRoute() {
                  isNavigating = false;
                  if (destMarker) { map.removeLayer(destMarker); destMarker = null; }
                  if (routeBacking) { map.removeLayer(routeBacking); routeBacking = null; }
                  if (routePolyline) { map.removeLayer(routePolyline); routePolyline = null; }
                  destLat = null;
                  destLng = null;
                  if (hasGpsLock && userLat !== null && userLng !== null) {
                    map.setView([userLat, userLng], 16, { animate: true });
                  }
                  if (window.AndroidNav) window.AndroidNav.onRouteCleared();
                }
              </script>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL("https://maps.google.com", htmlContent, "text/html", "UTF-8", null)

        // GPS live listener
        val locListener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                val lat = loc.latitude
                val lon = loc.longitude
                webView.evaluateJavascript("setUserLocation($lat, $lon);", null)
            }
            override fun onStatusChanged(p: String?, s: Int, b: Bundle?) {}
            override fun onProviderEnabled(p: String) {}
            override fun onProviderDisabled(p: String) {}
        }
        try {
            lm?.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 3f, locListener)
            lm?.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000L, 5f, locListener)
        } catch (_: SecurityException) {}

        dialog.setOnDismissListener {
            try {
                lm?.removeUpdates(locListener)
            } catch (_: SecurityException) {}
            if (isNavActive) {
                bleManager.stopNavigation()
            }
            webView.destroy()
        }

        dialog.setContentView(rootLayout)
        val win: Window? = dialog.window
        if (win != null) {
            win.setBackgroundDrawable(ColorDrawable(Color.BLACK))
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                win.setDecorFitsSystemWindows(false)
            }
        }
        dialog.show()
    }
    */

    private fun loadInstalledLauncherApps(): List<InstalledAppEntry> {
        val pm = packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveList = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val map = LinkedHashMap<String, InstalledAppEntry>()
        for (ri in resolveList) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == packageName || pkg == "com.google.android.apps.maps") continue
            if (map.containsKey(pkg)) continue
            val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
            val icon = try {
                ri.loadIcon(pm)
            } catch (_: Exception) {
                null
            }
            map[pkg] = InstalledAppEntry(pkg, label, icon)
        }

        // Garante pacotes já salvos na lista mesmo se não tiverem ícone launcher
        for (savedPkg in preferences.getSelectedNotificationPackages()) {
            if (!map.containsKey(savedPkg)) {
                try {
                    val info = pm.getApplicationInfo(savedPkg, 0)
                    val label = pm.getApplicationLabel(info)?.toString()?.trim().orEmpty().ifBlank { savedPkg }
                    val icon = pm.getApplicationIcon(info)
                    map[savedPkg] = InstalledAppEntry(savedPkg, label, icon)
                } catch (_: Exception) {
                }
            }
        }
        return map.values.toList()
    }

    private fun refreshSelectedAppsSummary() {
        if (!::selectedAppsSummaryText.isInitialized) return
        val selected = preferences.getSelectedNotificationPackages()
        if (selected.isEmpty()) {
            selectedAppsSummaryText.text = "Nenhum app selecionado (toque para escolher)"
            return
        }
        val names = selected.take(3).map { pkg ->
            try {
                val info = packageManager.getApplicationInfo(pkg, 0)
                packageManager.getApplicationLabel(info)?.toString()?.trim().orEmpty().ifBlank { pkg }
            } catch (_: Exception) {
                pkg.substringAfterLast('.')
            }
        }
        val extra = if (selected.size > 3) " +${selected.size - 3}" else ""
        selectedAppsSummaryText.text = "${selected.size} ativos: ${names.joinToString(", ")}$extra"
    }

    private fun openBikeModelSelectorDialog() {
        var selectedModel = preferences.getBikeModel()
        val sortedModels = BajajBikeModel.values().sortedBy { it.displayName.lowercase(Locale.US) }
        val filters = listOf("Todos", "Dominar", "Pulsar", "Freedom")
        var activeFilter = "Todos"

        val dialogContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = filters.size.toFloat()
            clipToPadding = false
            setPadding(dp(2), dp(2), dp(2), dp(2))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }
        val chipViews = mutableListOf<Pair<String, TextView>>()

        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(dp(20))
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(280)
            )
        }
        val listCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipToPadding = false
            setPadding(dp(2), dp(4), dp(2), dp(6))
        }

        fun updateChipStyles() {
            for ((label, tv) in chipViews) {
                val isActive = label == activeFilter
                tv.background = M3Theme.interactiveSurface(
                    context = this,
                    bgColor = if (isActive) scheme.primaryContainer else scheme.surfaceContainerHigh,
                    radiusPx = dp(18).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary,
                    normalStrokeColor = if (isActive) 0 else scheme.outlineVariant,
                    normalStrokeWidthPx = if (isActive) 0 else dp(1)
                )
                tv.setTextColor(if (isActive) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
            }
        }

        fun renderFilteredList(filter: String) {
            listCol.removeAllViews()
            val filtered = when (filter) {
                "Dominar" -> sortedModels.filter { it.displayName.contains("Dominar", ignoreCase = true) }
                "Pulsar" -> sortedModels.filter { it.displayName.contains("Pulsar", ignoreCase = true) }
                "Freedom" -> sortedModels.filter { it.displayName.contains("Freedom", ignoreCase = true) }
                else -> sortedModels
            }

            val rowBadges = mutableListOf<Pair<BajajBikeModel, Triple<LinearLayout, TextView, ImageView>>>()

            fun updateRowSelection() {
                for ((m, triple) in rowBadges) {
                    val isSel = m == selectedModel
                    triple.first.background = M3Theme.interactiveSurface(
                        context = this,
                        bgColor = if (isSel) scheme.secondaryContainer else scheme.surfaceContainerLow,
                        radiusPx = dp(12).toFloat(),
                        rippleColor = scheme.rippleOnSurface,
                        focusStrokeColor = scheme.primary,
                        normalStrokeColor = if (isSel) 0 else scheme.outlineVariant,
                        normalStrokeWidthPx = if (isSel) 0 else dp(1)
                    )
                    triple.second.setTextColor(if (isSel) scheme.onSecondaryContainer else scheme.onSurface)
                    triple.third.visibility = if (isSel) View.VISIBLE else View.INVISIBLE
                }
            }

            filtered.forEachIndexed { idx, model ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    minimumHeight = dp(48)
                    setPadding(dp(14), dp(10), dp(14), dp(10))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (idx < filtered.lastIndex) setMargins(0, 0, 0, dp(8))
                    }
                    isClickable = true
                    isFocusable = true
                }
                val tv = TextView(this).apply {
                    text = model.displayName
                    M3Theme.applyType(this, 14f, bold = true, color = scheme.onSurface)
                    maxLines = 2
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                        setMargins(0, 0, dp(8), 0)
                    }
                }
                row.addView(tv)
                val check = M3Theme.makeTintedIcon(this, R.drawable.ic_check, 18, scheme.onSecondaryContainer)
                row.addView(check)
                rowBadges.add(model to Triple(row, tv, check))
                row.setOnClickListener {
                    selectedModel = model
                    updateRowSelection()
                }
                listCol.addView(row)
            }

            updateRowSelection()

            val targetHeight = if (filtered.size <= 4) {
                LinearLayout.LayoutParams.WRAP_CONTENT
            } else {
                dp(280)
            }
            if (scroll.layoutParams.height != targetHeight) {
                scroll.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    targetHeight
                )
            }
            scroll.scrollTo(0, 0)
        }

        filters.forEachIndexed { idx, filter ->
            val chip = TextView(this).apply {
                text = filter
                M3Theme.applyType(this, 12f, bold = true, color = scheme.onSurfaceVariant)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setPadding(dp(4), dp(8), dp(4), dp(8))
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1.0f
                ).apply {
                    if (idx < filters.lastIndex) setMargins(0, 0, dp(4), 0)
                }
                setOnClickListener {
                    if (activeFilter != filter) {
                        activeFilter = filter
                        updateChipStyles()
                        renderFilteredList(filter)
                    }
                }
            }
            chipViews.add(filter to chip)
            chipRow.addView(chip)
        }

        dialogContent.addView(chipRow)
        scroll.addView(listCol)
        dialogContent.addView(scroll)

        updateChipStyles()
        renderFilteredList(activeFilter)

        val handle = createM3Dialog(
            title = "Modelo da moto",
            subtitle = "Escolha o modelo da sua motocicleta Bajaj.",
            content = dialogContent,
            confirmText = "Salvar"
        ) { dlg ->
            preferences.setBikeModel(selectedModel, manual = true)
            refreshBikeModelUi()
            toast("Modelo salvo: ${selectedModel.displayName}")
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    private fun showWelcomeNoticeDialogIfNeeded(): Boolean {
        if (welcomeDialogShownThisSession || !preferences.shouldShowWelcomeDialog()) return false
        welcomeDialogShownThisSession = true

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val maxTextScrollHeight = (resources.displayMetrics.heightPixels * 0.44f).toInt()
        val scroll = object : ScrollView(this) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val mode = View.MeasureSpec.getMode(heightMeasureSpec)
                val size = View.MeasureSpec.getSize(heightMeasureSpec)
                val cappedSpec = if (mode == View.MeasureSpec.UNSPECIFIED || size > maxTextScrollHeight) {
                    View.MeasureSpec.makeMeasureSpec(maxTextScrollHeight, View.MeasureSpec.AT_MOST)
                } else {
                    heightMeasureSpec
                }
                super.onMeasure(widthMeasureSpec, cappedSpec)
            }
        }.apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val scrollContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Hero banner
        val heroCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = M3Theme.roundedSurface(scheme.primaryContainer, dp(16).toFloat())
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }
        val heroIconWrap = FrameLayout(this).apply {
            background = M3Theme.roundedSurface(scheme.primary, dp(12).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply {
                setMargins(0, 0, dp(12), 0)
            }
        }
        val heroIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_two_wheeler, 22, scheme.onPrimary)
        heroIcon.layoutParams = FrameLayout.LayoutParams(dp(22), dp(22)).apply { gravity = Gravity.CENTER }
        heroIconWrap.addView(heroIcon)
        val heroTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val heroTitle = TextView(this).apply {
            text = "Bem-vindo ao RideNav Link"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onPrimaryContainer)
        }
        val heroSub = TextView(this).apply {
            text = "Configure em poucos passos para espelhar rotas e alertas no painel"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onPrimaryContainer)
        }
        heroTextCol.addView(heroTitle)
        heroTextCol.addView(heroSub)
        heroCard.addView(heroIconWrap)
        heroCard.addView(heroTextCol)
        scrollContent.addView(heroCard)

        scrollContent.addView(TextView(this).apply {
            text = "Permissões que vamos pedir"
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, scheme.primary)
            setPadding(dp(2), dp(2), dp(2), dp(6))
        })

        fun addWelcomeInfoCard(
            iconRes: Int,
            titleText: String,
            bodyText: String,
            tintBg: Int = scheme.surfaceContainerLow,
            iconTint: Int = scheme.primary,
            titleColor: Int = scheme.onSurface,
            bodyColor: Int = scheme.onSurfaceVariant
        ) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
                background = M3Theme.roundedSurface(tintBg, dp(14).toFloat())
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(8)) }
            }
            val ic = M3Theme.makeTintedIcon(this, iconRes, 20, iconTint).apply {
                layoutParams = LinearLayout.LayoutParams(dp(20), dp(20)).apply {
                    setMargins(0, dp(2), dp(10), 0)
                }
            }
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tView = TextView(this).apply {
                text = titleText
                M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, titleColor)
                setPadding(0, 0, 0, dp(2))
            }
            val bView = TextView(this).apply {
                text = bodyText
                M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, bodyColor)
                setLineSpacing(0f, 1.30f)
            }
            col.addView(tView)
            col.addView(bView)
            card.addView(ic)
            card.addView(col)
            scrollContent.addView(card)
        }

        addWelcomeInfoCard(
            iconRes = R.drawable.ic_bluetooth,
            titleText = "Bluetooth (Dispositivos próximos)",
            bodyText = "Encontra e conecta automaticamente ao painel da moto para enviar setas, chamadas e status."
        )
        addWelcomeInfoCard(
            iconRes = R.drawable.ic_notifications,
            titleText = "Acesso às notificações",
            bodyText = "Lê as curvas do Google Maps, mensagens do WhatsApp e chamadas recebidas para exibir no painel."
        )
        addWelcomeInfoCard(
            iconRes = R.drawable.ic_location_pin,
            titleText = "Localização (o tempo todo)",
            bodyText = "Conclui a contagem regressiva até o destino quando o Maps oculta a notificação perto da chegada e mede o odômetro GPS."
        )
        addWelcomeInfoCard(
            iconRes = R.drawable.ic_battery,
            titleText = "Bateria em segundo plano",
            bodyText = "Evita que o Android feche o app no bolso e permite conexão automática assim que você subir na moto."
        )
        addWelcomeInfoCard(
            iconRes = R.drawable.ic_warning,
            titleText = "100% offline, gratuito e seguro",
            bodyText = "O painel exibe uma manobra por vez (em curvas muito próximas, priorize sempre a sinalização da via). Sem anúncios ou coleta de dados.",
            tintBg = scheme.warningContainer,
            iconTint = scheme.onWarningContainer,
            titleColor = scheme.onWarningContainer,
            bodyColor = scheme.onWarningContainer
        )

        scroll.addView(scrollContent)
        wrapper.addView(scroll)

        val dontShowAgainCheck = CheckBox(this).apply {
            text = "Não mostrar esta apresentação novamente"
            isChecked = true
            setTextColor(scheme.onSurface)
            textSize = 13f
            buttonTintList = ColorStateList.valueOf(scheme.primary)
            gravity = Gravity.CENTER_VERTICAL
            includeFontPadding = false
            minHeight = dp(48)
            setPadding(dp(6), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(10), 0, 0) }
        }
        wrapper.addView(dontShowAgainCheck)

        val handle = createM3Dialog(
            title = "Configuração inicial",
            subtitle = "Saiba por que cada permissão é necessária",
            content = wrapper,
            cancelText = "Agora não",
            confirmText = "Configurar permissões"
        ) { dlg ->
            if (dontShowAgainCheck.isChecked) {
                preferences.setHideWelcomeDialog(true)
            }
            pendingGuidedOnboardingFlow = true
            dlg.dismiss()
            if (!checkBlePermissions()) {
                requestBlePermissions()
            } else {
                continueGuidedPermissionPrompts()
            }
        }
        handle.dialog.show()
        return true
    }

    private fun continueGuidedPermissionPrompts() {
        if (showNotificationListenerPromptIfNeeded()) return
        if (!alwaysLocationPromptShownThisSession && !hasAlwaysLocationPermission()) {
            showAlwaysLocationPromptIfNeeded()
            return
        }
        pendingGuidedOnboardingFlow = false
        promptBatteryOptimizationOnce()
    }

    private fun showNotificationListenerPromptIfNeeded(): Boolean {
        if (notificationListenerPromptShownThisSession || MapsNotificationListener.isEnabledInSettings(this)) {
            return false
        }
        notificationListenerPromptShownThisSession = true

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        content.addView(TextView(this).apply {
            text = "O RideNav Link precisa da permissão de Acesso às notificações para ler as curvas do Google Maps, mensagens do WhatsApp e o nome de quem está ligando."
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, dp(12))
        })

        val stepsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerHigh, dp(14).toFloat())
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        stepsCard.addView(TextView(this).apply {
            text = "Como ativar:"
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, scheme.onSurface)
            setPadding(0, 0, 0, dp(6))
        })
        stepsCard.addView(TextView(this).apply {
            text = "1. Toque em \"Abrir configurações\" abaixo.\n2. Encontre RideNav Link na lista e ative a chave."
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.40f)
        })
        content.addView(stepsCard)

        val handle = createM3Dialog(
            title = "Ativar leitura de notificações",
            subtitle = "Necessário para Google Maps e WhatsApp",
            content = content,
            cancelText = "Depois",
            confirmText = "Abrir configurações"
        ) { dlg ->
            pendingReturnFromNotificationSettings = true
            dlg.dismiss()
            try {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            } catch (_: Exception) {
                pendingReturnFromNotificationSettings = false
                openAppDetailsSettings()
            }
        }
        handle.dialog.setOnDismissListener {
            if (!pendingReturnFromNotificationSettings && pendingGuidedOnboardingFlow) {
                rootLayout.post { continueGuidedPermissionPrompts() }
            }
        }
        handle.dialog.show()
        return true
    }

    private fun showAlwaysLocationPromptIfNeeded() {
        if (alwaysLocationPromptShownThisSession || hasAlwaysLocationPermission()) return
        alwaysLocationPromptShownThisSession = true

        val messageView = TextView(this).apply {
            text = "Para que a contagem regressiva final até o destino (quando o Google Maps oculta a notificação perto da chegada) e o odômetro via GPS continuem funcionando mesmo com a tela apagada ou o celular no bolso, o Android precisa da permissão de localização definida como \"Permitir o tempo todo\".\n\n" +
                "Ao tocar em \"Ativar agora\", o sistema abrirá a tela de permissão para você escolher \"Permitir o tempo todo\"."
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.35f)
        }

        val handle = createM3Dialog(
            title = "Localização o tempo todo",
            subtitle = "Recomendado para GPS com a tela apagada",
            content = messageView,
            cancelText = "Agora não",
            confirmText = "Ativar agora"
        ) { dlg ->
            dlg.dismiss()
            requestAlwaysLocationPermission()
        }
        handle.dialog.show()
    }

    private fun triggerPixDonation() {
        val pixKey = "d5c50784-cdd3-4426-8778-d65e841c8dbb"
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        if (clipboard != null) {
            val clip = android.content.ClipData.newPlainText("Chave PIX", pixKey)
            clipboard.setPrimaryClip(clip)
        }
        toast(getString(R.string.donation_pix_copied))
    }

    private fun triggerKofiDonation() {
        try {
            val kofiIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ko-fi.com/jonasoliveira"))
            startActivity(kofiIntent)
        } catch (e: Exception) {
            toast("Erro ao abrir Ko-fi: ${e.message}")
        }
    }

    private fun buildBikeModelSection(parent: LinearLayout) {
        addSectionHeader(parent, "Modelo da moto")
        val bikeModelCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(68)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainerLow,
                radiusPx = dp(16).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = scheme.outlineVariant,
                normalStrokeWidthPx = dp(1)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
            isClickable = true
            isFocusable = true
            contentDescription = "Selecionar modelo da moto Bajaj"
            setOnClickListener { openBikeModelSelectorDialog() }
        }
        applyTactileFeedback(bikeModelCard)

        val bikeBadge = FrameLayout(this).apply {
            background = M3Theme.roundedSurface(scheme.primaryContainer, dp(12).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply {
                setMargins(0, 0, dp(12), 0)
            }
        }
        val bikeBadgeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_two_wheeler, 20, scheme.onPrimaryContainer)
        bikeBadgeIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        bikeBadge.addView(bikeBadgeIcon)
        bikeModelCard.addView(bikeBadge)

        val bikeSelectCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(10), 0)
            }
        }
        bikeSelectCol.addView(TextView(this).apply {
            text = "Modelo selecionado"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            maxLines = 1
        })
        bikeModelSummaryText = TextView(this).apply {
            text = preferences.getBikeModel().displayName
            M3Theme.applyType(this, 15f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        bikeSelectCol.addView(bikeModelSummaryText)
        bikeModelCard.addView(bikeSelectCol)

        val dropdownPill = FrameLayout(this).apply {
            background = M3Theme.roundedSurface(scheme.surfaceContainerHigh, dp(16).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
        }
        val dropdownIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_expand_more, 20, scheme.onSurfaceVariant)
        dropdownIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        dropdownPill.addView(dropdownIcon)
        bikeModelCard.addView(dropdownPill)
        parent.addView(bikeModelCard)
    }

    private fun buildRecommendedSettingsSection(parent: LinearLayout) {
        addSectionHeader(parent, "Configurações recomendadas")
        val recommendedCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }

        val autoStartRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
        }
        val autoIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_sync, 22, scheme.onSurfaceVariant)
        (autoIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(14), 0)
        autoStartRow.addView(autoIcon)

        val autoTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(10), 0)
            }
        }
        autoTextCol.addView(TextView(this).apply {
            text = "Iniciar e rodar em segundo plano"
            M3Theme.applyType(this, 15f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        })
        autoStartSubtitleText = TextView(this).apply {
            M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        autoTextCol.addView(autoStartSubtitleText)
        autoStartRow.addView(autoTextCol)

        autoStartSwitch = M3SwitchView(this, scheme).apply {
            isChecked = preferences.isAutoStartEnabled()
            contentDescription = "Ativar execução contínua em segundo plano"
            setOnCheckedChangeListener { _, checked ->
                preferences.setAutoStartEnabled(checked)
                if (checked) {
                    BajajForegroundService.startService(this@MainActivity)
                    if (checkBlePermissions()) {
                        bleManager.tryAutoConnectPinned(preferPassiveAutoConnect = true)
                    }
                    toast("Início automático e segundo plano ativados")
                } else {
                    stopService(Intent(this@MainActivity, BajajForegroundService::class.java))
                    toast("Segundo plano contínuo pausado")
                }
                refreshDiagnosticsUi()
            }
        }
        autoStartRow.addView(autoStartSwitch)
        autoStartRow.setOnClickListener { autoStartSwitch.toggle() }
        recommendedCard.addView(autoStartRow)

        val autoStartNoticeBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(M3Shape.MEDIUM_DP).toFloat()
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(16), 0, dp(16), dp(12))
            }
        }
        val autoNoticeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_sync, 16, scheme.primary)
        (autoNoticeIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(2), dp(8), 0)
        autoStartNoticeBox.addView(autoNoticeIcon)
        autoStartNoticeBox.addView(TextView(this).apply {
            text = "Ao ativar esta opção, o aplicativo fica pronto em segundo plano e conecta automaticamente assim que você subir na moto. Isso pode consumir um pouco mais de bateria e dados em segundo plano."
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            setLineSpacing(dp(2).toFloat(), 1.0f)
        })
        recommendedCard.addView(autoStartNoticeBox)
        recommendedCard.addView(createHorizontalHairline())

        val batteryRow = createRecommendedRow(
            title = "Bateria sem restrições",
            iconRes = R.drawable.ic_battery,
            iconTint = scheme.onSurfaceVariant
        ) {
            openBatteryOptimizationSettings(openDetailsIfAlreadyIgnored = true)
        }
        recBatteryStatusText = batteryRow.second
        recBatteryIcon = batteryRow.third
        recommendedCard.addView(batteryRow.first)
        recommendedCard.addView(createHorizontalHairline())

        val listenerRow = createRecommendedRow(
            title = "Notificações, Maps e WhatsApp",
            iconRes = R.drawable.ic_notifications,
            iconTint = scheme.onSurfaceVariant
        ) {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        recListenerStatusText = listenerRow.second
        recListenerIcon = listenerRow.third
        recommendedCard.addView(listenerRow.first)
        recommendedCard.addView(createHorizontalHairline())

        val contactsRow = createRecommendedRow(
            title = "Nome do contato nas ligações",
            iconRes = R.drawable.ic_phone_call,
            iconTint = scheme.onSurfaceVariant
        ) {
            if (hasCallAndContactPermissions()) {
                toast("Permissões de chamadas e contatos já estão ativas")
            } else {
                requestCallAndContactPermissions()
            }
        }
        recContactsStatusText = contactsRow.second
        recContactsIcon = contactsRow.third
        recommendedCard.addView(contactsRow.first)
        recommendedCard.addView(createHorizontalHairline())

        val smsCtrlRow = createRecommendedRow(
            title = "Atender chamadas e SMS pelo guidão",
            iconRes = R.drawable.ic_sms,
            iconTint = scheme.onSurfaceVariant
        ) {
            if (hasSmsAndCallControlPermissions()) {
                toast("Permissões de atendimento e SMS já estão ativas")
            } else {
                requestSmsAndCallControlPermissions()
            }
        }
        recSmsAndControlsStatusText = smsCtrlRow.second
        recSmsAndControlsIcon = smsCtrlRow.third
        recommendedCard.addView(smsCtrlRow.first)
        recommendedCard.addView(createHorizontalHairline())

        val locationRow = createRecommendedRow(
            title = "Localização o tempo todo (GPS)",
            iconRes = R.drawable.ic_location_pin,
            iconTint = scheme.onSurfaceVariant
        ) {
            if (hasAlwaysLocationPermission()) {
                toast("Localização o tempo todo já está ativa")
            } else {
                requestAlwaysLocationPermission()
            }
        }
        recLocationStatusText = locationRow.second
        recLocationIcon = locationRow.third
        recommendedCard.addView(locationRow.first)
        recommendedCard.addView(createHorizontalHairline())

        recommendedCard.addView(createListActionRow(
            title = "Configurações do app no sistema",
            subtitle = "Em alguns celulares, defina Bateria como Irrestrito",
            iconRes = R.drawable.ic_nav_settings,
            iconTint = scheme.onSurfaceVariant
        ) {
            openAppDetailsSettings()
        })
        parent.addView(recommendedCard)
    }

    private fun buildDonationSection(parent: LinearLayout) {
        addSectionHeader(parent, getString(R.string.donation_section_title))
        val donationCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(16)) }
        }

        val donationDesc = TextView(this).apply {
            text = getString(R.string.donation_desc)
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.25f)
            setPadding(0, 0, 0, dp(12))
        }
        donationCard.addView(donationDesc)

        val donationBtnRow = createTwoColRow(bottomMarginDp = 0)

        val btnPix = createM3Button(
            btnText = getString(R.string.donation_pix_btn),
            iconRes = R.drawable.ic_content_copy,
            bgColor = scheme.primary,
            contentColor = scheme.onPrimary,
            rippleColor = scheme.rippleOnPrimary,
            bottomMarginDp = 0
        ) {
            triggerPixDonation()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(0, 0, dp(4), 0)
            }
        }

        val btnKofi = createM3Button(
            btnText = getString(R.string.donation_kofi_btn),
            iconRes = R.drawable.ic_favorite,
            bgColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            rippleColor = scheme.rippleOnSurface,
            bottomMarginDp = 0
        ) {
            triggerKofiDonation()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(dp(4), 0, 0, 0)
            }
        }

        donationBtnRow.addView(btnPix)
        donationBtnRow.addView(btnKofi)
        donationCard.addView(donationBtnRow)
        parent.addView(donationCard)
    }

    private fun refreshBikeModelUi() {
        val model = preferences.getBikeModel()
        if (::bikeModelSummaryText.isInitialized) {
            bikeModelSummaryText.text = model.displayName
        }
        val controlsVisibility = if (model.supportsHandlebarControls) View.VISIBLE else View.GONE
        if (::integrationsSectionHeader.isInitialized) {
            integrationsSectionHeader.visibility = controlsVisibility
        }
        if (::integrationsCardContainer.isInitialized) {
            integrationsCardContainer.visibility = controlsVisibility
        }
    }

    private fun isIgnoringBatteryOptimizationsCompat(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        return try {
            val pm = getSystemService(PowerManager::class.java)
            pm != null && pm.isIgnoringBatteryOptimizations(packageName)
        } catch (_: Exception) {
            false
        }
    }

    private fun hasCallAndContactPermissions(): Boolean {
        val phoneOk = checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        val callLogOk = checkSelfPermission(Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED
        val contactsOk = checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        return phoneOk && callLogOk && contactsOk
    }

    private fun hasSmsAndCallControlPermissions(): Boolean {
        val answerOk = checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED
        val sendSmsOk = checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        val recvSmsOk = checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        return answerOk && sendSmsOk && recvSmsOk
    }

    private fun hasFineLocationPermission(): Boolean {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasBackgroundLocationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return hasFineLocationPermission()
        }
        return checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasAlwaysLocationPermission(): Boolean {
        return hasFineLocationPermission() && hasBackgroundLocationPermission()
    }

    private fun refreshDiagnosticsUi() {
        val listenerEnabled = MapsNotificationListener.isEnabledInSettings(this)
        val listenerBound = bleManager.isNotificationListenerConnected()
        val autoStartOn = preferences.isAutoStartEnabled()
        val batteryIgnored = isIgnoringBatteryOptimizationsCompat()
        val callsAndContactsOk = hasCallAndContactPermissions()
        val smsAndControlsOk = hasSmsAndCallControlPermissions()
        val fineLocationOk = hasFineLocationPermission()
        val bgLocationOk = hasBackgroundLocationPermission()
        val alwaysLocationOk = fineLocationOk && bgLocationOk

        if (::mapsListenerStatusText.isInitialized) {
            mapsListenerStatusText.text = when {
                listenerEnabled && listenerBound -> "Captura de notificações ativa"
                listenerEnabled -> "Permissão ativa (aguardando vínculo do Android)"
                else -> "Permissão de leitura de notificações desativada"
            }
            mapsListenerStatusText.setTextColor(
                when {
                    listenerEnabled && listenerBound -> scheme.tertiary
                    listenerEnabled -> scheme.primary
                    else -> scheme.error
                }
            )
            mapsLastCaptureText.text = "Última captura: ${bleManager.getLastMapsCaptureSummary()}"
            btnEnableListenerInCockpit.visibility = if (listenerEnabled) View.GONE else View.VISIBLE
        }

        if (::autoStartSubtitleText.isInitialized) {
            autoStartSubtitleText.text = if (autoStartOn) {
                if (BajajForegroundService.isRunning) {
                    "Ativo • conecta automaticamente ao ligar a moto"
                } else {
                    "Ativo • inicia automaticamente com o celular"
                }
            } else {
                "Desativado • conecte manualmente ao abrir o app"
            }
            if (autoStartSwitch.isChecked != autoStartOn) {
                autoStartSwitch.isChecked = autoStartOn
            }
        }

        if (::recBatteryStatusText.isInitialized) {
            if (batteryIgnored) {
                recBatteryStatusText.text = "Ativo • protegido contra encerramento"
                recBatteryStatusText.setTextColor(scheme.tertiary)
                recBatteryIcon.setImageResource(R.drawable.ic_check)
                recBatteryIcon.imageTintList = ColorStateList.valueOf(scheme.tertiary)
            } else {
                recBatteryStatusText.text = "Recomendado • toque para liberar em segundo plano"
                recBatteryStatusText.setTextColor(scheme.warning)
                recBatteryIcon.setImageResource(R.drawable.ic_chevron_right)
                recBatteryIcon.imageTintList = ColorStateList.valueOf(scheme.warning)
            }
        }

        if (::recListenerStatusText.isInitialized) {
            when {
                listenerEnabled && listenerBound -> {
                    recListenerStatusText.text = "Ativo • capturando Google Maps, música e alertas"
                    recListenerStatusText.setTextColor(scheme.tertiary)
                    recListenerIcon.setImageResource(R.drawable.ic_check)
                    recListenerIcon.imageTintList = ColorStateList.valueOf(scheme.tertiary)
                }
                listenerEnabled -> {
                    recListenerStatusText.text = "Ativo nas configurações • reconectando vínculo"
                    recListenerStatusText.setTextColor(scheme.primary)
                    recListenerIcon.setImageResource(R.drawable.ic_check)
                    recListenerIcon.imageTintList = ColorStateList.valueOf(scheme.primary)
                }
                else -> {
                    recListenerStatusText.text = "Pendente • toque para ativar leitura"
                    recListenerStatusText.setTextColor(scheme.error)
                    recListenerIcon.setImageResource(R.drawable.ic_chevron_right)
                    recListenerIcon.imageTintList = ColorStateList.valueOf(scheme.error)
                }
            }
        }

        if (::recContactsStatusText.isInitialized) {
            if (callsAndContactsOk) {
                recContactsStatusText.text = "Ativo • nome do contato em telefone e WhatsApp"
                recContactsStatusText.setTextColor(scheme.tertiary)
                recContactsIcon.setImageResource(R.drawable.ic_check)
                recContactsIcon.imageTintList = ColorStateList.valueOf(scheme.tertiary)
            } else {
                recContactsStatusText.text = "Pendente • toque para exibir quem está ligando"
                recContactsStatusText.setTextColor(scheme.error)
                recContactsIcon.setImageResource(R.drawable.ic_chevron_right)
                recContactsIcon.imageTintList = ColorStateList.valueOf(scheme.error)
            }
        }

        if (::recSmsAndControlsStatusText.isInitialized) {
            if (smsAndControlsOk) {
                recSmsAndControlsStatusText.text = "Ativo • atender/recusar no guidão e SMS nativo"
                recSmsAndControlsStatusText.setTextColor(scheme.tertiary)
                recSmsAndControlsIcon.setImageResource(R.drawable.ic_check)
                recSmsAndControlsIcon.imageTintList = ColorStateList.valueOf(scheme.tertiary)
            } else {
                recSmsAndControlsStatusText.text = "Opcional • toque para liberar atender, recusar e SMS"
                recSmsAndControlsStatusText.setTextColor(scheme.warning)
                recSmsAndControlsIcon.setImageResource(R.drawable.ic_chevron_right)
                recSmsAndControlsIcon.imageTintList = ColorStateList.valueOf(scheme.warning)
            }
        }

        if (::recLocationStatusText.isInitialized) {
            when {
                alwaysLocationOk -> {
                    recLocationStatusText.text = "Ativo • o tempo todo (funciona com a tela apagada)"
                    recLocationStatusText.setTextColor(scheme.tertiary)
                    recLocationIcon.setImageResource(R.drawable.ic_check)
                    recLocationIcon.imageTintList = ColorStateList.valueOf(scheme.tertiary)
                }
                fineLocationOk -> {
                    recLocationStatusText.text = "Apenas durante o uso • toque para liberar 'o tempo todo'"
                    recLocationStatusText.setTextColor(scheme.warning)
                    recLocationIcon.setImageResource(R.drawable.ic_chevron_right)
                    recLocationIcon.imageTintList = ColorStateList.valueOf(scheme.warning)
                }
                else -> {
                    recLocationStatusText.text = "Pendente • toque para liberar GPS preciso"
                    recLocationStatusText.setTextColor(scheme.error)
                    recLocationIcon.setImageResource(R.drawable.ic_chevron_right)
                    recLocationIcon.imageTintList = ColorStateList.valueOf(scheme.error)
                }
            }
        }

        if (::cockpitLocationWarningCard.isInitialized) {
            if (alwaysLocationOk) {
                cockpitLocationWarningCard.visibility = View.GONE
            } else {
                cockpitLocationWarningCard.visibility = View.VISIBLE
                if (!fineLocationOk) {
                    cockpitLocationWarningTitle.text = "Localização precisa desativada"
                    cockpitLocationWarningDetail.text = "Toque para liberar o GPS e ativar curvas, reta final e odômetro."
                } else {
                    cockpitLocationWarningTitle.text = "Localização o tempo todo desativada"
                    cockpitLocationWarningDetail.text = "Toque para selecionar 'Permitir o tempo todo' e manter o GPS ativo com a tela apagada."
                }
            }
        }

        if (::quickReplySmsSummaryText.isInitialized) {
            quickReplySmsSummaryText.text = preferences.getQuickReplySmsText()
            homeNavSummaryText.text = preferences.getHomeNavigationQuery()
                .ifBlank { "Não definido (busca \"casa\" no Maps)" }
            preferredMediaSummaryText.text = resolveMediaPackageDisplay(preferences.getPreferredMediaPackage())
            if (::mapsRoadAlertsSwitch.isInitialized && mapsRoadAlertsSwitch.isChecked != preferences.isMapsRoadAlertsEnabled()) {
                mapsRoadAlertsSwitch.isChecked = preferences.isMapsRoadAlertsEnabled()
            }
            if (clusterControlsSwitch.isChecked != preferences.isClusterControlsEnabled()) {
                clusterControlsSwitch.isChecked = preferences.isClusterControlsEnabled()
            }
            if (nativeSmsSwitch.isChecked != preferences.isNativeSmsEnabled()) {
                nativeSmsSwitch.isChecked = preferences.isNativeSmsEnabled()
            }
            if (autoSmsRejectSwitch.isChecked != preferences.isAutoSmsOnRejectEnabled()) {
                autoSmsRejectSwitch.isChecked = preferences.isAutoSmsOnRejectEnabled()
            }
        }
    }

    private fun createSegmentedChoiceChip(
        text: String,
        isLeft: Boolean,
        onClick: () -> Unit
    ): Pair<LinearLayout, TextView> {
        val tv = TextView(this).apply {
            this.text = text
            M3Theme.applyType(this, 13f, bold = true, color = scheme.onSurface)
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        val chip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            minimumHeight = dp(44)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                if (isLeft) setMargins(0, 0, dp(4), 0) else setMargins(dp(4), 0, 0, 0)
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        applyTactileFeedback(chip)
        chip.addView(tv)
        return chip to tv
    }

    // =========================================================================
    // 6B. ABA 2: PERFIL, ODÔMETRO GPS & REVISÕES BAJAJ
    // =========================================================================
    private fun buildProfileTab(parent: LinearLayout) {
        // Banner condicional de revisão próxima / vencida
        profileAlertBanner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = M3Theme.roundedSurface(scheme.warningContainer, dp(M3Shape.LARGE_DP).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(4), 0, dp(10)) }
            visibility = View.GONE
        }

        val bannerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        profileAlertIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_warning, 22, scheme.onWarningContainer)
        (profileAlertIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(2), dp(12), 0)
        bannerRow.addView(profileAlertIcon)

        val bannerTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        profileAlertTitle = TextView(this).apply {
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onWarningContainer)
        }
        bannerTextCol.addView(profileAlertTitle)

        profileAlertDetail = TextView(this).apply {
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onWarningContainer)
            setPadding(0, dp(4), 0, 0)
            setLineSpacing(0f, 1.25f)
        }
        bannerTextCol.addView(profileAlertDetail)
        bannerRow.addView(bannerTextCol)
        profileAlertBanner.addView(bannerRow)

        profileAlertActionBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            minimumHeight = dp(48)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surface,
                radiusPx = dp(999).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, dp(12), 0, 0) }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val snap = lastMaintenanceSnapshot ?: maintenanceManager.getSnapshot()
                openMilestoneActionDialog(
                    snap.milestones.firstOrNull { it.km == snap.nextMilestoneKm }
                        ?: snap.milestones.last()
                )
            }
        }
        applyTactileFeedback(profileAlertActionBtn)
        val bannerBtnIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_check, 18, scheme.onSurface)
        (bannerBtnIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(8), 0)
        profileAlertActionBtn.addView(bannerBtnIcon)
        profileAlertActionLabel = TextView(this).apply {
            text = "Registrar revisão feita"
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, scheme.onSurface)
            maxLines = 1
        }
        profileAlertActionBtn.addView(profileAlertActionLabel)
        profileAlertBanner.addView(profileAlertActionBtn)
        parent.addView(profileAlertBanner)

        // Card de identidade do piloto e moto
        val riderAndBikeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(M3Shape.LARGE_DP).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(12)) }
        }

        val riderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(72)
            setPadding(dp(16), dp(12), dp(10), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Editar nome do piloto"
            setOnClickListener { openEditRiderNameDialog() }
        }

        profileAvatarCircle = FrameLayout(this).apply {
            background = M3Theme.roundedSurface(scheme.primaryContainer, dp(24).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                setMargins(0, 0, dp(14), 0)
            }
        }
        profileAvatarIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_person, 22, scheme.onPrimaryContainer)
        profileAvatarIcon.layoutParams = FrameLayout.LayoutParams(dp(22), dp(22)).apply { gravity = Gravity.CENTER }
        profileAvatarCircle.addView(profileAvatarIcon)

        profileAvatarText = TextView(this).apply {
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onPrimaryContainer)
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            visibility = View.GONE
        }
        profileAvatarCircle.addView(profileAvatarText)
        riderRow.addView(profileAvatarCircle)

        val riderTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }
        profileRiderNameText = TextView(this).apply {
            text = "Definir nome do piloto"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        riderTextCol.addView(profileRiderNameText)

        riderTextCol.addView(TextView(this).apply {
            text = "Piloto • Toque para alterar"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        })
        riderRow.addView(riderTextCol)

        val editRiderBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Alterar nome do piloto"
            setOnClickListener { openEditRiderNameDialog() }
        }
        val editRiderIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_edit, 20, scheme.onSurfaceVariant)
        editRiderIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        editRiderBtn.addView(editRiderIcon)
        riderRow.addView(editRiderBtn)
        riderAndBikeCard.addView(riderRow)

        riderAndBikeCard.addView(createHorizontalHairline())

        val bikeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(68)
            setPadding(dp(16), dp(12), dp(10), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Alterar nome da moto"
            setOnClickListener {
                val pinnedAddr = preferences.getPinnedAddress()
                if (pinnedAddr != null) {
                    val orig = preferences.getPinnedName() ?: "Moto Bajaj"
                    openRenameDeviceDialog(pinnedAddr, orig)
                } else {
                    switchTab(0)
                    toast("Fixe sua moto no Cockpit primeiro")
                }
            }
        }

        val bikeCircle = FrameLayout(this).apply {
            background = M3Theme.roundedSurface(scheme.secondaryContainer, dp(22).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                setMargins(0, 0, dp(14), 0)
            }
        }
        val bikeCircleIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_two_wheeler, 22, scheme.onSecondaryContainer)
        bikeCircleIcon.layoutParams = FrameLayout.LayoutParams(dp(22), dp(22)).apply { gravity = Gravity.CENTER }
        bikeCircle.addView(bikeCircleIcon)
        bikeRow.addView(bikeCircle)

        val bikeTextCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(6), 0)
            }
        }
        profileBikeNameText = TextView(this).apply {
            text = "Moto Bajaj"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        bikeTextCol.addView(profileBikeNameText)

        profileBikeSubText = TextView(this).apply {
            text = "Plano padrão Bajaj Brasil"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        bikeTextCol.addView(profileBikeSubText)
        bikeRow.addView(bikeTextCol)

        val editBikeBtn = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(24).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Alterar nome da moto"
            setOnClickListener {
                val pinnedAddr = preferences.getPinnedAddress()
                if (pinnedAddr != null) {
                    val orig = preferences.getPinnedName() ?: "Moto Bajaj"
                    openRenameDeviceDialog(pinnedAddr, orig)
                } else {
                    switchTab(0)
                    toast("Fixe sua moto no Cockpit primeiro")
                }
            }
        }
        val editBikeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_edit, 20, scheme.onSurfaceVariant)
        editBikeIcon.layoutParams = FrameLayout.LayoutParams(dp(20), dp(20)).apply { gravity = Gravity.CENTER }
        editBikeBtn.addView(editBikeIcon)
        bikeRow.addView(editBikeBtn)
        riderAndBikeCard.addView(bikeRow)

        parent.addView(riderAndBikeCard)

        buildBikeModelSection(parent)

        // Controle opcional para ativar/desativar odômetro estimado e revisões
        val maintenanceToggleCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }
        val maintenanceTogglePair = createM3SwitchRow(
            title = "Odômetro estimado e revisões",
            subtitle = "Calcula km via GPS e exibe alertas de revisão Bajaj",
            iconRes = R.drawable.ic_build_wrench,
            checked = preferences.isMaintenanceFeaturesEnabled(),
            contentDesc = "Ativar ou desativar odômetro estimado e plano de revisões"
        ) { checked ->
            preferences.setMaintenanceFeaturesEnabled(checked)
            maintenanceManager.refreshTrackingAndNotify()
            refreshMaintenanceUi(maintenanceManager.getSnapshot())
            toast(if (checked) "Odômetro e revisões ativados" else "Odômetro e revisões desativados")
        }
        maintenanceFeaturesSwitch = maintenanceTogglePair.second
        maintenanceToggleCard.addView(maintenanceTogglePair.first)
        parent.addView(maintenanceToggleCard)

        profileMaintenanceContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (preferences.isMaintenanceFeaturesEnabled()) View.VISIBLE else View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        parent.addView(profileMaintenanceContainer)

        // Hero de Odômetro & Próxima Revisão
        val odoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = M3Theme.roundedSurface(scheme.surfaceContainerHigh, dp(24).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }

        val odoHeaderRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }
        val odoTag = TextView(this).apply {
            text = "Odômetro estimado"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        M3Theme.markAccessibilityHeading(odoTag)
        odoHeaderRow.addView(odoTag)

        profileGpsStatusPill = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(4), dp(10), dp(4))
            background = M3Theme.roundedSurface(scheme.surfaceContainerHighest, dp(M3Shape.FULL_DP).toFloat())
        }
        profileGpsStatusIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 14, scheme.onSurfaceVariant)
        (profileGpsStatusIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(5), 0)
        profileGpsStatusPill.addView(profileGpsStatusIcon)

        profileGpsStatusText = TextView(this).apply {
            text = "Aguardando moto"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            includeFontPadding = false
            maxLines = 1
        }
        profileGpsStatusPill.addView(profileGpsStatusText)
        odoHeaderRow.addView(profileGpsStatusPill)
        odoCard.addView(odoHeaderRow)

        val kmValueRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(6)) }
        }
        val kmTextGroup = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        profileOdometerValueText = TextView(this).apply {
            text = "0,0"
            M3Theme.applyRole(this, M3TypeRole.DISPLAY_NUMERAL, scheme.onSurface)
            fontFeatureSettings = "tnum"
            includeFontPadding = false
            maxLines = 1
        }
        kmTextGroup.addView(profileOdometerValueText)
        kmTextGroup.addView(TextView(this).apply {
            text = " km"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.primary)
            setPadding(dp(2), 0, 0, dp(4))
            includeFontPadding = false
        })
        kmValueRow.addView(kmTextGroup)

        // Botões de ajuste rápido de 1 em 1 km inteiro (-1 km e +1 km)
        val quickStepGroup = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val btnQuickMinus = TextView(this).apply {
            text = "-1 km"
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, scheme.onSurface)
            gravity = Gravity.CENTER
            minimumWidth = dp(56)
            minimumHeight = dp(48)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(12).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = scheme.outlineVariant,
                normalStrokeWidthPx = dp(1)
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Diminuir 1 quilômetro inteiro do odômetro"
            setOnClickListener {
                val res = maintenanceManager.adjustOdometerKmInteger(-1)
                val diffPct = ((res.calibrationFactor - 1.0) * 100).toInt()
                val sign = if (diffPct > 0) "+$diffPct%" else "$diffPct%"
                if (res.calibrationUpdated) {
                    toast("Odômetro: ${res.newWholeKm} km (-1 km) • Calibração GPS inteligente: $sign")
                } else {
                    toast("Odômetro: ${res.newWholeKm} km (-1 km)")
                }
            }
        }
        val btnQuickPlus = TextView(this).apply {
            text = "+1 km"
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, scheme.onSecondaryContainer)
            gravity = Gravity.CENTER
            minimumWidth = dp(56)
            minimumHeight = dp(48)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.secondaryContainer,
                radiusPx = dp(12).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            contentDescription = "Aumentar 1 quilômetro inteiro do odômetro"
            setOnClickListener {
                val res = maintenanceManager.adjustOdometerKmInteger(1)
                val diffPct = ((res.calibrationFactor - 1.0) * 100).toInt()
                val sign = if (diffPct > 0) "+$diffPct%" else "$diffPct%"
                if (res.calibrationUpdated) {
                    toast("Odômetro: ${res.newWholeKm} km (+1 km) • Calibração GPS inteligente: $sign")
                } else {
                    toast("Odômetro: ${res.newWholeKm} km (+1 km)")
                }
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(8), 0, 0, 0) }
        }
        quickStepGroup.addView(btnQuickMinus)
        quickStepGroup.addView(btnQuickPlus)
        kmValueRow.addView(quickStepGroup)
        odoCard.addView(kmValueRow)

        // Sub-aviso de simulação via GPS (integrado sem cartão aninhado)
        val noticeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(0, dp(2), 0, dp(14))
        }
        val noticeIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_location_pin, 16, scheme.onSurfaceVariant)
        (noticeIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, dp(2), dp(8), 0)
        noticeRow.addView(noticeIcon)

        profileGpsNoticeText = TextView(this).apply {
            text = "Estimativa via GPS quando conectado à moto. Como o painel BLE não envia o odômetro real, ajuste quando necessário."
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            setLineSpacing(0f, 1.25f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        noticeRow.addView(profileGpsNoticeText)
        odoCard.addView(noticeRow)

        // Barra de progresso até próxima revisão
        val progTrack = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 100f
            background = M3Theme.roundedSurface(scheme.outlineVariant, dp(4).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(8)
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }
        profileProgressFill = View(this).apply {
            background = M3Theme.roundedSurface(scheme.primary, dp(4).toFloat())
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 0f)
        }
        profileProgressEmpty = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 100f)
        }
        progTrack.addView(profileProgressFill)
        progTrack.addView(profileProgressEmpty)
        odoCard.addView(progTrack)

        // Linha com Próxima revisão (km) vs Prazo por tempo
        val metricsRow = createTwoColRow(bottomMarginDp = 14)
        val kmMetricCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        kmMetricCol.addView(TextView(this).apply {
            text = "Próxima revisão"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
        })
        profileNextServiceKmText = TextView(this).apply {
            text = "1.000 km"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            fontFeatureSettings = "tnum"
            setPadding(0, dp(2), 0, dp(1))
        }
        kmMetricCol.addView(profileNextServiceKmText)
        profileNextServiceRemText = TextView(this).apply {
            text = "Faltam 1.000 km"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            fontFeatureSettings = "tnum"
        }
        kmMetricCol.addView(profileNextServiceRemText)
        metricsRow.addView(kmMetricCol)

        val dateMetricCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(dp(8), 0, 0, 0)
            }
        }
        dateMetricCol.addView(TextView(this).apply {
            text = "Prazo por tempo"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
        })
        profileNextServiceDateText = TextView(this).apply {
            text = "Definir data"
            M3Theme.applyRole(this, M3TypeRole.TITLE_MEDIUM, scheme.onSurface)
            fontFeatureSettings = "tnum"
            setPadding(0, dp(2), 0, dp(1))
        }
        dateMetricCol.addView(profileNextServiceDateText)
        profileNextServiceDaysText = TextView(this).apply {
            text = "Toque em Ajustar km"
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            fontFeatureSettings = "tnum"
        }
        dateMetricCol.addView(profileNextServiceDaysText)
        metricsRow.addView(dateMetricCol)
        odoCard.addView(metricsRow)

        val odoBtnRow = createTwoColRow(bottomMarginDp = 0)
        val btnAdjustKm = createM3Button(
            btnText = "Ajustar km",
            iconRes = R.drawable.ic_edit,
            bgColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            rippleColor = scheme.rippleOnSurface,
            bottomMarginDp = 0
        ) {
            openEditOdometerDialog()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(0, 0, dp(4), 0)
            }
        }
        val btnMarkDone = createM3Button(
            btnText = "Registrar",
            iconRes = R.drawable.ic_check,
            bgColor = scheme.primary,
            contentColor = scheme.onPrimary,
            rippleColor = scheme.rippleOnPrimary,
            bottomMarginDp = 0
        ) {
            val snap = lastMaintenanceSnapshot ?: maintenanceManager.getSnapshot()
            openMilestoneActionDialog(
                snap.milestones.firstOrNull { it.km == snap.nextMilestoneKm }
                    ?: snap.milestones.last()
            )
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1.0f).apply {
                setMargins(dp(4), 0, 0, 0)
            }
        }
        odoBtnRow.addView(btnAdjustKm)
        odoBtnRow.addView(btnMarkDone)
        odoCard.addView(odoBtnRow)
        profileMaintenanceContainer.addView(odoCard)

        // Modo de controle das revisões (Apenas por data vs Data + KM via GPS)
        addSectionHeader(profileMaintenanceContainer, "Modo de controle das revisões")
        val gpsSettingsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }

        val modeChipsWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        modeChipsWrap.addView(TextView(this).apply {
            text = "Escolha se deseja acompanhar as revisões apenas pelo prazo no calendário ou somando os quilômetros rodados via GPS."
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(10))
            setLineSpacing(0f, 1.25f)
        })
        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val dateOnlyPair = createSegmentedChoiceChip("Apenas por data", isLeft = true) {
            maintenanceManager.setGpsOdometerSettings(
                enabled = false,
                onlyWhenConnected = preferences.isGpsOdometerOnlyWhenConnected()
            )
            toast("Revisões controladas apenas por data")
        }
        profileDateOnlyModeChip = dateOnlyPair.first
        profileDateOnlyModeLabel = dateOnlyPair.second

        val gpsAndDatePair = createSegmentedChoiceChip("Data + KM (GPS)", isLeft = false) {
            if (!maintenanceManager.hasLocationPermission()) {
                requestOdometerLocationPermission()
            }
            maintenanceManager.setGpsOdometerSettings(
                enabled = true,
                onlyWhenConnected = preferences.isGpsOdometerOnlyWhenConnected()
            )
            toast("Odômetro GPS ativado junto com as datas")
        }
        profileGpsAndDateModeChip = gpsAndDatePair.first
        profileGpsAndDateModeLabel = gpsAndDatePair.second

        modeRow.addView(profileDateOnlyModeChip)
        modeRow.addView(profileGpsAndDateModeChip)
        modeChipsWrap.addView(modeRow)
        gpsSettingsCard.addView(modeChipsWrap)

        profileGpsOnlyConnectedDivider = createHorizontalHairline()
        gpsSettingsCard.addView(profileGpsOnlyConnectedDivider)

        val gpsBleOnlyPair = createM3SwitchRow(
            title = "Somente conectado à moto",
            subtitle = "Recomendado — economiza bateria e evita somar outros trajetos",
            iconRes = R.drawable.ic_bluetooth,
            checked = preferences.isGpsOdometerOnlyWhenConnected(),
            contentDesc = "Somar km via GPS apenas enquanto conectado ao painel da moto"
        ) { checked ->
            maintenanceManager.setGpsOdometerSettings(
                enabled = preferences.isGpsOdometerEnabled(),
                onlyWhenConnected = checked
            )
            toast(if (checked) "Soma restrita à moto conectada" else "Soma ativa mesmo sem conexão com o painel")
        }
        profileGpsOnlyConnectedRow = gpsBleOnlyPair.first
        profileGpsOnlyConnectedSwitch = gpsBleOnlyPair.second
        gpsSettingsCard.addView(profileGpsOnlyConnectedRow)
        profileMaintenanceContainer.addView(gpsSettingsCard)

        // Plano unificado de revisões Bajaj
        addSectionHeader(profileMaintenanceContainer, "Plano de revisões Bajaj")
        profileMaintenanceContainer.addView(TextView(this).apply {
            text = "1ª revisão em 1.000 km (1 ou 3 meses) e demais a cada 5.000 km ou 6 meses, o que ocorrer primeiro. Toque em qualquer etapa para marcar ou editar."
            M3Theme.applyRole(this, M3TypeRole.BODY_SMALL, scheme.onSurfaceVariant)
            setPadding(dp(4), 0, dp(4), dp(8))
            setLineSpacing(0f, 1.25f)
        })

        profileScheduleListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(16).toFloat())
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        profileMaintenanceContainer.addView(profileScheduleListContainer)

        buildRecommendedSettingsSection(parent)

        // Support & Donation Section (Material 3 Card)
        buildDonationSection(parent)
    }

    private fun openDebugLogsDialog() {
        var activeFilter: String? = null
        val filterSpecs: List<Pair<String, String?>> = listOf(
            "Todos" to null,
            "Maps" to "MAPS",
            "BLE" to "BLE",
            "Alertas" to "ALERT",
            "Erros" to "ERROR"
        )

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val chipsScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
        }
        val chipsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        chipsScroll.addView(chipsRow)
        container.addView(chipsScroll)

        val logTextView = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 11f
            setTextColor(scheme.onSurface)
            setTextIsSelectable(true)
            setLineSpacing(0f, 1.25f)
        }
        val logScroll = ScrollView(this).apply {
            background = M3Theme.roundedSurface(scheme.surfaceContainerLow, dp(12).toFloat())
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(260)
            )
            addView(logTextView)
        }
        container.addView(logScroll)

        val chipViews = mutableListOf<Pair<String?, TextView>>()

        fun refreshLogContent() {
            val content = if (activeFilter == "ERROR") {
                val errText = DebugLogManager.readLogsText("ERROR")
                val crashText = DebugLogManager.readLogsText("CRASH")
                if (!crashText.contains("(Nenhum log registrado ainda)")) {
                    "$errText\n\n$crashText"
                } else {
                    errText
                }
            } else {
                DebugLogManager.readLogsText(activeFilter)
            }
            logTextView.text = content
            logScroll.post { logScroll.fullScroll(View.FOCUS_DOWN) }
            for ((f, tv) in chipViews) {
                val selected = f == activeFilter
                tv.background = M3Theme.roundedSurface(
                    if (selected) scheme.primaryContainer else scheme.surfaceContainerHighest,
                    dp(999).toFloat()
                )
                tv.setTextColor(if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)
            }
        }

        for ((label, filterKey) in filterSpecs) {
            val chipTv = TextView(this).apply {
                text = label
                M3Theme.applyType(this, 12f, bold = true, color = scheme.onSurfaceVariant)
                setPadding(dp(12), dp(6), dp(12), dp(6))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, dp(6), 0) }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    activeFilter = filterKey
                    refreshLogContent()
                }
            }
            chipViews.add(filterKey to chipTv)
            chipsRow.addView(chipTv)
        }

        refreshLogContent()

        createM3Dialog(
            title = "Logs de Diagnóstico",
            subtitle = "Arquivo: ${DebugLogManager.getLogFilePath()}",
            content = container,
            neutralText = "Limpar",
            onNeutral = {
                DebugLogManager.clearLogs()
                refreshLogContent()
                refreshDiagnosticsUi()
                toast("Logs limpos")
            },
            cancelText = "Fechar",
            confirmText = "Copiar"
        ) { dialog ->
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("RideNav Debug Logs", logTextView.text))
            toast("Logs copiados para a área de transferência")
            dialog.dismiss()
        }
    }

    @Suppress("DEPRECATION")
    private fun launchDebugLogExport() {
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "text/plain"
                putExtra(Intent.EXTRA_TITLE, "ridenav_debug_$stamp.txt")
            }
            startActivityForResult(intent, REQ_EXPORT_DEBUG_LOGS)
        } catch (e: Exception) {
            DebugLogManager.logError("APP", "Falha ao abrir seletor de exportação de logs", e)
            toast("Não foi possível abrir o seletor de arquivos")
        }
    }

    private fun refreshMaintenanceUi(snapshot: MaintenanceSnapshot) {
        lastMaintenanceSnapshot = snapshot
        val maintenanceEnabled = preferences.isMaintenanceFeaturesEnabled()

        if (::maintenanceFeaturesSwitch.isInitialized && maintenanceFeaturesSwitch.isChecked != maintenanceEnabled) {
            maintenanceFeaturesSwitch.isChecked = maintenanceEnabled
        }
        if (::profileMaintenanceContainer.isInitialized) {
            profileMaintenanceContainer.visibility = if (maintenanceEnabled) View.VISIBLE else View.GONE
        }

        // 1. Sub-aviso discreto no Cockpit (visível apenas quando NEAR ou OVERDUE e manutenção ativa)
        if (::cockpitMaintenanceNoticeCard.isInitialized) {
            if (!maintenanceEnabled || snapshot.alertLevel == MaintenanceAlertLevel.OK) {
                cockpitMaintenanceNoticeCard.visibility = View.GONE
            } else {
                val isOverdue = snapshot.alertLevel == MaintenanceAlertLevel.OVERDUE
                val bg = if (isOverdue) scheme.errorContainer else scheme.warningContainer
                val fg = if (isOverdue) scheme.onErrorContainer else scheme.onWarningContainer
                cockpitMaintenanceNoticeCard.visibility = View.VISIBLE
                cockpitMaintenanceNoticeCard.background = M3Theme.interactiveSurface(
                    context = this,
                    bgColor = bg,
                    radiusPx = dp(14).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary
                )
                cockpitMaintenanceNoticeIcon.imageTintList = ColorStateList.valueOf(fg)
                cockpitMaintenanceNoticeTitle.text = snapshot.alertHeadline
                cockpitMaintenanceNoticeTitle.setTextColor(fg)
                cockpitMaintenanceNoticeDetail.text = "${snapshot.alertDetail} Toque para abrir Perfil."
                cockpitMaintenanceNoticeDetail.setTextColor(fg)
                cockpitMaintenanceNoticeChevron.imageTintList = ColorStateList.valueOf(fg)
                cockpitMaintenanceNoticeCard.contentDescription =
                    "${snapshot.alertHeadline}. ${snapshot.alertDetail}. Toque para abrir a aba Perfil."
            }
        }

        if (!::profileOdometerValueText.isInitialized) return

        // 2. Banner no topo do Perfil
        if (!maintenanceEnabled || snapshot.alertLevel == MaintenanceAlertLevel.OK) {
            profileAlertBanner.visibility = View.GONE
        } else {
            val isOverdue = snapshot.alertLevel == MaintenanceAlertLevel.OVERDUE
            val bg = if (isOverdue) scheme.errorContainer else scheme.warningContainer
            val fg = if (isOverdue) scheme.onErrorContainer else scheme.onWarningContainer
            profileAlertBanner.visibility = View.VISIBLE
            profileAlertBanner.background = M3Theme.roundedSurface(bg, dp(M3Shape.LARGE_DP).toFloat())
            profileAlertIcon.imageTintList = ColorStateList.valueOf(fg)
            profileAlertTitle.text = snapshot.alertHeadline
            profileAlertTitle.setTextColor(fg)
            profileAlertDetail.text = snapshot.alertDetail
            profileAlertDetail.setTextColor(fg)
            profileAlertActionLabel.text = "Registrar revisão de ${maintenanceManager.formatIntKm(snapshot.nextMilestoneKm)} km"
        }

        // 3. Card do piloto
        val riderName = snapshot.riderName
        if (riderName.isNotBlank()) {
            profileRiderNameText.text = riderName
            profileAvatarIcon.visibility = View.GONE
            profileAvatarText.visibility = View.VISIBLE
            profileAvatarText.text = riderName.trim().first().uppercaseChar().toString()
        } else {
            profileRiderNameText.text = "Definir nome do piloto"
            profileAvatarIcon.visibility = View.VISIBLE
            profileAvatarText.visibility = View.GONE
        }
        val pinnedAddr = preferences.getPinnedAddress()
        if (pinnedAddr != null) {
            val origName = preferences.getPinnedName() ?: "Moto Bajaj"
            val customName = preferences.getCustomDeviceName(pinnedAddr)
            val displayName = preferences.getDisplayName(pinnedAddr, origName)
            profileBikeNameText.text = displayName
            profileBikeSubText.text = if (customName != null && !customName.equals(origName, ignoreCase = true)) {
                "Original: $origName • Toque para alterar nome"
            } else {
                "Moto fixada • Toque para alterar nome"
            }
        } else {
            profileBikeNameText.text = "Nenhuma moto fixada"
            profileBikeSubText.text = "Toque para fixar sua moto no Cockpit"
        }

        // 4. Hero Odômetro & Próxima Revisão
        profileOdometerValueText.text = maintenanceManager.formatDecimalKm(snapshot.currentKm)

        val pillBg: Int
        val pillFg: Int
        when {
            !snapshot.gpsEnabled -> {
                pillBg = scheme.surfaceContainerHighest
                pillFg = scheme.onSurfaceVariant
            }
            snapshot.isGpsActivelyTracking && snapshot.lastSpeedKmh >= 10 -> {
                pillBg = scheme.tertiaryContainer
                pillFg = scheme.onTertiaryContainer
            }
            snapshot.gpsOnlyWhenConnected && !snapshot.isBleConnected -> {
                pillBg = scheme.secondaryContainer
                pillFg = scheme.onSecondaryContainer
            }
            !maintenanceManager.hasLocationPermission() -> {
                pillBg = scheme.errorContainer
                pillFg = scheme.onErrorContainer
            }
            else -> {
                pillBg = scheme.primaryContainer
                pillFg = scheme.onPrimaryContainer
            }
        }
        profileGpsStatusPill.background = M3Theme.roundedSurface(pillBg, dp(M3Shape.FULL_DP).toFloat())
        profileGpsStatusIcon.imageTintList = ColorStateList.valueOf(pillFg)
        profileGpsStatusText.text = snapshot.gpsStatusText
        profileGpsStatusText.setTextColor(pillFg)

        val gpsDeltaStr = maintenanceManager.formatDecimalKm(snapshot.gpsAddedKmSinceSync)
        val factorPct = ((snapshot.calibrationFactor - 1.0) * 100).toInt()
        val calibInfo = if (factorPct != 0) {
            val sign = if (factorPct > 0) "+$factorPct%" else "$factorPct%"
            " • Calibração inteligente ativa: $sign"
        } else ""

        profileGpsNoticeText.text = if (snapshot.gpsAddedKmSinceSync >= 0.05) {
            "Estimativa via GPS (+$gpsDeltaStr km rodados)$calibInfo."
        } else {
            "Estimativa via GPS em movimento acima de 10 km/h$calibInfo."
        }

        val pct = (snapshot.progressFraction * 100f).coerceIn(0f, 100f)
        val pctInt = pct.toInt()
        if (pctInt != lastProgressPct) {
            lastProgressPct = pctInt
            (profileProgressFill.layoutParams as LinearLayout.LayoutParams).weight = pct
            (profileProgressEmpty.layoutParams as LinearLayout.LayoutParams).weight = (100f - pct)
            profileProgressFill.requestLayout()
        }
        val progColor = when (snapshot.alertLevel) {
            MaintenanceAlertLevel.OVERDUE -> scheme.error
            MaintenanceAlertLevel.NEAR -> scheme.warning
            MaintenanceAlertLevel.OK -> scheme.primary
        }
        profileProgressFill.background = M3Theme.roundedSurface(progColor, dp(4).toFloat())

        profileNextServiceKmText.text = "${maintenanceManager.formatIntKm(snapshot.nextMilestoneKm)} km"
        profileNextServiceRemText.text = when {
            snapshot.kmRemaining <= 0.0 -> {
                val passed = ceil(-snapshot.kmRemaining).toInt().coerceAtLeast(0)
                if (passed == 0) "Marco atingido" else "Passou ${maintenanceManager.formatIntKm(passed)} km"
            }
            else -> {
                val rem = ceil(snapshot.kmRemaining).toInt().coerceAtLeast(1)
                "Faltam ${maintenanceManager.formatIntKm(rem)} km"
            }
        }
        profileNextServiceRemText.setTextColor(
            when {
                snapshot.kmRemaining <= 0.0 -> scheme.error
                snapshot.kmRemaining <= MaintenanceManager.NEAR_KM_THRESHOLD -> scheme.warning
                else -> scheme.onSurfaceVariant
            }
        )

        if (snapshot.hasBaseDate && snapshot.daysRemaining != null) {
            profileNextServiceDateText.text = maintenanceManager.formatDateShort(snapshot.dueDateMs)
            val d = snapshot.daysRemaining
            profileNextServiceDaysText.text = formatRemainingDaysNatural(d)
            profileNextServiceDaysText.setTextColor(
                when {
                    d <= 0 -> scheme.error
                    d <= MaintenanceManager.NEAR_DAYS_THRESHOLD -> scheme.warning
                    else -> scheme.onSurfaceVariant
                }
            )
        } else {
            profileNextServiceDateText.text = "Definir data"
            profileNextServiceDaysText.text = "Toque em Ajustar km"
            profileNextServiceDaysText.setTextColor(scheme.onSurfaceVariant)
        }

        // 5. Modo de controle (Apenas por data vs Data + KM via GPS)
        val dateOnlySelected = !snapshot.gpsEnabled
        profileDateOnlyModeChip.background = M3Theme.interactiveSurface(
            context = this,
            bgColor = if (dateOnlySelected) scheme.primaryContainer else scheme.surfaceContainerHigh,
            radiusPx = dp(M3Shape.MEDIUM_DP).toFloat(),
            rippleColor = scheme.rippleOnSurface,
            focusStrokeColor = scheme.primary
        )
        profileDateOnlyModeLabel.setTextColor(if (dateOnlySelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)

        profileGpsAndDateModeChip.background = M3Theme.interactiveSurface(
            context = this,
            bgColor = if (!dateOnlySelected) scheme.primaryContainer else scheme.surfaceContainerHigh,
            radiusPx = dp(M3Shape.MEDIUM_DP).toFloat(),
            rippleColor = scheme.rippleOnSurface,
            focusStrokeColor = scheme.primary
        )
        profileGpsAndDateModeLabel.setTextColor(if (!dateOnlySelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant)

        val gpsVis = if (snapshot.gpsEnabled) View.VISIBLE else View.GONE
        profileGpsOnlyConnectedDivider.visibility = gpsVis
        profileGpsOnlyConnectedRow.visibility = gpsVis

        if (profileGpsOnlyConnectedSwitch.isChecked != snapshot.gpsOnlyWhenConnected) {
            profileGpsOnlyConnectedSwitch.isChecked = snapshot.gpsOnlyWhenConnected
        }

        // 6. Lista de revisões (só reconstrói se mudou)
        val scheduleSig = "${snapshot.firstServiceMonths}|${snapshot.alertLevel}|${snapshot.nextMilestoneKm}|" +
            snapshot.milestones.joinToString(",") { "${it.km}:${it.isCompleted}:${it.isCurrentTarget}" }
        if (scheduleSig != lastScheduleSignature) {
            lastScheduleSignature = scheduleSig
            profileScheduleListContainer.removeAllViews()
            snapshot.milestones.forEachIndexed { idx, milestone ->
                if (idx > 0) {
                    profileScheduleListContainer.addView(createHorizontalHairline())
                }
                profileScheduleListContainer.addView(createMilestoneRow(milestone, snapshot.alertLevel))
            }
        }
    }

    private fun formatRemainingDaysNatural(d: Int): String = when {
        d < 0 -> {
            val past = -d
            when {
                past == 1 -> "Venceu ontem"
                past < 30 -> "Venceu há $past dias"
                past in 30..59 -> "Venceu há 1 mês"
                else -> "Venceu há ${past / 30} meses"
            }
        }
        d == 0 -> "Vence hoje"
        d == 1 -> "Falta 1 dia"
        d < 30 -> "Faltam $d dias"
        d in 30..59 -> {
            val rem = d % 30
            when (rem) {
                0 -> "Falta 1 mês"
                1 -> "Falta 1 mês e 1 dia"
                else -> "Falta 1 mês e $rem dias"
            }
        }
        else -> {
            val months = d / 30
            val rem = d % 30
            when (rem) {
                0 -> "Faltam $months meses"
                1 -> "Faltam $months meses e 1 dia"
                else -> "Faltam $months meses e $rem dias"
            }
        }
    }

    private fun createMilestoneRow(milestone: ServiceMilestone, alertLevel: MaintenanceAlertLevel): LinearLayout {
        val rowBg = when {
            milestone.isCurrentTarget -> scheme.surfaceContainer
            else -> Color.TRANSPARENT
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = rowBg,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { openMilestoneActionDialog(milestone) }
        }

        val iconRes: Int
        val iconTint: Int
        when {
            milestone.isCompleted -> {
                iconRes = R.drawable.ic_check
                iconTint = scheme.tertiary
            }
            milestone.isCurrentTarget && alertLevel == MaintenanceAlertLevel.OVERDUE -> {
                iconRes = R.drawable.ic_warning
                iconTint = scheme.error
            }
            milestone.isCurrentTarget && alertLevel == MaintenanceAlertLevel.NEAR -> {
                iconRes = R.drawable.ic_warning
                iconTint = scheme.warning
            }
            milestone.isCurrentTarget -> {
                iconRes = R.drawable.ic_build_wrench
                iconTint = scheme.primary
            }
            else -> {
                iconRes = R.drawable.ic_build_wrench
                iconTint = scheme.onSurfaceVariant
            }
        }
        val leadIcon = M3Theme.makeTintedIcon(this, iconRes, 22, iconTint)
        (leadIcon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(14), 0)
        row.addView(leadIcon)

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        val statusSuffix = when {
            milestone.isCompleted -> " • Concluída"
            milestone.isCurrentTarget && alertLevel == MaintenanceAlertLevel.OVERDUE -> " • Vencida"
            milestone.isCurrentTarget && alertLevel == MaintenanceAlertLevel.NEAR -> " • Próxima"
            milestone.isCurrentTarget -> " • Atual"
            else -> ""
        }
        textCol.addView(TextView(this).apply {
            text = "${milestone.order}ª revisão • ${maintenanceManager.formatIntKm(milestone.km)} km$statusSuffix"
            M3Theme.applyType(
                this,
                14f,
                bold = true,
                color = if (milestone.isCompleted) scheme.tertiary else scheme.onSurface
            )
            fontFeatureSettings = "tnum"
        })
        textCol.addView(TextView(this).apply {
            text = "Prazo: ${milestone.timeRuleLabel}"
            M3Theme.applyType(this, 12f, bold = true, color = scheme.onSurfaceVariant)
            setPadding(0, dp(2), 0, 0)
        })
        textCol.addView(TextView(this).apply {
            text = milestone.summary
            M3Theme.applyType(this, 12f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        })
        row.addView(textCol)

        val trailing = M3Theme.makeTintedIcon(this, R.drawable.ic_chevron_right, 18, scheme.onSurfaceVariant)
        row.addView(trailing)
        return row
    }

    private fun openEditRiderNameDialog() {
        val currentName = preferences.getRiderName()
        openTextSettingDialog(
            title = "Nome do piloto",
            subtitle = "Exibido no seu perfil do RideNav Link.",
            fieldHint = "Seu nome ou apelido",
            initialValue = currentName,
            neutralText = "Limpar"
        ) { newName ->
            maintenanceManager.setRiderName(newName)
            toast(if (newName.isBlank()) "Nome do piloto removido" else "Nome salvo: $newName")
        }
    }

    private fun openEditOdometerDialog() {
        val snap = lastMaintenanceSnapshot ?: maintenanceManager.getSnapshot()
        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipToPadding = false
            setPadding(dp(2), dp(2), dp(2), dp(4))
        }
        scroll.addView(content)

        // Campo de quilometragem atual
        content.addView(TextView(this).apply {
            text = "Quilometragem atual do painel (km)"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(6))
        })
        val kmFieldRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            background = M3Theme.textFieldSurface(this@MainActivity, scheme, dp(12).toFloat())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }
        val kmInitial = if (snap.currentKm > 0.0) String.format(Locale.US, "%.1f", snap.currentKm) else ""
        val kmEdit = EditText(this).apply {
            setText(kmInitial)
            setSelection(kmInitial.length)
            hint = "Ex.: 4850.5"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setTextColor(scheme.onSurface)
            setHintTextColor(scheme.onSurfaceVariant)
            M3Theme.applyType(this, 16f, bold = false, color = scheme.onSurface)
            background = null
            setPadding(dp(14), dp(10), dp(14), dp(10))
            maxLines = 1
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        kmFieldRow.addView(kmEdit)
        content.addView(kmFieldRow)

        // Botões de passo inteiro rápido (-1 km e +1 km) dentro do diálogo
        val stepRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }
        val btnStepMinus = TextView(this).apply {
            text = "– 1 km"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurface)
            gravity = Gravity.CENTER
            minimumHeight = dp(40)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(8).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = scheme.outlineVariant,
                normalStrokeWidthPx = dp(1)
            )
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val rawText = kmEdit.text?.toString()?.trim() ?: ""
                val curVal = rawText.toDoubleOrNull() ?: 0.0
                val raw = (curVal + 0.5).toInt() - 1
                val nextVal = if (raw < 0) 0 else raw
                kmEdit.setText(nextVal.toString())
                kmEdit.setSelection(kmEdit.text.length)
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(4), 0)
            }
        }
        val btnStepPlus = TextView(this).apply {
            text = "+ 1 km"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSecondaryContainer)
            gravity = Gravity.CENTER
            minimumHeight = dp(40)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.secondaryContainer,
                radiusPx = dp(8).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val rawText = kmEdit.text?.toString()?.trim() ?: ""
                val curVal = rawText.toDoubleOrNull() ?: 0.0
                val nextVal = (curVal + 0.5).toInt() + 1
                kmEdit.setText(nextVal.toString())
                kmEdit.setSelection(kmEdit.text.length)
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(dp(4), 0, 0, 0)
            }
        }
        stepRow.addView(btnStepMinus)
        stepRow.addView(btnStepPlus)
        content.addView(stepRow)

        // Seletor de última revisão já feita
        content.addView(TextView(this).apply {
            text = "Última revisão já realizada"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(6))
        })
        var selectedLastCompleted = preferences.getCompletedServiceMilestones().maxOrNull() ?: 0
        val milestoneOptions = mutableListOf(0, 1000, 5000, 10000, 15000, 20000, 25000, 30000)
        if (selectedLastCompleted > 30000 && !milestoneOptions.contains(selectedLastCompleted)) {
            milestoneOptions.add(selectedLastCompleted)
        }
        val msScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isHorizontalFadingEdgeEnabled = true
            setFadingEdgeLength(dp(24))
            clipToPadding = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
        }
        val msRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            clipToPadding = false
            setPadding(dp(2), dp(2), dp(12), dp(2))
        }
        val msButtons = mutableListOf<Triple<Int, LinearLayout, TextView>>()
        val refreshMsChips = {
            for ((kmVal, chip, tv) in msButtons) {
                val sel = kmVal == selectedLastCompleted
                chip.background = M3Theme.interactiveSurface(
                    context = this,
                    bgColor = if (sel) scheme.secondaryContainer else scheme.surfaceContainer,
                    radiusPx = dp(18).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary,
                    normalStrokeColor = if (sel) 0 else scheme.outlineVariant,
                    normalStrokeWidthPx = if (sel) 0 else dp(1)
                )
                tv.setTextColor(if (sel) scheme.onSecondaryContainer else scheme.onSurfaceVariant)
            }
        }
        milestoneOptions.forEachIndexed { i, kmVal ->
            val tv = TextView(this).apply {
                text = if (kmVal == 0) "Nenhuma (0 km)" else "${maintenanceManager.formatIntKm(kmVal)} km"
                M3Theme.applyType(this, 13f, bold = true, color = scheme.onSurface)
                maxLines = 1
            }
            val chip = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                minimumHeight = dp(40)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { if (i < milestoneOptions.lastIndex) setMargins(0, 0, dp(8), 0) }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    selectedLastCompleted = kmVal
                    refreshMsChips()
                }
            }
            chip.addView(tv)
            msButtons.add(Triple(kmVal, chip, tv))
            msRow.addView(chip)
        }
        refreshMsChips()
        msScroll.addView(msRow)
        content.addView(msScroll)

        // Data base (última revisão ou compra 0 km)
        content.addView(TextView(this).apply {
            text = "Data da última revisão (ou retirada 0 km)"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(6))
        })
        var selectedDateMs = snap.baseDateMs
        val dateText = TextView(this).apply {
            text = if (selectedDateMs > 0L) maintenanceManager.formatDateShort(selectedDateMs) else "Toque para escolher a data"
            M3Theme.applyType(this, 14f, bold = true, color = scheme.onSurface)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
        }
        val datePickerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = scheme.surfaceContainer,
                radiusPx = dp(12).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = scheme.outlineVariant,
                normalStrokeWidthPx = dp(1)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                val cal = Calendar.getInstance().apply {
                    if (selectedDateMs > 0L) timeInMillis = selectedDateMs
                }
                DatePickerDialog(
                    this@MainActivity,
                    { _, y, m, d ->
                        val picked = Calendar.getInstance().apply {
                            set(y, m, d, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedDateMs = picked.timeInMillis
                        dateText.text = maintenanceManager.formatDateShort(selectedDateMs)
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
                ).apply {
                    datePicker.maxDate = System.currentTimeMillis()
                }.show()
            }
        }
        datePickerRow.addView(dateText)
        val dateIcon = M3Theme.makeTintedIcon(this, R.drawable.ic_edit, 18, scheme.onSurfaceVariant)
        datePickerRow.addView(dateIcon)
        content.addView(datePickerRow)

        // Prazo da 1ª revisão (1 mês vs 3 meses)
        content.addView(TextView(this).apply {
            text = "Prazo da 1ª revisão (1.000 km) no manual"
            M3Theme.applyRole(this, M3TypeRole.LABEL_MEDIUM, scheme.onSurfaceVariant)
            setPadding(0, 0, 0, dp(6))
        })
        var selectedFirstMonths = snap.firstServiceMonths
        val firstRow = createTwoColRow(bottomMarginDp = 0)
        val firstOne = createSegmentedChoiceChip("1 mês (padrão)", isLeft = true) {}
        val firstThree = createSegmentedChoiceChip("3 meses (novos)", isLeft = false) {}
        val syncFirstChips = {
            val apply = { chip: LinearLayout, tv: TextView, sel: Boolean ->
                chip.background = M3Theme.interactiveSurface(
                    context = this,
                    bgColor = if (sel) scheme.secondaryContainer else scheme.surfaceContainer,
                    radiusPx = dp(999).toFloat(),
                    rippleColor = scheme.rippleOnSurface,
                    focusStrokeColor = scheme.primary,
                    normalStrokeColor = if (sel) 0 else scheme.outlineVariant,
                    normalStrokeWidthPx = if (sel) 0 else dp(1)
                )
                tv.setTextColor(if (sel) scheme.onSecondaryContainer else scheme.onSurfaceVariant)
            }
            apply(firstOne.first, firstOne.second, selectedFirstMonths == 1)
            apply(firstThree.first, firstThree.second, selectedFirstMonths == 3)
        }
        firstOne.first.setOnClickListener {
            selectedFirstMonths = 1
            syncFirstChips()
        }
        firstThree.first.setOnClickListener {
            selectedFirstMonths = 3
            syncFirstChips()
        }
        syncFirstChips()
        firstRow.addView(firstOne.first)
        firstRow.addView(firstThree.first)
        content.addView(firstRow)

        val handle = createM3Dialog(
            title = "Ajustar odômetro e revisão",
            subtitle = "Sincronize com o painel real da moto para corrigir a estimativa do GPS.",
            content = scroll,
            neutralText = if (selectedDateMs > 0L) "Limpar data" else null,
            onNeutral = if (selectedDateMs > 0L) { dlg ->
                selectedDateMs = 0L
                dateText.text = "Toque para escolher a data"
                toast("Data removida — clique em Salvar para confirmar")
            } else null,
            confirmText = "Salvar"
        ) { dlg ->
            val raw = kmEdit.text?.toString()?.trim()?.replace(",", ".") ?: "0"
            val parsedKm = raw.toDoubleOrNull()
            if (parsedKm == null || parsedKm < 0.0) {
                toast("Informe uma quilometragem válida")
                return@createM3Dialog
            }
            maintenanceManager.configureOdometerAndSchedule(
                odometerKm = parsedKm,
                lastCompletedMilestoneKm = selectedLastCompleted,
                baseDateMs = selectedDateMs,
                firstServiceMonths = selectedFirstMonths
            )
            toast("Odômetro atualizado para ${maintenanceManager.formatDecimalKm(parsedKm)} km")
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    private fun openMilestoneActionDialog(milestone: ServiceMilestone) {
        val body = TextView(this).apply {
            text = if (milestone.isCompleted) {
                "A ${milestone.order}ª revisão (${maintenanceManager.formatIntKm(milestone.km)} km) já está marcada como concluída.\n\nItens: ${milestone.summary}"
            } else {
                "Deseja registrar a ${milestone.order}ª revisão (${maintenanceManager.formatIntKm(milestone.km)} km) como feita hoje? O prazo de 6 meses passará a contar a partir de hoje.\n\nItens: ${milestone.summary}"
            }
            M3Theme.applyRole(this, M3TypeRole.BODY_MEDIUM, scheme.onSurface)
            setLineSpacing(0f, 1.3f)
        }

        val handle = createM3Dialog(
            title = "${milestone.order}ª revisão • ${maintenanceManager.formatIntKm(milestone.km)} km",
            subtitle = "Regra Bajaj: ${milestone.timeRuleLabel}",
            content = body,
            cancelText = "Fechar",
            confirmText = if (milestone.isCompleted) "Desmarcar" else "Marcar como feita"
        ) { dlg ->
            if (milestone.isCompleted) {
                maintenanceManager.toggleMilestoneCompleted(milestone.km)
                toast("Revisão de ${maintenanceManager.formatIntKm(milestone.km)} km desmarcada")
            } else {
                maintenanceManager.registerServiceCompleted(milestone.km, System.currentTimeMillis())
                toast("Revisão de ${maintenanceManager.formatIntKm(milestone.km)} km registrada!")
            }
            dlg.dismiss()
        }
        handle.dialog.show()
    }

    // =========================================================================
    // 7. NAVEGAÇÃO M3 DOCKADA (2 MENUS: Cockpit e Perfil)
    // =========================================================================
    private fun buildDockedBottomNav(parent: FrameLayout) {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(scheme.surfaceContainer)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }
        }

        wrapper.addView(View(this).apply {
            setBackgroundColor(scheme.outlineVariant)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
        })

        val barRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            weightSum = 2.0f
            minimumHeight = dp(76)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        barRow.addView(createNavItem("Cockpit", R.drawable.ic_nav_dashboard, 0, isRail = false))
        barRow.addView(createNavItem("Perfil", R.drawable.ic_person, 1, isRail = false))
        wrapper.addView(barRow)

        bottomNavWrapper = wrapper
        parent.addView(wrapper)
    }

    private fun createNavItem(title: String, iconRes: Int, index: Int, isRail: Boolean): LinearLayout {
        val selected = index == activeTabIndex
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            minimumHeight = dp(56)
            minimumWidth = dp(56)
            setPadding(dp(4), dp(4), dp(4), dp(4))
            layoutParams = if (isRail) {
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, dp(4), 0, dp(10))
                }
            } else {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f)
            }
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = dp(16).toFloat(),
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            isSelected = selected
            contentDescription = title
        }
        navTabContainers.add(container)

        val pill = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = if (selected) M3Theme.roundedSurface(scheme.secondaryContainer, dp(16).toFloat()) else null
            layoutParams = LinearLayout.LayoutParams(dp(if (isRail) 56 else 64), dp(32))
        }
        navTabPills.add(pill)

        val icon = M3Theme.makeTintedIcon(
            this,
            iconRes,
            22,
            if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant
        )
        navTabIcons.add(icon)
        pill.addView(icon)
        container.addView(pill)

        val label = TextView(this).apply {
            text = title
            M3Theme.applyRole(
                this,
                M3TypeRole.LABEL_MEDIUM,
                if (selected) scheme.onSurface else scheme.onSurfaceVariant
            )
            gravity = Gravity.CENTER
            includeFontPadding = false
            setPadding(dp(2), dp(4), dp(2), 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        navTabLabels.add(label)
        container.addView(label)

        container.setOnClickListener {
            if (activeTabIndex != index) {
                switchTab(index)
            }
        }
        return container
    }

    private fun viewForTabIndex(index: Int): LinearLayout {
        return when (index) {
            0 -> tabCockpitContent
            else -> tabProfileContent
        }
    }

    private fun switchTab(newIndex: Int) {
        val currentView = viewForTabIndex(activeTabIndex)
        val nextView = viewForTabIndex(newIndex)

        activeTabIndex = newIndex
        applyTabSelectionUi(newIndex, animate = animationsEnabled)

        if (!isWideLayout && ::hudClusterCard.isInitialized) {
            hudClusterCard.visibility = if (newIndex == 1) View.GONE else View.VISIBLE
        }
        if (isWideLayout) {
            wideRightScrollView?.scrollTo(0, 0)
        } else if (::compactScrollView.isInitialized) {
            compactScrollView.scrollTo(0, 0)
        }

        currentView.animate().cancel()
        nextView.animate().cancel()

        if (!animationsEnabled) {
            currentView.visibility = View.GONE
            currentView.alpha = 1f
            currentView.translationY = 0f
            nextView.visibility = View.VISIBLE
            nextView.alpha = 1f
            nextView.translationY = 0f
            return
        }

        currentView.animate()
            .alpha(0f)
            .setDuration(90)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                currentView.visibility = View.GONE
                currentView.alpha = 1f

                nextView.visibility = View.VISIBLE
                nextView.alpha = 0f
                nextView.translationY = dp(8).toFloat()
                nextView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(170)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
            .start()
    }

    private fun applyTabSelectionUi(selectedIndex: Int, animate: Boolean) {
        for (i in navTabLabels.indices) {
            val selected = (i == selectedIndex)
            navTabContainers[i].isSelected = selected
            navTabLabels[i].setTextColor(if (selected) scheme.onSurface else scheme.onSurfaceVariant)
            M3Theme.applyType(navTabLabels[i], 12f, bold = selected)
            navTabIcons[i].imageTintList = ColorStateList.valueOf(
                if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant
            )

            val pill = navTabPills[i]
            if (selected) {
                pill.background = M3Theme.roundedSurface(scheme.secondaryContainer, dp(16).toFloat())
                if (animate) {
                    pill.scaleX = 0.86f
                    pill.animate()
                        .scaleX(1.0f)
                        .setDuration(180)
                        .setInterpolator(OvershootInterpolator(1.6f))
                        .start()
                } else {
                    pill.scaleX = 1.0f
                }
            } else {
                pill.background = null
                pill.scaleX = 1.0f
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun applyTactileFeedback(view: View) {
        if (!animationsEnabled) return
        view.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate()
                        .scaleX(0.98f)
                        .scaleY(0.98f)
                        .setDuration(80)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(150)
                        .setInterpolator(DecelerateInterpolator())
                        .start()
                }
            }
            false
        }
    }

    // =========================================================================
    // 8. CALLBACKS BLE & ATUALIZAÇÃO DO CLUSTER
    // =========================================================================
    private fun setupBleCallbacks() {
        bleManager.onStatusChanged = { msg ->
            runOnUiThread {
                updateStatusUi(msg)
                refreshPinnedBikeUi()
            }
        }

        bleManager.onScanStateChanged = { scanning ->
            runOnUiThread {
                updateScanButtonUi(scanning)
            }
        }

        bleManager.onDataRefreshed = { batt, sig, callInfo ->
            runOnUiThread {
                updateTelemetryUi(batt, sig, callInfo)
            }
        }

        bleManager.onNavigationUpdated = { snapshot ->
            runOnUiThread {
                updateClusterUi(snapshot)
            }
        }

        bleManager.onDiagnosticsUpdated = {
            runOnUiThread {
                refreshDiagnosticsUi()
            }
        }

        bleManager.onConnectionMetaChanged = {
            runOnUiThread {
                refreshPinnedBikeUi()
            }
        }

        maintenanceManager.onSnapshotUpdated = { snapshot ->
            runOnUiThread {
                refreshMaintenanceUi(snapshot)
            }
        }
    }

    private fun updateScanButtonUi(scanning: Boolean) {
        if (!::scanDevicesButtonLabel.isInitialized) return
        scanDevicesButtonLabel.text = if (scanning) "Buscando painel..." else "Buscar painel"
    }

    private fun updateStatusUi(msg: String) {
        val isConnected = bleManager.isConnected()
        val isError = !isConnected && (
            msg.contains("Falha", ignoreCase = true) ||
                msg.contains("desativado", ignoreCase = true) ||
                msg.contains("Permiss", ignoreCase = true)
            )
        val isActiveSearching = !isConnected && !isError && (
            bleManager.isScanning() ||
                bleManager.isConnecting() ||
                msg.contains("Buscando", ignoreCase = true) ||
                msg.contains("Conectando", ignoreCase = true) ||
                msg.contains("Reconectando", ignoreCase = true) ||
                msg.contains("Preparando", ignoreCase = true)
            )
        val isWaiting = !isConnected && !isError && !isActiveSearching && (
            bleManager.isPassiveWaiting() ||
                msg.contains("Aguardando", ignoreCase = true)
            )

        val (shortText, bgColor, fgColor, iconRes) = when {
            isConnected -> Quad("Conectado", scheme.tertiaryContainer, scheme.onTertiaryContainer, R.drawable.ic_bluetooth)
            isError -> Quad(
                if (msg.contains("Permiss", ignoreCase = true)) "Permissões" else "Offline",
                scheme.errorContainer,
                scheme.onErrorContainer,
                R.drawable.ic_call_end
            )
            isActiveSearching -> Quad(
                when {
                    msg.contains("Reconect", ignoreCase = true) -> "Reconectando"
                    msg.contains("Conectando", ignoreCase = true) || msg.contains("Preparando", ignoreCase = true) -> "Conectando"
                    else -> "Buscando"
                },
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                R.drawable.ic_bluetooth
            )
            isWaiting -> Quad("Aguardando", scheme.surfaceContainerHigh, scheme.onSurfaceVariant, R.drawable.ic_bluetooth)
            else -> Quad("Desconectado", scheme.surfaceContainerHigh, scheme.onSurfaceVariant, R.drawable.ic_bluetooth)
        }

        val visualKey = "$shortText|$bgColor|$fgColor|$iconRes"
        if (visualKey == lastStatusVisualKey) return
        lastStatusVisualKey = visualKey

        statusBadge.text = shortText
        statusBadge.setTextColor(fgColor)
        statusChipIcon.setImageResource(iconRes)
        statusChipIcon.imageTintList = ColorStateList.valueOf(fgColor)
        statusChipContainer.background = M3Theme.interactiveSurface(
            context = this,
            bgColor = bgColor,
            radiusPx = dp(999).toFloat(),
            rippleColor = scheme.rippleOnSurface,
            focusStrokeColor = scheme.primary,
            normalStrokeColor = if (isConnected || isActiveSearching || isError) 0 else scheme.outlineVariant,
            normalStrokeWidthPx = if (isConnected || isActiveSearching || isError) 0 else dp(1)
        )
    }

    private fun updateTelemetryUi(batt: Int, sig: Int, callInfo: String) {
        val clampedBatt = batt.coerceIn(0, 100)
        val clampedSig = sig.coerceIn(0, 4)
        val telemetryKey = "$clampedBatt|$clampedSig|$callInfo"
        if (telemetryKey == lastTelemetryUiKey) return
        lastTelemetryUiKey = telemetryKey

        battValueText.text = "$clampedBatt%"
        (battFillView.layoutParams as LinearLayout.LayoutParams).weight = clampedBatt.toFloat()
        (battEmptyView.layoutParams as LinearLayout.LayoutParams).weight = (100 - clampedBatt).toFloat()
        battFillView.requestLayout()

        val battColor = when {
            clampedBatt > 30 -> scheme.primary
            clampedBatt > 15 -> scheme.warning
            else -> scheme.error
        }
        battFillView.background = M3Theme.roundedSurface(battColor, dp(2).toFloat())
        battIcon.imageTintList = ColorStateList.valueOf(
            if (clampedBatt <= 30) battColor else scheme.onSurfaceVariant
        )

        signalValueText.text = "$clampedSig/4"
        signalIcon.imageTintList = ColorStateList.valueOf(
            if (clampedSig <= 1) scheme.warning else scheme.onSurfaceVariant
        )
        for (i in signalBars.indices) {
            val isActive = i < clampedSig
            signalBars[i].background = M3Theme.roundedSurface(
                if (isActive) scheme.primary else scheme.outlineVariant,
                dp(1).toFloat()
            )
        }

        val isBusy = callInfo.isNotEmpty() && !callInfo.equals("Livre", ignoreCase = true)
        callIcon.imageTintList = ColorStateList.valueOf(
            if (isBusy) scheme.error else scheme.onSurfaceVariant
        )
        callValueText.text = if (isBusy) callInfo else "Livre"
        callValueText.setTextColor(if (isBusy) scheme.error else scheme.onSurface)
        callStatusDot.background = M3Theme.roundedSurface(
            if (isBusy) scheme.error else scheme.outline,
            dp(4).toFloat()
        )

        if (isBusy) {
            hudCallerNameText.text = "Chamada: $callInfo"
            if (hudCallBanner.visibility != View.VISIBLE) {
                hudCallBanner.visibility = View.VISIBLE
                if (animationsEnabled) {
                    hudCallBanner.alpha = 0f
                    hudCallBanner.animate().alpha(1f).setDuration(180).start()
                } else {
                    hudCallBanner.alpha = 1f
                }
            }
        } else if (hudCallBanner.visibility == View.VISIBLE) {
            if (animationsEnabled) {
                hudCallBanner.animate().alpha(0f).setDuration(150).withEndAction {
                    hudCallBanner.visibility = View.GONE
                }.start()
            } else {
                hudCallBanner.visibility = View.GONE
            }
        }
    }

    private fun updateClusterUi(snapshot: NavigationSnapshot) {
        arrowBlinkAnimator?.cancel()

        if (!snapshot.isActive) {
            hudClusterCard.background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(M3Shape.EXTRA_LARGE_DP).toFloat()
            )
            hudClusterTag.setTextColor(scheme.onSurfaceVariant)
            hudArrowIcon.setImageResource(R.drawable.ic_arrow_straight)
            hudArrowIcon.imageTintList = ColorStateList.valueOf(scheme.onSurfaceVariant)
            hudArrowIcon.alpha = 1.0f
            hudDistanceValue.text = "--"
            hudDistanceValue.setTextColor(scheme.onSurface)
            hudDistanceUnit.text = ""
            hudDistanceUnit.setTextColor(scheme.primary)
            hudManeuverSubtext.text = "Sem rota ativa"
            hudManeuverSubtext.setTextColor(scheme.onSurfaceVariant)
            hudStreetIcon.imageTintList = ColorStateList.valueOf(scheme.onSurfaceVariant)
            hudStreetText.text = "Aguardando rota no Google Maps"
            hudStreetText.setTextColor(scheme.onSurface)

            hudSourceBadge.background = M3Theme.roundedSurface(scheme.surfaceContainerHighest, dp(M3Shape.FULL_DP).toFloat())
            hudSourceBadgeIcon.setImageResource(R.drawable.ic_map)
            hudSourceBadgeIcon.imageTintList = ColorStateList.valueOf(scheme.onSurfaceVariant)
            hudSourceBadgeText.text = "Inativo"
            hudSourceBadgeText.setTextColor(scheme.onSurfaceVariant)
            return
        }

        val distanceMeters = snapshot.distanceMeters
        if (distanceMeters >= 1000) {
            val km = distanceMeters / 1000.0
            hudDistanceValue.text = String.format(Locale.US, "%.1f", km)
            hudDistanceUnit.text = " km"
        } else {
            hudDistanceValue.text = distanceMeters.toString()
            hudDistanceUnit.text = " m"
        }

        val cleanStreet = snapshot.streetText.ifEmpty { "Rota em andamento" }
        hudStreetText.text = if (snapshot.totalDistanceMeters > distanceMeters && snapshot.totalDistanceMeters > 0) {
            val totalStr = if (snapshot.totalDistanceMeters >= 1000) {
                String.format(Locale.US, "%.1f km", snapshot.totalDistanceMeters / 1000.0)
            } else {
                "${snapshot.totalDistanceMeters} m"
            }
            "Faltam $totalStr • $cleanStreet"
        } else {
            cleanStreet
        }

        val isClockwiseRoundabout = snapshot.maneuverCode == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID ||
            snapshot.maneuverCode == BajajProtocol.ARROW_ROUNDABOUT_RIGHT_BLINK
        val visualPos = if (snapshot.roundaboutExit in 1..7) {
            if (isClockwiseRoundabout) 8 - snapshot.roundaboutExit else snapshot.roundaboutExit
        } else 4

        val roundaboutDirLabel = when (visualPos) {
            1 -> getString(R.string.roundabout_dir_1)
            2 -> getString(R.string.roundabout_dir_2)
            3 -> getString(R.string.roundabout_dir_3)
            4 -> getString(R.string.roundabout_dir_4)
            5 -> getString(R.string.roundabout_dir_5)
            6 -> getString(R.string.roundabout_dir_6)
            7 -> getString(R.string.roundabout_dir_7)
            else -> ""
        }
        val exitSuffix = if (snapshot.roundaboutExit in 1..7 && roundaboutDirLabel.isNotBlank()) " • $roundaboutDirLabel" else ""

        val roundaboutDrawable = when (visualPos) {
            1 -> R.drawable.ic_arrow_roundabout_pos1
            2 -> R.drawable.ic_arrow_roundabout_pos2
            3 -> R.drawable.ic_arrow_roundabout_pos3
            4 -> R.drawable.ic_arrow_roundabout_pos4
            5 -> R.drawable.ic_arrow_roundabout_pos5
            6 -> R.drawable.ic_arrow_roundabout_pos6
            7 -> R.drawable.ic_arrow_roundabout_pos7
            else -> R.drawable.ic_arrow_roundabout_pos4
        }
        val (iconRes, isBlink, description) = when (snapshot.maneuverCode) {
            BajajProtocol.ARROW_STRAIGHT_SOLID -> Triple(R.drawable.ic_arrow_straight, false, "Siga em linha reta")
            BajajProtocol.ARROW_STRAIGHT_BLINK -> Triple(R.drawable.ic_arrow_straight, true, "Atenção: siga em frente")
            BajajProtocol.ARROW_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_right, false, "Vire à direita")
            BajajProtocol.ARROW_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_right, true, "Entre à direita agora")
            BajajProtocol.ARROW_LEFT_SOLID -> Triple(R.drawable.ic_arrow_left, false, "Vire à esquerda")
            BajajProtocol.ARROW_LEFT_BLINK -> Triple(R.drawable.ic_arrow_left, true, "Entre à esquerda agora")
            BajajProtocol.ARROW_SLIGHT_LEFT_SOLID -> Triple(R.drawable.ic_arrow_slight_left, false, "Curva leve à esquerda")
            BajajProtocol.ARROW_SLIGHT_LEFT_BLINK -> Triple(R.drawable.ic_arrow_slight_left, true, "Entre leve à esquerda")
            BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_slight_right, false, "Curva leve à direita")
            BajajProtocol.ARROW_SLIGHT_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_slight_right, true, "Entre leve à direita")
            BajajProtocol.ARROW_FORK_LEFT_SOLID -> Triple(R.drawable.ic_arrow_fork_left, false, "Bifurcação à esquerda")
            BajajProtocol.ARROW_FORK_LEFT_BLINK -> Triple(R.drawable.ic_arrow_fork_left, true, "Pegue a bifurcação à esquerda")
            BajajProtocol.ARROW_FORK_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_fork_right, false, "Bifurcação à direita")
            BajajProtocol.ARROW_FORK_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_fork_right, true, "Pegue a bifurcação à direita")
            BajajProtocol.ARROW_RAMP_LEFT_SOLID -> Triple(R.drawable.ic_arrow_ramp_left, false, "Alça de acesso à esquerda")
            BajajProtocol.ARROW_RAMP_LEFT_BLINK -> Triple(R.drawable.ic_arrow_ramp_left, true, "Entre na alça à esquerda")
            BajajProtocol.ARROW_RAMP_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_ramp_right, false, "Alça / saída à direita")
            BajajProtocol.ARROW_RAMP_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_ramp_right, true, "Entre na saída à direita")
            BajajProtocol.ARROW_KEEP_LEFT_SOLID -> Triple(R.drawable.ic_arrow_slight_left, false, "Mantenha-se à esquerda")
            BajajProtocol.ARROW_KEEP_LEFT_BLINK -> Triple(R.drawable.ic_arrow_slight_left, true, "Mantenha-se à esquerda")
            BajajProtocol.ARROW_KEEP_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_slight_right, false, "Mantenha-se à direita")
            BajajProtocol.ARROW_KEEP_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_slight_right, true, "Mantenha-se à direita")
            BajajProtocol.ARROW_SHARP_LEFT_SOLID -> Triple(R.drawable.ic_arrow_sharp_left, false, "Curva acentuada à esquerda")
            BajajProtocol.ARROW_SHARP_LEFT_BLINK -> Triple(R.drawable.ic_arrow_sharp_left, true, "Curva acentuada à esquerda")
            BajajProtocol.ARROW_SHARP_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_sharp_right, false, "Curva acentuada à direita")
            BajajProtocol.ARROW_SHARP_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_sharp_right, true, "Curva acentuada à direita")
            BajajProtocol.ARROW_MERGE -> Triple(R.drawable.ic_arrow_merge, false, "Convergência na via")
            BajajProtocol.ARROW_UTURN_LEFT_SOLID -> Triple(R.drawable.ic_arrow_uturn, false, "Retorno à esquerda")
            BajajProtocol.ARROW_UTURN_LEFT_BLINK -> Triple(R.drawable.ic_arrow_uturn, true, "Faça o retorno à esquerda")
            BajajProtocol.ARROW_UTURN_RIGHT_SOLID -> Triple(R.drawable.ic_arrow_uturn_right, false, "Retorno à direita")
            BajajProtocol.ARROW_UTURN_RIGHT_BLINK -> Triple(R.drawable.ic_arrow_uturn_right, true, "Faça o retorno à direita")
            BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID -> Triple(roundaboutDrawable, false, "${getString(R.string.maneuver_roundabout_right)}$exitSuffix")
            BajajProtocol.ARROW_ROUNDABOUT_LEFT_BLINK -> Triple(roundaboutDrawable, true, "${getString(R.string.maneuver_roundabout_right)}$exitSuffix")
            BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID -> Triple(roundaboutDrawable, false, "${getString(R.string.maneuver_roundabout_left)}$exitSuffix")
            BajajProtocol.ARROW_ROUNDABOUT_RIGHT_BLINK -> Triple(roundaboutDrawable, true, "${getString(R.string.maneuver_roundabout_left)}$exitSuffix")
            BajajProtocol.ARROW_FERRY_SOLID -> Triple(R.drawable.ic_ferry, false, "Travessia de balsa")
            BajajProtocol.ARROW_FERRY_BLINK -> Triple(R.drawable.ic_ferry, true, "Embarque na balsa")
            BajajProtocol.ARROW_FERRY_TRAIN_SOLID -> Triple(R.drawable.ic_train, false, "Balsa / trem")
            BajajProtocol.ARROW_WRONG_WAY -> Triple(R.drawable.ic_wrong_way, false, "Recalculando / contramão")
            BajajProtocol.ARROW_DESTINATION_SOLID -> Triple(R.drawable.ic_flag_destination, false, "Você chegou ao destino")
            BajajProtocol.ARROW_DESTINATION_BLINK -> Triple(R.drawable.ic_flag_destination, true, "Chegando ao destino")
            else -> Triple(R.drawable.ic_arrow_straight, false, "Em deslocamento")
        }

        hudArrowIcon.setImageResource(iconRes)
        if (snapshot.isArrived) {
            hudClusterCard.background = M3Theme.roundedSurface(
                bgColor = scheme.tertiaryContainer,
                radiusPx = dp(M3Shape.EXTRA_LARGE_DP).toFloat()
            )
            hudClusterTag.setTextColor(scheme.onTertiaryContainer)
            hudArrowIcon.imageTintList = ColorStateList.valueOf(scheme.onTertiaryContainer)
            hudDistanceValue.setTextColor(scheme.onTertiaryContainer)
            hudDistanceUnit.setTextColor(scheme.onTertiaryContainer)
            hudManeuverSubtext.setTextColor(scheme.onTertiaryContainer)
            hudStreetIcon.imageTintList = ColorStateList.valueOf(scheme.onTertiaryContainer)
            hudStreetText.setTextColor(scheme.onTertiaryContainer)
            hudManeuverSubtext.text = "Você chegou ao destino"
        } else {
            hudClusterCard.background = M3Theme.roundedSurface(
                bgColor = scheme.surfaceContainerHigh,
                radiusPx = dp(M3Shape.EXTRA_LARGE_DP).toFloat()
            )
            hudClusterTag.setTextColor(scheme.onSurfaceVariant)
            val tintColor = when {
                snapshot.maneuverCode == BajajProtocol.ARROW_WRONG_WAY -> scheme.error
                isBlink -> scheme.warning
                else -> scheme.primary
            }
            hudArrowIcon.imageTintList = ColorStateList.valueOf(tintColor)
            hudDistanceValue.setTextColor(scheme.onSurface)
            hudDistanceUnit.setTextColor(scheme.primary)
            hudManeuverSubtext.setTextColor(scheme.onSurfaceVariant)
            hudStreetIcon.imageTintList = ColorStateList.valueOf(scheme.onSurfaceVariant)
            hudStreetText.setTextColor(scheme.onSurface)
            hudManeuverSubtext.text = description
        }

        val isMaps = snapshot.sourceLabel == "Google Maps" || snapshot.sourceLabel == "Maps + GPS"
        val badgeBg = when {
            snapshot.isArrived -> scheme.surface
            isMaps -> scheme.tertiaryContainer
            else -> scheme.primaryContainer
        }
        val badgeFg = when {
            snapshot.isArrived -> scheme.onSurface
            isMaps -> scheme.onTertiaryContainer
            else -> scheme.onPrimaryContainer
        }
        val badgeIcon = if (isMaps) R.drawable.ic_map else R.drawable.ic_nav_navigation
        hudSourceBadge.background = M3Theme.roundedSurface(badgeBg, dp(M3Shape.FULL_DP).toFloat())
        hudSourceBadgeIcon.setImageResource(badgeIcon)
        hudSourceBadgeIcon.imageTintList = ColorStateList.valueOf(badgeFg)
        hudSourceBadgeText.text = snapshot.sourceLabel
        hudSourceBadgeText.setTextColor(badgeFg)

        if (isBlink && animationsEnabled) {
            arrowBlinkAnimator = ObjectAnimator.ofFloat(hudArrowIcon, "alpha", 1f, 0.3f).apply {
                duration = 420
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
                start()
            }
        } else {
            hudArrowIcon.alpha = 1.0f
        }
    }

    // =========================================================================
    // 9. FÁBRICAS DE COMPONENTES MATERIAL 3
    // =========================================================================
    private fun createM3Button(
        btnText: String,
        iconRes: Int,
        bgColor: Int,
        contentColor: Int,
        rippleColor: Int,
        strokeColor: Int = 0,
        bottomMarginDp: Int = 12,
        onClick: () -> Unit
    ): LinearLayout {
        val btn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            minimumHeight = dp(48)
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = bgColor,
                radiusPx = dp(999).toFloat(),
                rippleColor = rippleColor,
                focusStrokeColor = scheme.primary,
                normalStrokeColor = strokeColor,
                normalStrokeWidthPx = if (strokeColor != 0) dp(1) else 0
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(bottomMarginDp)) }
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
        applyTactileFeedback(btn)

        val icon = M3Theme.makeTintedIcon(this, iconRes, 18, contentColor)
        (icon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(8), 0)
        btn.addView(icon)

        val tv = TextView(this).apply {
            text = btnText
            M3Theme.applyRole(this, M3TypeRole.LABEL_LARGE, contentColor)
            gravity = Gravity.CENTER
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        btn.addView(tv)
        return btn
    }

    private fun createListActionRow(
        title: String,
        subtitle: String,
        iconRes: Int,
        iconTint: Int,
        onClick: () -> Unit
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(60)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = M3Theme.interactiveSurface(
                context = this@MainActivity,
                bgColor = Color.TRANSPARENT,
                radiusPx = 0f,
                rippleColor = scheme.rippleOnSurface,
                focusStrokeColor = scheme.primary
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }

        val icon = M3Theme.makeTintedIcon(this, iconRes, 22, iconTint)
        (icon.layoutParams as LinearLayout.LayoutParams).setMargins(0, 0, dp(14), 0)
        row.addView(icon)

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f).apply {
                setMargins(0, 0, dp(8), 0)
            }
        }
        val titleTv = TextView(this).apply {
            text = title
            M3Theme.applyType(this, 15f, bold = true, color = scheme.onSurface)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        textCol.addView(titleTv)

        val subTv = TextView(this).apply {
            text = subtitle
            M3Theme.applyType(this, 13f, bold = false, color = scheme.onSurfaceVariant)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, dp(2), 0, 0)
        }
        textCol.addView(subTv)
        row.addView(textCol)

        val chevron = M3Theme.makeTintedIcon(this, R.drawable.ic_chevron_right, 18, scheme.onSurfaceVariant)
        row.addView(chevron)
        return row
    }

    private fun createTwoColRow(bottomMarginDp: Int = 8): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2.0f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(bottomMarginDp)) }
        }
    }

    private fun addSectionHeader(parent: LinearLayout, title: String): TextView {
        val tv = TextView(this).apply {
            text = title
            M3Theme.applyRole(this, M3TypeRole.TITLE_SMALL, scheme.onSurfaceVariant)
            setPadding(dp(4), dp(14), dp(4), dp(8))
        }
        M3Theme.markAccessibilityHeading(tv)
        parent.addView(tv)
        return tv
    }

    private fun createHorizontalHairline(): View {
        return View(this).apply {
            setBackgroundColor(M3Theme.withAlpha(scheme.outlineVariant, 0x55))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)).apply {
                setMargins(dp(16), 0, dp(16), 0)
            }
        }
    }

    private fun createVerticalHairline(): View {
        return View(this).apply {
            setBackgroundColor(scheme.outlineVariant)
            layoutParams = LinearLayout.LayoutParams(dp(1), dp(40))
        }
    }

    private fun dp(v: Int): Int = M3Theme.dp(this, v)

    private fun toast(m: String) {
        android.util.Log.d("RideNavUI", m)
    }

    private fun promptBatteryOptimizationOnce() {
        if (preferences.hasAskedBatteryOptimization()) return
        preferences.markAskedBatteryOptimization()
        openBatteryOptimizationSettings()
    }

    private fun openBatteryOptimizationSettings(openDetailsIfAlreadyIgnored: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val pm = getSystemService(PowerManager::class.java)
                if (pm != null && !pm.isIgnoringBatteryOptimizations(packageName)) {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                } else if (openDetailsIfAlreadyIgnored) {
                    toast("Otimização de bateria já desativada")
                    openAppDetailsSettings()
                } else {
                    toast("Otimização de bateria já desativada")
                }
            } catch (_: Exception) {
                openAppDetailsSettings()
            }
        }
    }

    private fun openAppDetailsSettings() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        } catch (_: Exception) {
            toast("Não foi possível abrir configurações do app")
        }
    }

    override fun onDestroy() {
        arrowBlinkAnimator?.cancel()
        bleManager.stopScan()
        bleManager.onStatusChanged = null
        bleManager.onScanStateChanged = null
        bleManager.onDataRefreshed = null
        bleManager.onNavigationUpdated = null
        bleManager.onDiagnosticsUpdated = null
        bleManager.onConnectionMetaChanged = null
        maintenanceManager.onSnapshotUpdated = null
        super.onDestroy()
    }

    // =========================================================================
    // 10. PERMISSÕES E BLUETOOTH SCANNER
    // =========================================================================
    private fun checkBlePermissions(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val scan = checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)
            val connect = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
            return scan == PackageManager.PERMISSION_GRANTED && connect == PackageManager.PERMISSION_GRANTED
        }
        val loc = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        return loc == PackageManager.PERMISSION_GRANTED
    }

    private fun requestBlePermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.ANSWER_PHONE_CALLS,
                Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.ANSWER_PHONE_CALLS,
                Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS
            )
        }
        requestPermissions(permissions, 101)
    }

    private fun requestCallAndContactPermissions() {
        requestPermissions(
            arrayOf(
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_CONTACTS
            ),
            102
        )
    }

    private fun requestSmsAndCallControlPermissions() {
        requestPermissions(
            arrayOf(
                Manifest.permission.ANSWER_PHONE_CALLS,
                Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS
            ),
            103
        )
    }

    private fun requestOdometerLocationPermission() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        requestPermissions(perms, 104)
    }

    private fun requestAlwaysLocationPermission() {
        if (!hasFineLocationPermission()) {
            requestOdometerLocationPermission()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackgroundLocationPermission()) {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                105
            )
            return
        }
        toast("Localização o tempo todo já está ativa")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        refreshDiagnosticsUi()

        if (requestCode == 104) {
            maintenanceManager.refreshTrackingAndNotify()
            refreshMaintenanceUi(maintenanceManager.getSnapshot())
            if (!maintenanceManager.hasLocationPermission()) {
                toast("Permissão de localização necessária para o odômetro GPS")
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasBackgroundLocationPermission()) {
                requestAlwaysLocationPermission()
            }
            return
        }

        if (requestCode == 105) {
            maintenanceManager.refreshTrackingAndNotify()
            refreshMaintenanceUi(maintenanceManager.getSnapshot())
            if (hasBackgroundLocationPermission()) {
                toast("Localização o tempo todo ativada!")
            } else {
                toast("Selecione 'Permitir o tempo todo' para manter o GPS ativo com a tela apagada")
            }
            return
        }

        if (requestCode == 102) {
            if (hasCallAndContactPermissions()) {
                toast("Permissões de chamadas e contatos concedidas")
            } else {
                toast("Libere Telefone, Registro de chamadas e Contatos nas configurações do app")
                openAppDetailsSettings()
            }
            return
        }

        if (requestCode == 103) {
            if (hasSmsAndCallControlPermissions()) {
                toast("Permissões de atendimento e SMS concedidas")
            } else {
                toast("Libere Telefone e SMS nas configurações do app")
                openAppDetailsSettings()
            }
            return
        }

        if (checkBlePermissions()) {
            maintenanceManager.refreshTrackingAndNotify()
            if (!bleManager.tryAutoConnectPinned(preferPassiveAutoConnect = true)) {
                startScan()
            }
        } else {
            updateStatusUi("Permissões necessárias")
            showDeviceEmptyState(
                message = "Permissões Bluetooth são necessárias para localizar o painel da moto.",
                actionLabel = "Conceder permissões"
            ) {
                requestBlePermissions()
            }
        }
        if (pendingGuidedOnboardingFlow || !MapsNotificationListener.isEnabledInSettings(this)) {
            rootLayout.post {
                continueGuidedPermissionPrompts()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_EXPORT_DEBUG_LOGS && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(DebugLogManager.readLogsText().toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                toast("Logs exportados com sucesso")
            } catch (e: Exception) {
                DebugLogManager.logError("APP", "Erro ao exportar logs para $uri", e)
                toast("Falha ao salvar arquivo de logs")
            }
        }
    }

    private fun startScan() {
        discoveredDevices.clear()
        showDeviceEmptyState(
            message = "Procurando painel da moto por perto...",
            isLoading = true
        )

        bleManager.startScan { device ->
            val addr = device.address ?: return@startScan
            if (!discoveredDevices.containsKey(addr)) {
                discoveredDevices[addr] = device
                runOnUiThread {
                    refreshDeviceListUi()
                    val name = device.name ?: ""
                    val isPinnedMatch = preferences.isPinned(addr)
                    val isDominar = name.contains("DOMINAR", ignoreCase = true) ||
                        name.contains("BAJAJ", ignoreCase = true)

                    if (!bleManager.isConnected() && !bleManager.isConnecting() &&
                        (isPinnedMatch || (preferences.getPinnedAddress() == null && isDominar))
                    ) {
                        bleManager.connect(device)
                    }
                }
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
