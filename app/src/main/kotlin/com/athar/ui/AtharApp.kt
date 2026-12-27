package com.athar.ui

import com.athar.core.designsystem.component.LocalStatusBarInset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.background
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import android.app.Activity
import android.content.ContextWrapper
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.athar.R
import com.athar.core.designsystem.component.AtharDock
import com.athar.core.designsystem.component.AtharDockItem
import com.athar.core.designsystem.component.AtharIcon
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.display.LocalDisplayCurrency
import com.athar.core.designsystem.display.LocalHijriEnabled
import com.athar.core.designsystem.theme.AtharTheme
import com.athar.feature.plan.PlanScreen
import com.athar.feature.settings.AccountsScreen
import com.athar.feature.settings.ActivityLogScreen
import com.athar.feature.settings.CategoriesScreen
import com.athar.feature.settings.RecurringRulesScreen
import com.athar.feature.settings.SettingsCategorizationScreen
import com.athar.feature.settings.SettingsImportExportScreen
import com.athar.feature.settings.SettingsMessagesScreen
import com.athar.feature.settings.SettingsScreen
import com.athar.feature.settings.SettingsViewModel
import com.athar.feature.settings.SmsAuditScreen
import com.athar.feature.settings.UserTemplatesScreen
import com.athar.feature.today.HistoryCategoryFilter
import com.athar.feature.today.HistoryScreen
import com.athar.feature.today.TodayScreen
import com.athar.feature.trends.TrendsScreen
import com.athar.ui.onboarding.OnboardingScreen
import com.athar.ui.onboarding.OnboardingViewModel

