package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ble.BleHardwareStatus
import com.example.ble.VeyraBleManager
import com.example.ble.VeyraBlePermissions
import com.example.data.local.DailyStreakTracker
import com.example.data.local.LocalAccountStore
import com.example.data.local.LocalAuthManager
import com.example.data.local.LocalMissionFeedRepository
import com.example.data.local.LocalThemePreferences
import com.example.data.local.ThemePrefsSnapshot
import com.example.data.local.db.VeyraLocalDatabase
import com.example.data.location.LocationTracker
import com.example.data.repository.RadarQuestRepository
import com.example.roulette.RouletteLocalStore
import com.example.roulette.RouletteStateManager
import com.example.roulette.RouletteTestScreen
import com.example.service.ProximityGuidanceService
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.RegistrationCelebrationHost
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.NearbyMissionPopupOverlay
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.OnboardingQuestOverlay
import com.example.ui.components.QueuedMissionPromptDialog
import com.example.ui.components.VeyraSplashScreen
import com.example.ui.screens.CustomizeStyleScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RadarHomeScreen
import com.example.ui.screens.SocialArenaScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.screens.StreakScreen
import com.example.ui.theme.RadarQuestTheme
import com.example.ui.viewmodel.RadarQuestViewModel
import com.example.util.HapticFeedbackHelper
import com.example.util.SafeRuntimeBootstrap
import com.example.util.VeyraNotificationManager
import com.example.veyra2.Veyra2TacticalScreen
import com.example.veyra2.Veyra2TacticalViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    // 1. Register global UncaughtExceptionHandler before super.onCreate / setContent
    SafeRuntimeBootstrap.installGlobalExceptionHandler(applicationContext)
    // 2. Initialize osmdroid safely into internal cacheDir without external storage permissions
    SafeRuntimeBootstrap.initOsmdroidSafely(applicationContext)

    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      AppNavigation()
    }
  }
}

@Composable
fun AppNavigation() {
  val context = LocalContext.current
  val navScope = rememberCoroutineScope()
  val authManager = remember(context) { LocalAuthManager(context.applicationContext) }
  val localPrefs = remember(context) { LocalThemePreferences(context.applicationContext) }
  val accountStore = remember(context) { LocalAccountStore(context.applicationContext) }
  val notificationManager = remember(context) { VeyraNotificationManager(context.applicationContext) }
  val localThemeSnapshot by localPrefs.prefsFlow.collectAsStateWithLifecycle(initialValue = ThemePrefsSnapshot())
  val authSession by authManager.sessionFlow.collectAsStateWithLifecycle()
  val savedUsernames by authManager.savedUsernamesFlow.collectAsStateWithLifecycle()

  var showSplash by rememberSaveable { mutableStateOf(true) }
  var registrationCelebrationKey by remember { mutableLongStateOf(0L) }
  var registrationCelebrationMsg by remember { mutableStateOf<String?>(null) }
  var registrationCelebrationTitle by remember { mutableStateOf("") }

  val handleSignOut: () -> Unit = {
    registrationCelebrationMsg = null
    navScope.launch {
      withContext(NonCancellable) {
        ProximityGuidanceService.stop(context.applicationContext)
        authManager.logout()
        localPrefs.clearAll()
        accountStore.clearSavedAccount(markExplicitlySignedOut = false)
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    val activeSession = authSession?.takeIf { it.isLoggedIn }
    val disableAuthTransition = localThemeSnapshot.animationTier == "low"
    AnimatedContent(
      targetState = activeSession,
      contentKey = { it?.username ?: "__auth__" },
      transitionSpec = {
        if (disableAuthTransition) {
          EnterTransition.None togetherWith ExitTransition.None
        } else {
          fadeIn(tween(180)) togetherWith fadeOut(tween(120))
        }
      },
      label = "authShellTransition",
    ) { session ->
      if (session != null) {
        val localUid = session.username
      val sessionKey = "local_${localUid}"
      key(sessionKey) {
        val viewModel: RadarQuestViewModel = viewModel(
          key = sessionKey,
          factory = viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY])
              val localDb = VeyraLocalDatabase.getInstance(app)
              val feedRepo = LocalMissionFeedRepository(
                dao = localDb.localMissionPostDao(),
                contributionDao = localDb.authorContributionDao(),
              )
              val streakTracker = DailyStreakTracker(app, localUid)
              RadarQuestViewModel(
                repository = RadarQuestRepository(
                  db = null,
                  localUserId = localUid,
                  localAccountStore = LocalAccountStore(app),
                ),
                localPrefs = LocalThemePreferences(app),
                currentUserId = localUid,
                defaultDisplayName = localUid,
                isLocalOfflineMode = true,
                savedAccountEmail = localUid,
                accountRole = session.role,
                accountRoleTitle = session.roleTitle,
                initialAccountXp = session.xp,
                initialAccountLevel = session.level,
                initialBonusLevels = session.bonusLevels,
                initialEquippedRouletteTitle = session.equippedRouletteTitle,
                initialUnlockedRouletteTitles = session.unlockedRouletteTitles,
                localMissionFeedRepository = feedRepo,
                onSyncSessionRole = { role, roleTitle -> authManager.updateActiveRole(role, roleTitle) },
                onSystemNotify = notificationManager::postNotification,
                dailyStreakTracker = streakTracker,
              )
            }
          },
        )
        MainAppShell(
          viewModel = viewModel,
          notificationManager = notificationManager,
          currentUserId = localUid,
          onSyncSessionStats = { xp, level, bonusLevels ->
            authManager.updateActiveStats(xp, level, bonusLevels)
          },
          onSyncSessionRouletteTitles = { equippedTitle, unlockedTitles ->
            authManager.updateActiveRouletteTitles(equippedTitle, unlockedTitles)
          },
          onSignOutRequested = handleSignOut,
        )
      }
    } else {
      RadarQuestTheme(
        themeMode = "dark",
        paletteKey = localThemeSnapshot.paletteKey,
        cornerStyle = localThemeSnapshot.cornerStyle,
      ) {
        AuthScreen(
          onLogin = { username, pin -> authManager.login(username, pin) },
          onRegister = { username, pin, inviteCode ->
            authManager.registerAccount(username, pin, inviteCode)
          },
          onRegistrationCelebration = { message, roleTitle ->
            registrationCelebrationKey += 1L
            registrationCelebrationMsg = message
            registrationCelebrationTitle = roleTitle
          },
          renderCelebrationOverlay = false,
          savedUsernames = savedUsernames,
          animationTier = localThemeSnapshot.animationTier,
        )
      }
    }
    }

    RegistrationCelebrationHost(
      triggerKey = registrationCelebrationKey,
      message = registrationCelebrationMsg,
      roleTitle = registrationCelebrationTitle,
      onDismiss = { registrationCelebrationMsg = null },
      animationTier = localThemeSnapshot.animationTier,
    )

    AnimatedVisibility(
      visible = showSplash,
      enter = EnterTransition.None,
      exit = if (disableAuthTransition) ExitTransition.None else fadeOut(tween(260)),
    ) {
      VeyraSplashScreen(
        onFinished = { showSplash = false },
      )
    }
  }
}