@Composable
fun AtharApp(widgetTarget: String? = null, onWidgetHandled: () -> Unit = {}) {
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val onboarded by onboardingViewModel.onboardingComplete.collectAsStateWithLifecycle()

    val appPrefs: AppPrefsViewModel = hiltViewModel()
    val hijriEnabled by appPrefs.hijriEnabled.collectAsStateWithLifecycle()
    val displayCurrency by appPrefs.displayCurrency.collectAsStateWithLifecycle()
    val appLocaleTag by appPrefs.appLocale.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    val onboardingSnapshot = onboarded
    val hijriSnapshot = hijriEnabled
    val currencySnapshot = displayCurrency
    val localeSnapshot = appLocaleTag
    if (onboardingSnapshot == null || hijriSnapshot == null || currencySnapshot == null || localeSnapshot == null) {
        StartupLoading()
        return
    }

    val startDestination = remember {
        if (onboardingSnapshot) Routes.Today else Routes.Onboarding
    }
    val navController = rememberNavController()
    val current by navController.currentBackStackEntryAsState()
    val routeName = current?.destination?.route.orEmpty()
    val isOnboarding = routeName.endsWith("Onboarding")
    androidx.compose.runtime.LaunchedEffect(widgetTarget, onboardingSnapshot, routeName) {
        if (widgetTarget == null || routeName.isEmpty()) return@LaunchedEffect
        if (!onboardingSnapshot || isOnboarding) {
            onWidgetHandled()
        } else if (widgetTarget == "trends") {
            if (!routeName.endsWith("Trends")) {
                navController.navigate(Routes.Trends) { popUpTo(Routes.Today) }
            }
            onWidgetHandled()
        } else if (!routeName.endsWith("Today")) {
            navController.popBackStack(Routes.Today, inclusive = false)
        }
    }
    val isSettingsArea = routeName.endsWith("Settings") ||
        routeName.endsWith("Categories") ||
        routeName.endsWith("SmsAudit") ||
        routeName.endsWith("ActivityLog") ||
        routeName.endsWith("UserTemplates") ||
        routeName.endsWith("RecurringRules") ||
        routeName.endsWith("Accounts") ||
        routeName.endsWith("History") ||
        routeName.endsWith("HistoryRepeatedBacklog") ||
        routeName.endsWith("SettingsMessages") ||
        routeName.endsWith("SettingsImportExport") ||
        routeName.endsWith("SettingsCategorization")
    // Pushed pages inside the settings area hide the dock (Aurum); the Settings root keeps it.
    val isSettingsPage = isSettingsArea && !routeName.endsWith("Settings")
    val theme = AtharTheme
    // Survives process death with Today's own one-shot gate so a restored request is never replayed
    // nor swallowed (both counters are saved together).
    var addRequest by rememberSaveable { mutableIntStateOf(0) }

    // Follow the resolved resources, including English selected through Android's per-app settings.
    val language = androidx.compose.ui.platform.LocalConfiguration.current.locales[0].language
    val layoutDirection = if (language == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    CompositionLocalProvider(
        LocalHijriEnabled provides hijriSnapshot,
        LocalDisplayCurrency provides currencySnapshot,
        LocalLayoutDirection provides layoutDirection,
    ) {
        Scaffold(
            topBar = {
                // Aurum: no ⋯ gear in the top bar — the dock carries Settings. The spacer keeps the
                // status-bar inset consumed for every screen exactly as the old top bar did.
                if (!isOnboarding) Spacer(Modifier.fillMaxWidth().statusBarsPadding())
            },
            bottomBar = {
                if (!isOnboarding && !isSettingsPage) {
                    AtharDock(
                        items = TopLevelTabs.map { AtharDockItem(it, tabIcon(it), tabLabel(it)) },
                        selectedKey = current.topLevelTabKey(),
                        onSelect = { key ->
                            // Do not save Settings/details as the restored leaf of a main tab.
                            while (navController.currentBackStackEntry.topLevelTabKey() == null &&
                                navController.previousBackStackEntry != null
                            ) {
                                if (!navController.popBackStack()) break
                            }
                            val route: Any = when (key) {
                                "today" -> Routes.Today
                                "trends" -> Routes.Trends
                                "plan" -> Routes.Plan
                                else -> Routes.Today
                            }
                            navController.navigate(route) {
                                popUpTo(Routes.Today) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onAdd = {
                            // The add sheet lives in Today; go there first if needed, then request it once.
                            if (current.topLevelTabKey() != "today") {
                                navController.navigate(Routes.Today) {
                                    popUpTo(Routes.Today) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            addRequest++
                        },
                        addLabel = stringResource(com.athar.core.designsystem.R.string.ds_add_transaction),
                        // Repeated gear taps must not stack duplicate Settings entries.
                        onSettings = { navController.navigate(Routes.Settings) { launchSingleTop = true } },
                        settingsLabel = stringResource(R.string.tab_settings),
                        settingsSelected = routeName.endsWith("Settings"),
                    )
                }
            },
        ) { padding: PaddingValues ->
            // Read the status-bar inset before `consumeWindowInsets` zeroes it inside the NavHost, so
            // surfaces like the Today canopy can draw behind the status bar.
            val density = LocalDensity.current
            val statusBarInset = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
            CompositionLocalProvider(LocalStatusBarInset provides statusBarInset) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                // WM085: ≤200ms ease-out per the motion lock — the library
                // default is a 700ms fade, which made tab switches feel slow.
                enterTransition = {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 180,
                            easing = CubicBezierEasing(0f, 0f, 0.2f, 1f),
                        ),
                    )
                },
                exitTransition = {
                    fadeOut(
                        animationSpec = tween(
                            durationMillis = 150,
                            easing = CubicBezierEasing(0f, 0f, 0.2f, 1f),
                        ),
                    )
                },
                popEnterTransition = {
                    fadeIn(
                        animationSpec = tween(
                            durationMillis = 180,
                            easing = CubicBezierEasing(0f, 0f, 0.2f, 1f),
                        ),
                    )
                },
                popExitTransition = {
                    fadeOut(
                        animationSpec = tween(
                            durationMillis = 150,
                            easing = CubicBezierEasing(0f, 0f, 0.2f, 1f),
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding),
            ) {
                composable<Routes.Onboarding> {
                    OnboardingScreen(
                        onFinished = {
                            navController.navigate(Routes.Today) {
                                popUpTo(Routes.Onboarding) { inclusive = true }
                            }
                        },
                    )
                }
                composable<Routes.Today> {
                    TodayScreen(
                        onOpenHistory = { navController.navigate(Routes.History) },
                        onOpenRepeatedBacklog = { navController.navigate(Routes.HistoryRepeatedBacklog) },
                        addRequest = addRequest,
                        widgetTransaction = widgetTarget?.takeIf { it.startsWith("pending:") }?.removePrefix("pending:"),
                        widgetReview = when (widgetTarget?.substringBefore(':')) {
                            "today" -> false
                            "pending" -> true
                            else -> null
                        },
                        onWidgetHandled = onWidgetHandled,
                        onOpenRecurring = { navController.navigate(Routes.RecurringRules) },
                    )
                }
                composable<Routes.Trends> { TrendsScreen() }
                composable<Routes.Plan> { PlanScreen() }
                composable<Routes.Settings> {
                    SettingsScreen(
                        onOpenCategories = { navController.navigate(Routes.Categories) },
                        onOpenSmsAudit = { navController.navigate(Routes.SmsAudit) },
                        onOpenActivityLog = { navController.navigate(Routes.ActivityLog) },
                        onOpenUserTemplates = { navController.navigate(Routes.UserTemplates) },
                        onOpenRecurringRules = { navController.navigate(Routes.RecurringRules) },
                        onOpenAccounts = { navController.navigate(Routes.Accounts) },
                        onOpenHistory = { navController.navigate(Routes.History) },
                        onOpenMessages = { navController.navigate(Routes.SettingsMessages) },
                        onOpenImportExport = { navController.navigate(Routes.SettingsImportExport) },
                        onOpenCategorization = { navController.navigate(Routes.SettingsCategorization) },
                        onApplyLocale = { tag ->
                            LocaleHelper.persist(context, tag)
                            activity?.recreate()
                        },
                    )
                }
                // Settings sub-pages slide in from the trailing edge (left in RTL), fade back out.
                val rtl = layoutDirection == LayoutDirection.Rtl
                val pushIn = { slideInHorizontally(tween(280, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))) { x -> if (rtl) -x else x } + fadeIn(tween(200)) }
                val pushOut = { slideOutHorizontally(tween(240, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))) { x -> if (rtl) -x else x } + fadeOut(tween(180)) }
                composable<Routes.SettingsMessages>(
                    enterTransition = { pushIn() },
                    popExitTransition = { pushOut() },
                ) {
                    SettingsMessagesScreen(
                        onBack = { navController.popBackStack() },
                        onOpenSmsAudit = { navController.navigate(Routes.SmsAudit) },
                        onOpenUserTemplates = { navController.navigate(Routes.UserTemplates) },
                        viewModel = navController.settingsAreaViewModel(it),
                    )
                }
                composable<Routes.SettingsImportExport>(
                    enterTransition = { pushIn() },
                    popExitTransition = { pushOut() },
                ) {
                    SettingsImportExportScreen(
                        onBack = { navController.popBackStack() },
                        viewModel = navController.settingsAreaViewModel(it),
                    )
                }
                composable<Routes.SettingsCategorization>(
                    enterTransition = { pushIn() },
                    popExitTransition = { pushOut() },
                ) {
                    SettingsCategorizationScreen(
                        onBack = { navController.popBackStack() },
                        viewModel = navController.settingsAreaViewModel(it),
                    )
                }
                composable<Routes.UserTemplates> {
                    UserTemplatesScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.RecurringRules> {
                    RecurringRulesScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.Accounts> {
                    AccountsScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.History> {
                    HistoryScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.HistoryRepeatedBacklog> {
                    HistoryScreen(
                        onBack = { navController.popBackStack() },
                        initialCategoryFilter = HistoryCategoryFilter.REPEATED_UNCATEGORIZED,
                        initialSelectionMode = true,
                    )
                }
                composable<Routes.Categories> {
                    CategoriesScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.SmsAudit> {
                    SmsAuditScreen(onBack = { navController.popBackStack() })
                }
                composable<Routes.ActivityLog> {
                    ActivityLogScreen(onBack = { navController.popBackStack() })
                }
            }
            }
        }
    }
}

@Composable
private fun StartupLoading() {
    val theme = AtharTheme
    Box(
        modifier = Modifier.fillMaxSize().background(theme.colors.parchment),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(
            text = stringResource(com.athar.R.string.app_name),
            style = theme.typography.title,
            color = theme.colors.muted,
        )
    }
}

/**
 * The Settings area's own ViewModel, scoped to the Settings back-stack entry. The pushed pages
 * (Messages · Import & export · Categorization) share it instead of each getting a fresh
 * `hiltViewModel()` for their own entry — so Back never cancels an in-flight import, backfill
 * or rescan, and every status surface reads the same source.
 */
@Composable
private fun NavHostController.settingsAreaViewModel(entry: NavBackStackEntry): SettingsViewModel {
    val owner = remember(entry) { getBackStackEntry(Routes.Settings) }
    return hiltViewModel(viewModelStoreOwner = owner)
}

/** Top-level destinations, in dock order (the “+” sits after the second). */
private val TopLevelTabs: List<String> = listOf("today", "trends", "plan")

private fun tabIcon(key: String): AtharIcon = when (key) {
    "trends" -> AtharIcon.Trends
    "plan" -> AtharIcon.Target
    else -> AtharIcon.Home
}

@Composable
private fun tabLabel(key: String): String = stringResource(
    when (key) {
        "trends" -> R.string.tab_trends
        "plan" -> R.string.tab_plan
        else -> R.string.tab_today
    },
)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun NavBackStackEntry?.topLevelTabKey(): String? {
    val route = this?.destination?.route.orEmpty()
    return when {
        route.endsWith("Today") -> "today"
        route.endsWith("Trends") -> "trends"
        route.endsWith("Plan") -> "plan"
        else -> null
    }
}