@Composable
private fun MainAppShell(
  viewModel: RadarQuestViewModel,
  notificationManager: VeyraNotificationManager,
  currentUserId: String,
  onSyncSessionStats: (xp: Long, level: Long, bonusLevels: Long) -> Unit,
  onSyncSessionRouletteTitles: (equippedTitle: String, unlockedTitles: List<String>) -> Unit,
  onSignOutRequested: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val locationTracker = remember(context) { LocationTracker(context) }
  val bleManager = remember(context) { VeyraBleManager(context.applicationContext) }
  val bleSnapshot by bleManager.snapshot.collectAsStateWithLifecycle()
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })
  var showStyleInProfile by remember { mutableStateOf(false) }
  var showNotificationsSheet by remember { mutableStateOf(false) }
  var radarModalDialogOpen by remember { mutableStateOf(false) }
  var showRouletteLab by remember { mutableStateOf(false) }
  var showVeyra2Tactical by remember { mutableStateOf(false) }
  var isMainRadarMapOpen by remember { mutableStateOf(false) }
  val veyra2ViewModel: Veyra2TacticalViewModel = viewModel(
    key = "veyra2_tactical_$currentUserId",
    factory = viewModelFactory {
      initializer {
        Veyra2TacticalViewModel(
          onSyncRewardsToProfile = { xpDelta, bonusLevels, titleReward ->
            viewModel.applyRouletteRewards(xpDelta, bonusLevels)
            if (!titleReward.isNullOrBlank()) {
              viewModel.claimRouletteTitle(titleReward)
            }
          },
          onClaimMainMission = { missionId ->
            viewModel.completeMissionFromTactical(missionId)
          },
          onPinMainMission = { missionId ->
            viewModel.acceptMission(missionId)
          },
          onSimulatedWalkGpsDelta = { dxMeters, dyMeters ->
            viewModel.simulateWalkDeltaMeters(dxMeters, dyMeters)
          },
        )
      }
    },
  )
  val rouletteStateManager: RouletteStateManager = viewModel(
    key = "roulette_lab_$currentUserId",
    factory = viewModelFactory {
      initializer {
        val profile = uiState.myProfile
        RouletteStateManager(
          localStore = RouletteLocalStore(context.applicationContext, currentUserId),
          initialUnlockedProfileTitles = profile?.unlockedRouletteTitles ?: emptyList(),
          initialEquippedTitle = profile?.equippedRouletteTitle.orEmpty(),
          initialMainLevel = profile?.level ?: 1L,
          initialMainXp = profile?.xp ?: 0L,
          onRewardEarned = { xpDelta, bonusLevelsDelta ->
            viewModel.applyRouletteRewards(xpDelta, bonusLevelsDelta)
          },
          onTitleClaimed = { title ->
            viewModel.claimRouletteTitle(title)
          },
          onTitleEquipped = { title ->
            viewModel.equipRouletteTitle(title)
          },
        )
      }
    },
  )
  val animationTier = uiState.settings.animationTier
  val disableAnimations = animationTier == "low"
  val gestureNavEnabled = uiState.settings.gestureNavEnabled

  val anyOverlayModalOpen = radarModalDialogOpen ||
    showNotificationsSheet ||
    showRouletteLab ||
    showVeyra2Tactical ||
    uiState.showOnboardingQuest ||
    uiState.queuedPromptMission != null

  LaunchedEffect(anyOverlayModalOpen) {
    viewModel.setHeavyMapUpdatesPaused(anyOverlayModalOpen)
  }

  val hasRealLocation = uiState.currentLocation != null ||
    ((uiState.myProfile?.latitude ?: 0.0) != 0.0 || (uiState.myProfile?.longitude ?: 0.0) != 0.0)
  val syncLat = uiState.currentLocation?.latitude ?: uiState.myProfile?.latitude?.takeIf { it != 0.0 } ?: 19.4326
  val syncLon = uiState.currentLocation?.longitude ?: uiState.myProfile?.longitude?.takeIf { it != 0.0 } ?: -99.1332
  LaunchedEffect(
    uiState.missions,
    syncLat,
    syncLon,
    hasRealLocation,
    uiState.activeAcceptedMissionId,
  ) {
    veyra2ViewModel.syncMainMapMissions(
      missions = uiState.missions,
      playerLat = syncLat,
      playerLon = syncLon,
      activeAcceptedMissionId = uiState.activeAcceptedMissionId,
      isRealGps = hasRealLocation,
    )
  }

  var lastHapticCelebrationId by remember { mutableLongStateOf(uiState.celebrationEventId) }
  LaunchedEffect(uiState.celebrationEventId) {
    if (uiState.celebrationEventId > lastHapticCelebrationId) {
      lastHapticCelebrationId = uiState.celebrationEventId
      HapticFeedbackHelper.performMissionVerified(context)
    }
  }

  LaunchedEffect(
    uiState.myProfile?.xp,
    uiState.myProfile?.level,
    uiState.myProfile?.bonusLevels,
    uiState.myProfile?.equippedRouletteTitle,
    uiState.myProfile?.unlockedRouletteTitles,
  ) {
    val prof = uiState.myProfile
    if (prof != null) {
      onSyncSessionStats(prof.xp, prof.level, prof.bonusLevels)
      onSyncSessionRouletteTitles(prof.equippedRouletteTitle, prof.unlockedRouletteTitles)
      rouletteStateManager.syncProfileSnapshot(
        mainLevel = prof.level,
        mainXp = prof.xp,
        equippedTitle = prof.equippedRouletteTitle,
        profileUnlockedTitles = prof.unlockedRouletteTitles,
      )
    }
  }

  val selectTab: (Int) -> Unit = { targetPage ->
    showStyleInProfile = false
    scope.launch {
      when (animationTier) {
        "low" -> pagerState.scrollToPage(targetPage)
        "medium" -> pagerState.animateScrollToPage(
          page = targetPage,
          animationSpec = androidx.compose.animation.core.tween(durationMillis = 160),
        )
        else -> pagerState.animateScrollToPage(targetPage)
      }
    }
  }

  val checkLocationPermission: () -> Boolean = {
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED
  }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    viewModel.setNotificationPermission(granted)
  }

  val requestNotificationPermissionIfNeeded: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      viewModel.setNotificationPermission(notificationManager.hasPermission())
    }
  }

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { grants ->
    val granted = grants.values.any { it }
    viewModel.setLocationPermission(granted)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationManager.hasPermission()) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  LaunchedEffect(Unit) {
    val locGranted = checkLocationPermission()
    val notifGranted = notificationManager.hasPermission()
    viewModel.setLocationPermission(locGranted)
    viewModel.setNotificationPermission(notifGranted)
    if (!locGranted) {
      locationPermissionLauncher.launch(
        arrayOf(
          Manifest.permission.ACCESS_FINE_LOCATION,
          Manifest.permission.ACCESS_COARSE_LOCATION,
        )
      )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val blePermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) {
    bleManager.refreshAndApply(restartAdvertising = true)
  }

  val bleSettingsLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) {
    bleManager.refreshAndApply(restartAdvertising = true)
  }

  val requestBlePermissions: () -> Unit = {
    blePermissionLauncher.launch(VeyraBlePermissions.requiredRuntimePermissions())
  }

  val openBluetoothOrLocationSettings: () -> Unit = {
    when (bleSnapshot.hardwareStatus) {
      BleHardwareStatus.BLUETOOTH_OFF -> {
        val requested = runCatching {
          bleSettingsLauncher.launch(VeyraBlePermissions.buildEnableBluetoothIntent())
          true
        }.getOrDefault(false)
        if (!requested) {
          runCatching { context.startActivity(VeyraBlePermissions.buildBluetoothSettingsIntent()) }
        }
      }
      BleHardwareStatus.LOCATION_REQUIRED_LEGACY -> {
        runCatching { context.startActivity(VeyraBlePermissions.buildLocationSettingsIntent()) }
      }
      BleHardwareStatus.PERMISSIONS_REQUIRED -> requestBlePermissions()
      else -> Unit
    }
  }

  DisposableEffect(lifecycleOwner, bleManager) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_START -> bleManager.setForeground(true)
        Lifecycle.Event.ON_STOP -> bleManager.setForeground(false)
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
      bleManager.setForeground(true)
    }
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      bleManager.release()
    }
  }

  LaunchedEffect(
    pagerState.currentPage,
    isMainRadarMapOpen,
    showVeyra2Tactical,
    uiState.isBroadcastingRadar,
    currentUserId,
    uiState.myProfile?.level,
    uiState.myProfile?.seekingHelp,
    uiState.activeAcceptedMissionId,
  ) {
    val radarOrMapActive = (pagerState.currentPage == 0 && isMainRadarMapOpen) || showVeyra2Tactical
    bleManager.updateRuntimeState(
      foreground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED),
      radarOrMapActive = radarOrMapActive,
      broadcastPresence = uiState.isBroadcastingRadar,
      userId = currentUserId,
      playerLevel = (uiState.myProfile?.level ?: 1L).toInt(),
      seekingHelp = uiState.myProfile?.seekingHelp == true,
      hasActiveMission = uiState.activeAcceptedMissionId != null,
    )
  }

  LaunchedEffect(uiState.hasLocationPermission) {
    if (uiState.hasLocationPermission) {
      locationTracker.observeLocationUpdates().collect { point ->
        viewModel.onLocationUpdated(point)
      }
    }
  }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  LaunchedEffect(
    uiState.activeAcceptedMission,
    uiState.hasLocationPermission,
    uiState.settings.notificationsEnabled,
  ) {
    val active = uiState.activeAcceptedMission
    if (active != null && uiState.hasLocationPermission && uiState.settings.notificationsEnabled) {
      ProximityGuidanceService.startForMission(
        context = context,
        missionId = active.mission.id,
        missionTitle = active.mission.title,
        latitude = active.mission.latitude,
        longitude = active.mission.longitude,
      )
    } else {
      ProximityGuidanceService.stop(context)
    }
  }

  val isExpandedWidth = LocalConfiguration.current.screenWidthDp >= 720
  val radiusPresets = remember { listOf(500L, 2000L, 5000L, 15000L) }

  RadarQuestTheme(
    themeMode = uiState.settings.themeMode,
    paletteKey = uiState.settings.paletteKey,
    cornerStyle = uiState.settings.cornerStyle,
  ) {
    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (isExpandedWidth && !gestureNavEnabled) {
          NavigationRail {
            NavigationRailItem(
              selected = pagerState.currentPage == 0,
              onClick = { selectTab(0) },
              icon = { Icon(if (pagerState.currentPage == 0) Icons.Rounded.Radar else Icons.Outlined.Radar, null) },
              label = { Text(stringResource(id = R.string.nav_radar)) },
            )
            NavigationRailItem(
              selected = pagerState.currentPage == 1,
              onClick = { selectTab(1) },
              icon = { Icon(if (pagerState.currentPage == 1) Icons.Rounded.AccountCircle else Icons.Outlined.AccountCircle, null) },
              label = { Text(stringResource(id = R.string.nav_profile)) },
            )
            NavigationRailItem(
              selected = pagerState.currentPage == 2,
              onClick = { selectTab(2) },
              icon = { Icon(if (pagerState.currentPage == 2) Icons.Rounded.PhotoLibrary else Icons.Outlined.PhotoLibrary, null) },
              label = { Text(stringResource(id = R.string.nav_social_feed)) },
            )
            NavigationRailItem(
              selected = pagerState.currentPage == 3,
              onClick = { selectTab(3) },
              icon = { Icon(if (pagerState.currentPage == 3) Icons.Rounded.Groups else Icons.Outlined.Groups, null) },
              label = { Text(stringResource(id = R.string.nav_social)) },
            )
            NavigationRailItem(
              selected = pagerState.currentPage == 4,
              onClick = { selectTab(4) },
              icon = {
                Icon(
                  if (pagerState.currentPage == 4) {
                    Icons.Rounded.LocalFireDepartment
                  } else {
                    Icons.Outlined.LocalFireDepartment
                  },
                  null,
                )
              },
              label = { Text(stringResource(id = R.string.nav_streak)) },
            )
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          BackHandler(enabled = pagerState.currentPage != 0 || showStyleInProfile) {
            if (showStyleInProfile) {
              showStyleInProfile = false
            } else {
              selectTab(0)
            }
          }

          HorizontalPager(
            state = pagerState,
            userScrollEnabled = gestureNavEnabled,
            modifier = Modifier.fillMaxSize(),
          ) { page ->
            when (page) {
              0 -> RadarHomeScreen(
                uiState = uiState,
                onRequestLocationPermission = {
                  locationPermissionLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                  )
                },
                onOpenNotifications = { showNotificationsSheet = true },
                onRefresh = { viewModel.refreshAll() },
                onToggleBroadcast = { viewModel.toggleBroadcast(it) },
                onToggleSeekingHelp = { viewModel.toggleSeekingHelp() },
                onCycleRadius = {
                  val cur = uiState.settings.searchRadiusMeters
                  val nextIdx = (radiusPresets.indexOf(cur) + 1) % radiusPresets.size
                  viewModel.saveThemeCustomization(searchRadiusMeters = radiusPresets[nextIdx])
                },
                onHelpPlayer = { viewModel.sendHelpToPlayer(it.profile) },
                onSendPulse = { viewModel.sendPlayPulse(it.profile) },
                onCompeteDuel = { target, mission ->
                  viewModel.createChallenge(
                    mode = "duel",
                    title = "Duelo vs ${target.profile.callsign}: ${mission.title}",
                    missionId = mission.id,
                    xpStake = mission.xpReward + 50L,
                  )
                },
                onPlayCoop = { target, mission ->
                  viewModel.createChallenge(
                    mode = "coop",
                    title = "Co-op con ${target.profile.callsign}: ${mission.title}",
                    missionId = mission.id,
                    xpStake = mission.xpReward + 40L,
                  )
                },
                onCreateMission = { title, desc, cat, xp, type, icon ->
                  viewModel.createCustomMission(title, desc, cat, xp, type, icon, 0)
                },
                onCreateTimedMission = { title, desc, cat, xp, type, icon, timeLimit ->
                  viewModel.createCustomMission(title, desc, cat, xp, type, icon, timeLimit)
                },
                onConfirmMissionPhoto = { mission, caption, base64, isPublic ->
                  viewModel.confirmMissionWithPhoto(mission, caption, base64, isPublic)
                },
                onCompleteMiniGame = { mission, caption, isPublic ->
                  viewModel.completeMiniGameMission(mission, caption, isPublic)
                },
                onAcceptMission = { viewModel.acceptMission(it) },
                onWaitMission = { viewModel.waitMission(it) },
                onRejectMission = { viewModel.rejectMission(it) },
                onCancelActiveMission = { viewModel.cancelActiveMission() },
                onRespawnRandomMissions = { viewModel.respawnRandomMissions() },
                onDialogVisibilityChanged = { radarModalDialogOpen = it },
                onOpenRouletteLab = { showRouletteLab = true },
                onOpenVeyra2Aiming = {
                  veyra2ViewModel.enterLandscapeAimingMode()
                  showVeyra2Tactical = true
                },
                bleSnapshot = bleSnapshot,
                onRequestBlePermissions = requestBlePermissions,
                onOpenBluetoothSettings = openBluetoothOrLocationSettings,
                onMainMapOpenChanged = { opened ->
                  isMainRadarMapOpen = opened
                },
                useExternalConfettiHost = true,
              )

              1 -> if (showStyleInProfile) {
                CustomizeStyleScreen(
                  uiState = uiState,
                  onSaveTheme = { mode, palette, radar, corner ->
                    viewModel.saveThemeCustomization(
                      themeMode = mode,
                      paletteKey = palette,
                      radarStyle = radar,
                      cornerStyle = corner,
                    )
                  },
                  onSaveAnimationTier = { tier ->
                    viewModel.saveThemeCustomization(animationTier = tier)
                  },
                  onToggleNotifications = { enabled ->
                    viewModel.saveThemeCustomization(notificationsEnabled = enabled)
                    if (enabled && !uiState.hasNotificationPermission) {
                      requestNotificationPermissionIfNeeded()
                    }
                  },
                  onToggleGestureNav = { enabled ->
                    viewModel.saveThemeCustomization(gestureNavEnabled = enabled)
                  },
                  onRequestNotificationPermission = requestNotificationPermissionIfNeeded,
                  onSaveProfile = { callsign, icon, colorHex, status, help ->
                    viewModel.updatePlayerProfile(
                      callsign = callsign,
                      avatarIcon = icon,
                      avatarColorHex = colorHex,
                      statusMessage = status,
                      seekingHelp = help,
                    )
                  },
                  onReopenOnboardingQuest = { viewModel.reopenOnboardingQuest() },
                  onSignOut = {
                    showStyleInProfile = false
                    onSignOutRequested()
                  },
                  onBack = { showStyleInProfile = false },
                )
              } else {
                ProfileScreen(
                  uiState = uiState,
                  onSaveProfile = { username, callsign, icon, colorHex, avatarB64, bannerB64, bannerPreset, status, help ->
                    viewModel.updatePlayerProfile(
                      username = username,
                      callsign = callsign,
                      avatarIcon = icon,
                      avatarColorHex = colorHex,
                      avatarPhotoBase64 = avatarB64,
                      bannerPhotoBase64 = bannerB64,
                      bannerPreset = bannerPreset,
                      statusMessage = status,
                      seekingHelp = help,
                    )
                  },
                  onQuickSelectPalette = { palette ->
                    viewModel.saveThemeCustomization(paletteKey = palette)
                  },
                  onOpenStyleCustomization = { showStyleInProfile = true },
                  onEquipRouletteTitle = { title ->
                    viewModel.equipRouletteTitle(title)
                  },
                  onOpenRoulette = { showRouletteLab = true },
                )
              }

              2 -> SocialFeedScreen(
                uiState = uiState,
                currentUserId = currentUserId,
                onRefresh = { viewModel.generateFreshLocalFeedMissions() },
                onCheerCompletion = { viewModel.cheerCompletion(it) },
                onPublishLocalMission = { title, desc, cat, xp, place ->
                  viewModel.publishLocalFeedMission(title, desc, cat, xp, place)
                },
                onGenerateLocalMissions = { viewModel.generateFreshLocalFeedMissions() },
                onOpenFeedMissionOnRadar = { post ->
                  viewModel.acceptMission(post.id)
                  selectTab(0)
                },
                onVerifyFeedMission = { post -> viewModel.verifyLocalFeedMission(post) },
                useExternalConfettiHost = true,
              )

              3 -> SocialArenaScreen(
                uiState = uiState,
                currentUserId = currentUserId,
                onRefresh = { viewModel.refreshAll() },
                onCreateChallenge = { mode, title, missionId, stake ->
                  viewModel.createChallenge(mode, title, missionId, stake)
                },
                onJoinChallenge = { viewModel.joinChallenge(it) },
                onAdvanceChallenge = { viewModel.completeChallengeStep(it) },
              )

              4 -> StreakScreen(
                uiState = uiState,
                currentUserId = currentUserId,
                onRefresh = { viewModel.refreshAll() },
                onGoToRadar = { selectTab(0) },
                onGoToSocialFeed = { selectTab(2) },
                onCheerPlayer = { player -> viewModel.sendHelpToPlayer(player) },
                onPulsePlayer = { player -> viewModel.sendPlayPulse(player) },
              )
            }
          }

          NearbyMissionPopupOverlay(
            popups = uiState.nearbyMissionPopups,
            disableAnimations = disableAnimations,
            onDismissPopup = { missionId -> viewModel.dismissNearbyMissionPopup(missionId) },
            modifier = Modifier.align(Alignment.TopCenter),
          )

          if (!isExpandedWidth) {
            if (disableAnimations) {
              if (!gestureNavEnabled) {
                FloatingBottomNavBar(
                  selectedTab = pagerState.currentPage,
                  disableAnimations = true,
                  animationTier = animationTier,
                  onSelectTab = selectTab,
                  modifier = Modifier.align(Alignment.BottomCenter),
                )
              }
            } else {
              androidx.compose.animation.AnimatedVisibility(
                visible = !gestureNavEnabled,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
              ) {
                FloatingBottomNavBar(
                  selectedTab = pagerState.currentPage,
                  disableAnimations = false,
                  animationTier = animationTier,
                  onSelectTab = selectTab,
                )
              }
            }
          }
          ConfettiCelebrationOverlay(
            triggerKey = uiState.celebrationEventId,
            disableAnimations = disableAnimations,
            animationTier = animationTier,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }

    if (showNotificationsSheet) {
      NotificationsSheet(
        notifications = uiState.notifications,
        hasSystemPermission = uiState.hasNotificationPermission,
        onDismiss = { showNotificationsSheet = false },
        onMarkAllRead = { viewModel.markAllNotificationsRead() },
        onRequestSystemPermission = requestNotificationPermissionIfNeeded,
      )
    }

    if (uiState.showOnboardingQuest) {
      OnboardingQuestOverlay(
        initialSettings = uiState.settings,
        onCompleteQuest = { playStyle, favCats, privacyComfort, pace, palette ->
          viewModel.completeOnboardingQuest(
            playStyle = playStyle,
            favoriteCategories = favCats,
            privacyComfort = privacyComfort,
            missionPace = pace,
            paletteKey = palette,
          )
        },
        onPreviewPalette = { palette ->
          viewModel.saveThemeCustomization(paletteKey = palette)
        },
      )
    }

    uiState.queuedPromptMission?.let { queued ->
      QueuedMissionPromptDialog(
        queuedMission = queued,
        remainingQueueCount = uiState.waitingMissionQueue.size,
        onAcceptNow = {
          viewModel.acceptMission(queued.mission.id)
          selectTab(0)
        },
        onReject = { viewModel.rejectMission(queued.mission.id) },
        onKeepWaiting = { viewModel.dismissQueuedPromptKeepWaiting() },
      )
    }

    if (showRouletteLab) {
      BackHandler {
        showRouletteLab = false
      }
      RouletteTestScreen(
        stateManager = rouletteStateManager,
        animationTier = animationTier,
        onClose = { showRouletteLab = false },
      )
    }

    if (showVeyra2Tactical) {
      Veyra2TacticalScreen(
        viewModel = veyra2ViewModel,
        onExitToMainMenu = { showVeyra2Tactical = false },
      )
    }
  }
}
