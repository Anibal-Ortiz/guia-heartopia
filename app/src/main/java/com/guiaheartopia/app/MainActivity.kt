package com.guiaheartopia.app

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.guiaheartopia.app.ads.AdConfig
import com.guiaheartopia.app.ads.DiscreteBanner
import com.guiaheartopia.app.ads.rememberAdsState
import com.guiaheartopia.app.data.AdRewardStore
import com.guiaheartopia.app.data.AdRewardState
import com.guiaheartopia.app.data.LicensePreferences
import com.guiaheartopia.app.data.LicenseState
import com.guiaheartopia.app.data.PolarLicenseRepository
import kotlinx.coroutines.launch
import com.guiaheartopia.app.data.GuideRepository
import com.guiaheartopia.app.data.AndroidContentLibrary
import com.guiaheartopia.app.data.AndroidContentStore
import com.guiaheartopia.app.data.ContentCheckStore
import com.guiaheartopia.app.data.ContentSignals
import com.guiaheartopia.app.data.ThemeMode
import com.guiaheartopia.app.data.ThemeModeStore
import com.guiaheartopia.app.data.UpdateNotesStore
import com.guiaheartopia.app.data.TutorialStart
import com.guiaheartopia.app.data.TutorialStore
import com.guiaheartopia.app.data.OverlayStore
import com.guiaheartopia.app.service.FloatingOverlayService
import com.guiaheartopia.app.domain.ContentDownloadProgress
import com.guiaheartopia.app.BuildConfig
import com.guiaheartopia.app.domain.ContentSyncMessages
import com.guiaheartopia.app.domain.ContentSyncResult
import com.guiaheartopia.app.domain.ContentUpdatePolicy
import com.guiaheartopia.app.domain.EventMode
import com.guiaheartopia.app.domain.EventSeason
import com.guiaheartopia.app.domain.ReminderPlan
import com.guiaheartopia.app.domain.checkOk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.guiaheartopia.app.reminders.ReminderScheduler
import com.guiaheartopia.app.ui.GuideUi
import com.guiaheartopia.app.ui.GuideViewModel
import com.guiaheartopia.app.ui.components.AdFreeStatusChip
import com.guiaheartopia.app.ui.components.PremiumStatusChip
import com.guiaheartopia.app.ui.components.AndroidRobotIcon
import com.guiaheartopia.app.ui.components.CozyMoonIcon
import com.guiaheartopia.app.ui.components.CozySettingsIcon
import com.guiaheartopia.app.ui.components.CozySunIcon
import com.guiaheartopia.app.ui.components.EventModeBackdrop
import com.guiaheartopia.app.ui.components.EventModeStrip
import com.guiaheartopia.app.ui.components.UpdateHeaderState
import com.guiaheartopia.app.ui.components.rememberMinuteTick
import com.guiaheartopia.app.ui.components.UpdateStatusIcon
import com.guiaheartopia.app.ui.components.WikiFanAppIcon
import com.guiaheartopia.app.R
import com.guiaheartopia.app.ui.components.NavItem
import com.guiaheartopia.app.ui.components.PixelNavBar
import com.guiaheartopia.app.ui.tutorial.LocalTutorialRegistry
import com.guiaheartopia.app.ui.tutorial.TutorialAnchor
import com.guiaheartopia.app.ui.tutorial.TutorialOverlay
import com.guiaheartopia.app.ui.tutorial.TutorialRegistry
import com.guiaheartopia.app.ui.tutorial.tutorialTarget
import com.guiaheartopia.app.ui.feedback.FeedbackMenu
import com.guiaheartopia.app.ui.guide.AnimalDetailScreen
import com.guiaheartopia.app.ui.guide.GuideScreen
import com.guiaheartopia.app.ui.hobbies.HobbiesScreen
import com.guiaheartopia.app.ui.home.HomeScreen
import com.guiaheartopia.app.ui.legal.openPrivacyPolicy
import com.guiaheartopia.app.ui.legal.openTerms
import com.guiaheartopia.app.ui.AppNavigation
import com.guiaheartopia.app.ui.NavigationPolicy
import com.guiaheartopia.app.ui.settings.SettingsScreen
import com.guiaheartopia.app.ui.updates.UpdateAvailableDialog
import com.guiaheartopia.app.ui.updates.PlayUpdateResult
import com.guiaheartopia.app.ui.updates.checkPlayUpdate
import com.guiaheartopia.app.ui.updates.openPlayStore
import com.guiaheartopia.app.ui.updates.UpdateNotesDialog
import com.guiaheartopia.app.ui.updates.updateNotesFor
import com.guiaheartopia.app.ui.theme.Cream
import com.guiaheartopia.app.ui.theme.Green
import com.guiaheartopia.app.ui.theme.GreenSoft
import com.guiaheartopia.app.ui.theme.EventThemeScope
import com.guiaheartopia.app.ui.theme.GuiaTheme
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Line
import com.guiaheartopia.app.ui.theme.Muted
import com.guiaheartopia.app.ui.theme.Paper
import com.guiaheartopia.app.ui.theme.PaperSubtle
import com.guiaheartopia.app.ui.weather.WeatherScreen
import com.guiaheartopia.app.ui.community.CommunityScreen
import com.guiaheartopia.app.ui.welcome.WelcomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkSystem = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        val statusStyle = if (darkSystem) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        val navStyle = if (darkSystem) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = statusStyle, navigationBarStyle = navStyle)
        val repository = GuideRepository(this)
        setContent {
            val vm: GuideViewModel = viewModel(factory = GuideViewModel.factory(repository, this))
            val ui by vm.ui.collectAsStateWithLifecycle()
            val licensePreferences = remember { LicensePreferences.get(this@MainActivity) }
            val licenseState by licensePreferences.stateFlow.collectAsStateWithLifecycle(LicenseState())
            val licenseRepository = remember { PolarLicenseRepository.get(this@MainActivity) }
            LaunchedEffect(Unit) { licenseRepository.validateLicenseSilently() }
            val themeMode by ThemeModeStore.observe(this@MainActivity)
                .collectAsStateWithLifecycle(ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }
            LaunchedEffect(darkTheme) {
                val statusStyle = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                val navStyle = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = statusStyle, navigationBarStyle = navStyle)
            }
            val lifecycleOwner = LocalLifecycleOwner.current
            // La cabecera muestra una única secuencia: contenido y Play se combinan
            // para no encadenar dos checks distintos antes de volver al logo.
            val contentBusy by ContentSignals.busy().collectAsStateWithLifecycle()
            val contentProgress by ContentSignals.progress().collectAsStateWithLifecycle()
            val contentFailed by ContentSignals.failed().collectAsStateWithLifecycle()
            var contentCheckFinished by remember { mutableStateOf(false) }
            var contentWasBusy by remember { mutableStateOf(false) }
            LaunchedEffect(contentBusy) {
                if (contentBusy) {
                    contentWasBusy = true
                    contentCheckFinished = false
                } else if (contentWasBusy) {
                    contentWasBusy = false
                    contentCheckFinished = true
                }
            }
            fun checkContentUpdates(force: Boolean = false) {
                if (ContentSignals.busy().value) return
                if (!force) {
                    val last = AndroidContentStore.lastAttemptMillis(this@MainActivity)
                    if (!ContentUpdatePolicy.isDue(last, System.currentTimeMillis())) {
                        contentCheckFinished = true
                        return
                    }
                }
                contentCheckFinished = false
                lifecycleScope.launch {
                    ContentSignals.setBusy(true)
                    try {
                        val report = withContext(Dispatchers.IO) {
                            AndroidContentStore.syncNow(this@MainActivity) {
                                ContentSignals.setProgress(it)
                            }
                        }
                        ContentCheckStore.record(this@MainActivity, report, System.currentTimeMillis())
                        if (report.result == ContentSyncResult.APPLIED) {
                            ContentSignals.note(this@MainActivity)
                        }
                        if (report.result.checkOk) {
                            ContentSignals.noteCheckOk()
                        }
                        if (report.result == ContentSyncResult.APPLIED ||
                            report.result == ContentSyncResult.UNCHANGED
                        ) {
                            ContentSignals.emitSyncResult(report.result)
                        }
                        ContentSignals.setFailed(!report.result.checkOk)
                        if (!report.result.checkOk) {
                            Toast.makeText(
                                this@MainActivity,
                                ContentSyncMessages.message(report),
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    } catch (_: Exception) {
                        ContentSignals.setFailed(true)
                    } finally {
                        ContentSignals.setBusy(false)
                        ContentSignals.setProgress(null)
                        contentCheckFinished = true
                    }
                }
            }
            LaunchedEffect(Unit) { checkContentUpdates(force = true) }
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        com.guiaheartopia.app.ads.NavAdStore.completeSession(this@MainActivity)
                    }
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.refreshDay()
                        // Buscar actualizaciones en cada apertura de la app (sin intervalo de 12 h).
                        checkContentUpdates(force = true)
                        ContentSignals.note(this@MainActivity)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            val ads = rememberAdsState(
                this,
                ui.ready && ui.profile.onboarded && licenseState.loaded && !licenseState.isPro,
            )
            val adRewards by AdRewardStore.observe(this).collectAsStateWithLifecycle(AdRewardState())
            // Un solo despertar al vencer el beneficio: mantiene banner y navegación
            // sincronizados sin reevaluar el reloj en toda la pantalla cada 30 s.
            var adFreeClock by remember { mutableLongStateOf(System.currentTimeMillis()) }
            LaunchedEffect(adRewards.adFreeUntilMillis) {
                adFreeClock = System.currentTimeMillis()
                val wait = adRewards.adFreeUntilMillis - adFreeClock
                if (wait > 0L) {
                    delay(wait + 1_000L)
                    adFreeClock = System.currentTimeMillis()
                }
            }
            val suppressAds = !adRewards.loaded ||
                adRewards.adFreeUntilMillis > adFreeClock ||
                licenseState.isPro
            val adFreeActive = adRewards.loaded && adRewards.adFreeUntilMillis > adFreeClock
            // `updateNotesActive` es un `mutableStateOf` LOCAL, no una Flow reactiva:
            // se decide UNA VEZ leyendo el estado ANTES de registrar la ejecución,
            // porque `markRun` escribe `lastRun = currentVersionCode` y rompería
            // la condición `lastRun < currentVersionCode`.
            var updateNotesActive by remember { mutableStateOf(false) }
            var updateNotesDecided by remember { mutableStateOf(false) }
            val updateNotesSeen by UpdateNotesStore.observeSeen(
                this@MainActivity,
                BuildConfig.VERSION_CODE,
            )
                .collectAsStateWithLifecycle(initialValue = true)
            // TUTORIAL real (interactivo) es INDEPENDIENTE de las notas de actualización.
            // `tutorialStart` viene de TutorialStore: instalación nueva => tutorial completo
            // (Full); actualización con una versión anterior ya vista => mini tutorial solo
            // de novedades (News). `tutorialManual` permite "Repetir tutorial" (completo).
            val tutorialStart by TutorialStore.observeStart(this@MainActivity)
                .collectAsStateWithLifecycle(initialValue = TutorialStart.None)
            var tutorialManual by remember { mutableStateOf(false) }
            val tutorialActive = tutorialManual || tutorialStart == TutorialStart.Full
            val newsTutorialPending = tutorialStart == TutorialStart.News
            val tutorialRegistry = remember { TutorialRegistry() }
            val tutorialAdSteps = !licenseState.isPro && adRewards.loaded
            fun setUpdateNotesSeen(versionCode: Int) {
                lifecycleScope.launch { UpdateNotesStore.setSeen(this@MainActivity, versionCode) }
            }

            // Registrar la versión que está ejecutándose (fresca o actualizada),
            // pero decidir antes si se deben mostrar las notas.
            LaunchedEffect(BuildConfig.VERSION_CODE) {
                val shouldShow = UpdateNotesStore.shouldShow(
                    this@MainActivity,
                    BuildConfig.VERSION_CODE,
                )
                updateNotesActive = shouldShow
                UpdateNotesStore.markRun(this@MainActivity, BuildConfig.VERSION_CODE)
                updateNotesDecided = true
            }

            // ---------- Overlay flotante persistente ----------
            // El permiso se pide desde los interruptores de Ajustes. Aquí solo se arranca o
            // detiene el servicio, y se vuelve a revisar al regresar a la app (por ejemplo,
            // después de conceder el permiso en los ajustes del sistema).
            val overlayEnabled by OverlayStore.observeEnabled(
                this@MainActivity,
            )
                .collectAsStateWithLifecycle(initialValue = false)

            androidx.lifecycle.compose.LifecycleResumeEffect(overlayEnabled) {
                if (overlayEnabled) {
                    FloatingOverlayService.start(this@MainActivity)
                } else {
                    FloatingOverlayService.stop(this@MainActivity)
                }
                onPauseOrDispose { }
            }
            // --------------------------------------------------

            LaunchedEffect(licenseState.isPro) {
                ads.setPro(licenseState.isPro)
            }
            LaunchedEffect(suppressAds) {
                ads.setAdFree(suppressAds)
            }
            LaunchedEffect(ui.profile) {
                if (ui.ready && ui.profile.onboarded) ReminderScheduler.sync(this@MainActivity, ui.profile)
            }
            val currentProfile = androidx.compose.runtime.rememberUpdatedState(ui.profile)
            LaunchedEffect(Unit) {
                com.guiaheartopia.app.data.ContentSignals.syncResults().collect { result ->
                    if (result == ContentSyncResult.APPLIED || result == ContentSyncResult.UNCHANGED) {
                        ReminderScheduler.sync(this@MainActivity, currentProfile.value)
                    }
                }
            }
            // La cabecera refleja solo la actualización del repositorio de contenido.
            // Play se consulta aparte y, si hay versión nueva, se avisa con su diálogo;
            // un fallo de Play (APK instalado a mano) no pinta el reintentar.
            var playResult by remember { mutableStateOf<PlayUpdateResult?>(null) }
            var playAttempt by remember { mutableStateOf(0) }
            fun runUpdateCheck() {
                playAttempt += 1
                val attempt = playAttempt
                playResult = null
                checkPlayUpdate(this@MainActivity) { result ->
                    if (attempt == playAttempt) {
                        playResult = result
                    }
                }
            }
            LaunchedEffect(Unit) { runUpdateCheck() }
            val updateChecking = contentBusy || contentProgress != null || !contentCheckFinished
            val updateFailed = !updateChecking && contentFailed
            var showUpdateOk by remember { mutableStateOf(false) }
            LaunchedEffect(updateChecking, updateFailed) {
                if (!updateChecking && !updateFailed) {
                    showUpdateOk = true
                    delay(1_500)
                    showUpdateOk = false
                } else {
                    showUpdateOk = false
                }
            }
            val headerUpdateState = when {
                updateChecking -> UpdateHeaderState.CHECKING
                updateFailed -> UpdateHeaderState.FAILED
                showUpdateOk -> UpdateHeaderState.OK
                else -> null
            }
            GuiaTheme(darkTheme = darkTheme) {
                val darkUi = darkTheme
                // Misma textura de papel en ambos temas; la versión oscura conserva el
                // grano original con el tono dark, en vez de un fondo plano de un color.
                val paper = ImageBitmap.imageResource(
                    if (darkUi) R.drawable.papel_textura_dark else R.drawable.papel_textura,
                )
                val paperBrush = remember(paper) {
                    ShaderBrush(ImageShader(paper, TileMode.Repeated, TileMode.Repeated))
                }
                // Política y términos se abren en la web: se actualizan sin publicar un APK.
                val openPrivacy: () -> Unit = { openPrivacyPolicy(this@MainActivity) }
                val openTerms: () -> Unit = { openTerms(this@MainActivity) }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .background(paperBrush),
                ) {
                when {
                    !ui.ready -> Box(Modifier.fillMaxSize())
                    !ui.profile.onboarded -> Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
                        WelcomeScreen(
                            initial = ui.profile,
                            onContinue = vm::completeOnboarding,
                            onPrivacy = openPrivacy,
                            onTerms = openTerms,
                        )
                    }
                    else -> CompositionLocalProvider(
                        LocalTutorialRegistry provides tutorialRegistry,
                    ) {
                        AppScaffold(
                            ui = ui,
                            vm = vm,
                            ads = ads,
                            adRewards = adRewards,
                            adFreeActive = adFreeActive,
                            isPro = licenseState.isPro,
                            suppressAds = suppressAds,
                            adsMode = ads.state.mode,
                            adsStatus = ads.state.status,
                            privacyOptions = ads.state.privacyOptionsRequired,
                            onPrivacy = openPrivacy,
                            onTerms = openTerms,
                            onAdPrivacy = ads::showPrivacyOptions,
                            themeMode = themeMode,
                            onThemeMode = { mode ->
                                lifecycleScope.launch { ThemeModeStore.set(this@MainActivity, mode) }
                            },
                            updateStatus = headerUpdateState,
                            updatePercent = contentProgress?.let { contentPercent(it) },
                            onRetryUpdate = {
                                checkContentUpdates(force = true)
                            },
                            // TUTORIAL real (interactivo)
                            tutorialActive = tutorialActive,
                            showTutorialAdSteps = tutorialAdSteps,
                            onTutorialFinish = {
                                tutorialManual = false
                                lifecycleScope.launch { TutorialStore.setSeen(this@MainActivity, true) }
                            },
                            onRepeatTutorial = {
                                // "Repetir tutorial" => lanzar el TUTORIAL, no las notas.
                                tutorialManual = true
                                lifecycleScope.launch { TutorialStore.setSeen(this@MainActivity, false) }
                            },
                            // NOTAS DE ACTUALIZACIÓN (Inryukan) independientes
                            updateNotesActive = updateNotesActive,
                            updateNotesDecided = updateNotesDecided,
                            newsTutorialPending = newsTutorialPending,
                            onUpdateNotesDismiss = {
                                setUpdateNotesSeen(BuildConfig.VERSION_CODE)
                                updateNotesActive = false
                            },
                            onRepeatUpdateNotes = {
                                // Forzar el mensaje de actualización una vez para verlo.
                                updateNotesActive = true
                            },
                            onTabBounds = { route, rect ->
                                when (route) {
                                    "aficiones" -> tutorialRegistry.update(
                                        TutorialAnchor.NavAficiones,
                                        rect,
                                    )
                                    "comunidad" -> tutorialRegistry.update(
                                        TutorialAnchor.NavComunidad,
                                        rect,
                                    )
                                }
                            },
                        )
                    }
                }

                // Play Store update dialog should show regardless of update notes seen state
                if (playResult == PlayUpdateResult.AVAILABLE && ui.ready && ui.profile.onboarded) {
                    UpdateAvailableDialog(
                        onDismiss = { playResult = null },
                        onUpdate = {
                            openPlayStore(this@MainActivity)
                            playResult = null
                        },
                    )
                }
            }
        }
    }
}
}

@Composable
private fun AppScaffold(
    ui: GuideUi,
    vm: GuideViewModel,
    ads: com.guiaheartopia.app.ads.AdsController,
    adRewards: AdRewardState,
    adFreeActive: Boolean,
    isPro: Boolean,
    suppressAds: Boolean,
    adsMode: com.guiaheartopia.app.ads.AdsMode,
    adsStatus: String,
    privacyOptions: Boolean,
    onPrivacy: () -> Unit,
    onTerms: () -> Unit,
    onAdPrivacy: () -> Unit,
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    updateStatus: UpdateHeaderState?,
    updatePercent: Int?,
    onRetryUpdate: () -> Unit,
    tutorialActive: Boolean = false,
    showTutorialAdSteps: Boolean = false,
    onTutorialFinish: () -> Unit = {},
    onTabBounds: ((route: String, rect: Rect) -> Unit)? = null,
    onRepeatTutorial: () -> Unit = {},
    // Notas de actualización (Inryukan) independientes del tutorial
    updateNotesActive: Boolean = false,
    updateNotesDecided: Boolean = true,
    newsTutorialPending: Boolean = false,
    onUpdateNotesDismiss: () -> Unit = {},
    onRepeatUpdateNotes: () -> Unit = {},
) {
    val context = LocalContext.current
    val tutorialRegistry = LocalTutorialRegistry.current ?: remember { TutorialRegistry() }
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()
    // Tutorial corto de novedades: sigue a las notas de actualización, en modo chat con Inryukan.
    var newsTutorialActive by rememberSaveable { mutableStateOf(false) }
    // Actualización con el tutorial ya visto: si las notas no se muestran (o ya se cerraron),
    // se lanza el mini tutorial de novedades sin volver a mostrar el tutorial completo.
    LaunchedEffect(newsTutorialPending, updateNotesDecided, updateNotesActive, tutorialActive) {
        if (newsTutorialPending && updateNotesDecided && !updateNotesActive && !tutorialActive) {
            newsTutorialActive = true
        }
    }
    val showBanner = !tutorialActive && !newsTutorialActive && ads.state.canShowBanner(suppressAds)
    var themeFlash by remember { mutableStateOf(false) }
    LaunchedEffect(themeFlash) {
        if (themeFlash) {
            delay(700)
            themeFlash = false
        }
    }
    fun cycleTheme() {
        val next = when (themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        val label = when (next) {
            ThemeMode.SYSTEM -> "Modo del sistema"
            ThemeMode.LIGHT -> "Modo claro"
            ThemeMode.DARK -> "Modo oscuro"
        }
        themeFlash = true
        Toast.makeText(context, "$label activado", Toast.LENGTH_SHORT).show()
        onThemeMode(next)
    }

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    // El aviso de "Debes ver un vídeo Premium" enciende el degradado rojo del chip.
    var premiumFlash by remember { mutableStateOf(false) }
    LaunchedEffect(premiumFlash) {
        if (premiumFlash) {
            delay(1_500L)
            premiumFlash = false
        }
    }
    val watchAdFree: () -> Unit = {
        // Durante el tutorial no se lanza ningún vídeo: el chip se explica sin
        // anuncios reales y el overlay sigue visible.
        val remaining = AdRewardStore.remainingMillis(adRewards.adFreeUntilMillis)
        if (tutorialActive) {
            toast("Inryukan te lo explica. Podrás ver el vídeo al terminar el tutorial.")
        } else if (remaining > AdRewardStore.AD_FREE_ADD_MORE_THRESHOLD_MILLIS) {
            toast("Máximo 12h alcanzado. Podrás sumar otro video cuando queden 9 h o menos.")
        } else {
            ads.showRewardedAdFree(
                onReward = { scope.launch { AdRewardStore.grantAdFreeHours(context) } },
                onUnavailable = {
                    toast("No hay otro video listo aún, intenta en unos segundos")
                    // La carga puede estar en vuelo o haber fallado (no-fill): se
                    // reintenta en segundo plano para que el siguiente «+3h» esté listo.
                    ads.preloadRewardedAdFree()
                    scope.launch {
                        delay(5_000L)
                        ads.preloadRewardedAdFree()
                    }
                },
            )
        }
    }
    // Recompensado de alarmas: mismo esquema que «sin ads», pero con su propio
    // unit y su propio beneficio. No se ve afectado por adFreeActive.
    val watchAlarmAd: () -> Unit = {
        val remaining = AdRewardStore.remainingMillis(adRewards.cropAlarmUntilMillis)
        if (tutorialActive) {
            toast("Inryukan te lo explica. Podrás ver el vídeo al terminar el tutorial.")
        } else if (remaining > AdRewardStore.CROP_ALARM_ADD_MORE_THRESHOLD_MILLIS) {
            toast("Máximo 12h alcanzado. Podrás sumar otro video cuando queden 9 h o menos.")
        } else {
            ads.showRewardedAlarm(
                onReward = { scope.launch { AdRewardStore.grantCropAlarmHours(context) } },
                onUnavailable = {
                    toast("No hay otro video listo aún, intenta en unos segundos")
                    ads.preloadRewardedAlarm()
                    scope.launch {
                        delay(5_000L)
                        ads.preloadRewardedAlarm()
                    }
                },
            )
        }
    }
    val plantIfUnlocked: (String, String, Int) -> Unit = { id, nombre, minutos ->
        if (adRewards.cropAlarmUnlocked || isPro) vm.plantSiembra(id, nombre, minutos)
    }
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val tabs = AppNavigation.BottomNavTabs
    val tab = AppNavigation.tabForRoute(route)

    // Modo solo de evento: estado de sesión. La temporada vigente se recalcula con el
    // contenido y el reloj; si deja de haber temporada, el modo se apaga solo.
    val eventRevision = com.guiaheartopia.app.ui.contentRevision()
    val eventZone = com.guiaheartopia.app.domain.DexSchedule.zoneOf(ui.profile.zoneId)
    val eventNow = rememberMinuteTick()
    val eventDoc = remember(eventRevision) {
        val raw = AndroidContentLibrary(context).effectiveBytes("calendar/eventos.json")?.decodeToString()
        ReminderPlan.parseEvents(raw)
    }
    val eventSeason = remember(eventDoc, eventZone, eventNow) {
        EventMode.currentSeason(eventDoc, eventZone, eventNow.atZone(eventZone))
    }
    var eventMode by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(eventSeason?.id, eventMode) {
        if (eventMode && eventSeason == null) eventMode = false
    }
    val eventActive = eventMode && eventSeason != null
    val toggleEventMode: () -> Unit = {
        if (eventActive) {
            eventMode = false
        } else if (eventSeason != null) {
            eventMode = true
        } else {
            toast("Sin temporada vigente")
        }
    }

    // Navegación del tutorial: cada paso abre su pantalla y deja Inicio como raíz,
    // así al terminar o saltar siempre se vuelve a la portada.
    val tutorialOpen: (String) -> Unit = { target -> navigateTutorial(nav, route, target) }
    val tutorialFinish: () -> Unit = { closeTutorial(nav, route, onTutorialFinish) }

    // La fila del chip «Sin ads» se pliega al bajar por cualquier pantalla y
    // vuelve a mostrarse solo al llegar arriba. La cabecera WikiFan no se mueve.
    val adFreeBarVisible = remember { mutableStateOf(true) }
    val adFreeBarScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (available.y > 0f && consumed.y == 0f) {
                    // Desplazamiento hacia abajo sin contenido que consumir:
                    // la lista ya está en el tope superior.
                    adFreeBarVisible.value = true
                } else if (consumed.y < 0f) {
                    adFreeBarVisible.value = false
                }
                return Offset.Zero
            }
        }
    }
    // Cada pantalla nueva empieza en el tope: el chip debe estar visible.
    LaunchedEffect(route) { adFreeBarVisible.value = true }

    // El tutorial siempre se explica sobre Inicio, aunque se repita desde Ajustes.
    LaunchedEffect(tutorialActive) {
        if (tutorialActive && route != null && route != "home") {
            nav.navigate("home") {
                popUpTo(nav.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    fun navigateBottomTab(dest: String) {
        val policy = NavigationPolicy.onBottomTabSelected(dest)
        fun go() {
            nav.navigate(dest) {
                popUpTo(policy.popUpToRoute) {
                    inclusive = policy.inclusive
                    saveState = policy.saveState
                }
                launchSingleTop = true
                restoreState = policy.restoreState
            }
        }
        val sameTab = tab == dest
        if (tutorialActive || suppressAds || sameTab) {
            go()
            return
        }
        if (dest == "calendar" && !adRewards.calendarUnlocked && AdConfig.hasRewardedCalendar) {
            ads.showRewardedCalendar(
                onReward = {
                    scope.launch {
                        AdRewardStore.grantCalendarUntilServerDay(context, ui.profile.zoneId)
                        go()
                    }
                },
                onUnavailable = {
                    toast("El video no está listo todavía. Prueba en unos segundos.")
                },
            )
            return
        }
        val allow = com.guiaheartopia.app.domain.NavInterstitial.allow(
            adFree = adFreeActive,
            sameTab = sameTab,
            firstLaunch = com.guiaheartopia.app.ads.NavAdStore.isFirstSession(context),
            nowMillis = System.currentTimeMillis(),
            lastShownMillis = com.guiaheartopia.app.ads.NavAdStore.lastShownMillis(context),
        )
        if (!allow) {
            go()
            return
        }
        ads.showInterstitial(
            adFree = adFreeActive,
            onDone = { go() },
            onShown = { com.guiaheartopia.app.ads.NavAdStore.markShown(context) },
        )
    }

    EventThemeScope(active = eventActive) {
    Box(Modifier.fillMaxSize()) {
        if (eventActive) {
            EventModeBackdrop(Modifier.matchParentSize())
        }
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .border(width = 1.dp, color = Line),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                            if (updateStatus == null) {
                                WikiFanAppIcon(Modifier.size(36.dp))
                            } else {
                                val canRetry = updateStatus == UpdateHeaderState.FAILED
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable(enabled = canRetry) { onRetryUpdate() }
                                        .semantics {
                                            contentDescription = when (updateStatus) {
                                                UpdateHeaderState.CHECKING -> "Comprobando actualizaciones"
                                                UpdateHeaderState.OK -> "Sin actualizaciones pendientes"
                                                UpdateHeaderState.FAILED -> "No se pudo comprobar. Toca para reintentar"
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    UpdateStatusIcon(updateStatus, percent = updatePercent)
                                }
                            }
                        }
                        Column {
                            Text(
                                stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Ink,
                                maxLines = 2,
                            )
                            Text(
                                "Hecha por fans",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                    }
                    HeaderActions(
                        themeMode = themeMode,
                        themeFlash = themeFlash,
                        onCycleTheme = ::cycleTheme,
                        onOpenSettings = { nav.navigate("settings") },
                    )
                }
                val activeSeason = eventSeason?.takeIf { eventActive }
                if (activeSeason != null) {
                    EventModeStrip(
                        seasonName = activeSeason.name,
                        onExit = { eventMode = false },
                    )
                }
                AnimatedVisibility(
                    visible = adRewards.loaded && (tutorialActive || adFreeBarVisible.value) && !isPro,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AdFreeStatusChip(
                            untilMillis = adRewards.adFreeUntilMillis,
                            onWatchAdFree = watchAdFree,
                            modifier = Modifier.tutorialTarget(TutorialAnchor.AdFreeChip),
                        )
                        PremiumStatusChip(
                            untilMillis = adRewards.cropAlarmUntilMillis,
                            onWatchAlarmAd = watchAlarmAd,
                            highlight = premiumFlash,
                            modifier = Modifier.tutorialTarget(TutorialAnchor.PremiumChip),
                        )
                    }
                }
            }
        },
        bottomBar = {
            AppBottomBar(
                showBanner = showBanner,
                tabs = tabs,
                tab = tab,
                adsMode = adsMode,
                onTabBounds = onTabBounds,
                onSelect = { navigateBottomTab(it) },
            )
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier
                .nestedScroll(adFreeBarScroll)
                .padding(padding)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            composable("home") {
                HomeScreen(
                    ui = ui,
                    onOpen = { dest -> nav.navigate(dest) },
                    onDismissReminderPrompt = vm::dismissReminderPrompt,
                    adFreeActive = adFreeActive || isPro,
                    onWatchAdFree = watchAdFree,
                    onPickAvatar = vm::saveAvatar,
                    onClearAvatar = vm::clearAvatar,
                    onCancelCrop = vm::cancelCrop,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onToggleEventMode = toggleEventMode,
                )
            }
            composable("aficiones") {
                com.guiaheartopia.app.ui.hobbies.HobbyHubScreen(
                    onOpen = { dest -> nav.navigate(dest) },
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onToggleEventMode = toggleEventMode,
                )
            }
            composable("codigos") {
                com.guiaheartopia.app.ui.codes.CodesScreen(
                    seen = ui.profile.seenCodes,
                    redeemed = ui.redeemedCodes,
                    onSeen = vm::markCodesSeen,
                    onRedeemed = vm::setCodeRedeemed,
                    zoneId = ui.profile.zoneId,
                )
            }
            composable("huerto") {
                com.guiaheartopia.app.ui.hobbies.HuertoScreen(
                    ui = ui,
                    onBack = { nav.popBackStack() },
                    onOpenSiembra = { nav.navigate("huerto/siembra/$it") },
                    onOpenFlor = { nav.navigate("huerto/flor/$it") },
                    onToggleSiembraFound = vm::toggleHuertoFound,
                    onToggleSiembraCertified = vm::toggleHuertoCertified,
                    onToggleFlorFound = vm::toggleFlorFound,
                    onToggleFlorCertified = vm::toggleFlorCertified,
                    onCancelCrop = vm::cancelCrop,
                    onPlant = plantIfUnlocked,
                    cropAlarmUnlocked = adRewards.cropAlarmUnlocked || isPro,
                    cropAlarmUntilMillis = adRewards.cropAlarmUntilMillis,
                    onWatchAlarmAd = watchAlarmAd,
                    proActive = isPro,
                    onPremiumHint = { premiumFlash = true },
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                )
            }
            composable("huerto/flores") {
                com.guiaheartopia.app.ui.hobbies.HuertoScreen(
                    ui = ui,
                    onBack = { nav.popBackStack() },
                    onOpenSiembra = { nav.navigate("huerto/siembra/$it") },
                    onOpenFlor = { nav.navigate("huerto/flor/$it") },
                    onToggleSiembraFound = vm::toggleHuertoFound,
                    onToggleSiembraCertified = vm::toggleHuertoCertified,
                    onToggleFlorFound = vm::toggleFlorFound,
                    onToggleFlorCertified = vm::toggleFlorCertified,
                    onCancelCrop = vm::cancelCrop,
                    onPlant = plantIfUnlocked,
                    cropAlarmUnlocked = adRewards.cropAlarmUnlocked || isPro,
                    cropAlarmUntilMillis = adRewards.cropAlarmUntilMillis,
                    onWatchAlarmAd = watchAlarmAd,
                    proActive = isPro,
                    onPremiumHint = { premiumFlash = true },
                    initialTab = 1,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                )
            }
            composable("cocina") {
                com.guiaheartopia.app.ui.hobbies.CocinaScreen(
                    ui = ui,
                    onBack = { nav.popBackStack() },
                    onOpenReceta = { nav.navigate("cocina/receta/$it") },
                    onToggleFound = vm::toggleRecetaFound,
                    onToggleCertified = vm::toggleRecetaCertified,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                )
            }
            composable("guide") {
                GuideScreen(
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenAnimal = { nav.navigate("animal/$it") },
                    onOpenDex = { nav.navigate("dex/$it") },
                    onToggleFound = vm::toggleFound,
                    onToggleCertified = vm::toggleCertified,
                    onAddAnimal = vm::addAnimal,
                    onBack = { nav.popBackStack() },
                    onSaveDexFilters = vm::saveDexFilters,
                )
            }
            composable("guide/disponibles-ahora") {
                GuideScreen(
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenAnimal = { nav.navigate("animal/$it") },
                    onOpenDex = { nav.navigate("dex/$it") },
                    onToggleFound = vm::toggleFound,
                    onToggleCertified = vm::toggleCertified,
                    onAddAnimal = vm::addAnimal,
                    onBack = { nav.popBackStack() },
                    guideLaunch = com.guiaheartopia.app.domain.GuideLaunch(onlyNow = true),
                    onSaveDexFilters = vm::saveDexFilters,
                )
            }
            composable("guide/pendientes") {
                GuideScreen(
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenAnimal = { nav.navigate("animal/$it") },
                    onOpenDex = { nav.navigate("dex/$it") },
                    onToggleFound = vm::toggleFound,
                    onToggleCertified = vm::toggleCertified,
                    onAddAnimal = vm::addAnimal,
                    onBack = { nav.popBackStack() },
                    guideLaunch = com.guiaheartopia.app.domain.GuideLaunch(registered = "no"),
                    onSaveDexFilters = vm::saveDexFilters,
                )
            }
            composable(
                "guide/evento/{eventId}",
                arguments = listOf(navArgument("eventId") { type = NavType.StringType }),
            ) { entry ->
                val eventId = entry.arguments?.getString("eventId").orEmpty()
                val context = androidx.compose.ui.platform.LocalContext.current
                val eventTab = androidx.compose.runtime.remember(eventId) {
                    com.guiaheartopia.app.domain.GuideEventNav.dexTabIndexFromContext(context, eventId)
                }
                GuideScreen(
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenAnimal = { nav.navigate("animal/$it") },
                    onOpenDex = { nav.navigate("dex/$it") },
                    onToggleFound = vm::toggleFound,
                    onToggleCertified = vm::toggleCertified,
                    onAddAnimal = vm::addAnimal,
                    onBack = { nav.popBackStack() },
                    initialTab = eventTab,
                    guideLaunch = com.guiaheartopia.app.domain.GuideLaunch(eventFocus = eventId),
                    onSaveDexFilters = vm::saveDexFilters,
                )
            }
            composable(
                "guide/categoria/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) { entry ->
                val category = entry.arguments?.getString("category").orEmpty()
                val tab = com.guiaheartopia.app.domain.GuideSections.dexCategories
                    .indexOfFirst { it.equals(category, true) }
                    .coerceAtLeast(0)
                GuideScreen(
                    ui = ui,
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenAnimal = { nav.navigate("animal/$it") },
                    onOpenDex = { nav.navigate("dex/$it") },
                    onToggleFound = vm::toggleFound,
                    onToggleCertified = vm::toggleCertified,
                    onAddAnimal = vm::addAnimal,
                    onBack = { nav.popBackStack() },
                    initialTab = tab,
                    onSaveDexFilters = vm::saveDexFilters,
                )
            }
            composable("calendar") {
                WeatherScreen(
                    ui.profile.countryId,
                    ui.profile.zoneId,
                    ui.profile.regionKey,
                    onRegion = { country, zone, region ->
                        vm.updateRegion(country, zone, regionKey = region)
                    },
                    onOpenEventCreatures = { eventId -> nav.navigate("guide/evento/$eventId") },
                    eventMode = eventActive,
                    eventSeason = eventSeason,
                    onOpenReminders = { nav.navigate("settings/recordatorios") },
                    reminders = ui.profile.reminders,
                    activeCrops = ui.activeCrops,
                    creatureAlarms = ui.creatureWindowAlarms,
                    onOpenAccess = { dest -> nav.navigate(dest) },
                    onExitEventMode = toggleEventMode,
                )
            }
            composable("comunidad") {
                CommunityScreen(
                    zoneId = ui.profile.zoneId,
                    onBack = { nav.popBackStack() },
                    shareUnlocked = adRewards.cropAlarmUnlocked || isPro,
                    shareHighlight = premiumFlash,
                    onPremiumHint = { premiumFlash = true },
                )
            }
            composable("hobbies") {
                HobbiesScreen(ui.hobbies, vm::setHobby, onBack = { nav.popBackStack() })
            }
            composable(
                "huerto/siembra/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val context = androidx.compose.ui.platform.LocalContext.current
                val revision = com.guiaheartopia.app.ui.contentRevision()
                val bundle = androidx.compose.runtime.remember(revision) {
                    com.guiaheartopia.app.data.AficionesCatalog.load(context)
                }
                val siembra = bundle.siembras.firstOrNull { it.id == id }
                if (siembra == null) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                } else {
                    val crop = ui.activeCrops.firstOrNull { it.siembraId == siembra.id }
                    com.guiaheartopia.app.ui.hobbies.SiembraDetailScreen(
                        entry = siembra,
                        recetas = bundle.recetas,
                        found = siembra.id in ui.huertoFound,
                        certified = siembra.id in ui.huertoCertified,
                        activeCrop = crop,
                        onBack = { nav.popBackStack() },
                        onToggleFound = { vm.toggleHuertoFound(siembra.id) },
                        onToggleCertified = {
                            vm.toggleHuertoCertified(siembra.id, com.guiaheartopia.app.domain.AficionesMarks.certifiableSiembra(siembra))
                        },
                        alarmUnlocked = adRewards.cropAlarmUnlocked || isPro,
                        onWatchAlarmAd = watchAlarmAd,
                        onPlant = { vm.plantSiembra(siembra.id, siembra.nombre, siembra.tiempoCrecimientoMinutos) },
                        onOpenReceta = { nav.navigate("cocina/receta/$it") },
                    )
                }
            }
            composable(
                "huerto/flor/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val context = androidx.compose.ui.platform.LocalContext.current
                val revision = com.guiaheartopia.app.ui.contentRevision()
                val flor = androidx.compose.runtime.remember(revision) {
                    com.guiaheartopia.app.data.AficionesCatalog.load(context).flores.firstOrNull { it.id == id }
                }
                if (flor == null) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                } else {
                    com.guiaheartopia.app.ui.hobbies.FlorDetailScreen(
                        entry = flor,
                        found = flor.id in ui.florFound,
                        certified = flor.id in ui.florCertified,
                        onBack = { nav.popBackStack() },
                        onToggleFound = { vm.toggleFlorFound(flor.id) },
                        onToggleCertified = {
                            vm.toggleFlorCertified(flor.id, com.guiaheartopia.app.domain.AficionesMarks.certifiableFlor(flor))
                        },
                    )
                }
            }
            composable(
                "cocina/receta/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val context = androidx.compose.ui.platform.LocalContext.current
                val revision = com.guiaheartopia.app.ui.contentRevision()
                val bundle = androidx.compose.runtime.remember(revision) {
                    com.guiaheartopia.app.data.AficionesCatalog.load(context)
                }
                val receta = bundle.recetas.firstOrNull { it.id == id }
                if (receta == null) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                } else {
                    com.guiaheartopia.app.ui.hobbies.RecetaDetailScreen(
                        entry = receta,
                        siembras = bundle.siembras,
                        recetas = bundle.recetas,
                        found = receta.id in ui.recetaFound,
                        certified = receta.id in ui.recetaCertified,
                        onBack = { nav.popBackStack() },
                        onToggleFound = { vm.toggleRecetaFound(receta.id) },
                        onToggleCertified = {
                            vm.toggleRecetaCertified(receta.id, com.guiaheartopia.app.domain.AficionesMarks.certifiableReceta(receta))
                        },
                        onOpenSiembra = { nav.navigate("huerto/siembra/$it") },
                        onOpenReceta = { nav.navigate("cocina/receta/$it") },
                    )
                }
            }
            composable(
                "dex/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val context = androidx.compose.ui.platform.LocalContext.current
                val revision = com.guiaheartopia.app.ui.contentRevision()
                val item = androidx.compose.runtime.remember(id, revision) {
                    com.guiaheartopia.app.data.CreatureCatalog.load(context).firstOrNull { it.id == id }
                }
                if (item == null) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                } else {
                    val zone = com.guiaheartopia.app.domain.DexSchedule.zoneOf(ui.profile.zoneId)
                    val sky = androidx.compose.runtime.remember(revision) {
                        com.guiaheartopia.app.data.SkyCatalog.load(context, ui.profile.zoneId)
                    }
                    val nextWindow = androidx.compose.runtime.remember(item.id, revision) {
                        com.guiaheartopia.app.domain.CreatureAppearing.nextWindow(
                            item.schedule,
                            item.weather,
                            sky,
                            zone,
                        )
                    }
                    val nextLabel = nextWindow?.let {
                        com.guiaheartopia.app.domain.CreatureAppearing.userLabel(it, zone)
                    }
                    val alarmScheduled = ui.creatureWindowAlarms.any { it.creatureId == item.id }
                    com.guiaheartopia.app.ui.guide.DexDetailScreen(
                        entry = item,
                        zoneId = ui.profile.zoneId,
                        found = item.id in ui.found,
                        certified = item.id in ui.certified,
                        onToggle = { vm.toggleFound(item.id) },
                        onToggleCertified = { vm.toggleCertified(item.id, item.category) },
                        onBack = { nav.popBackStack() },
                        windowAlarmScheduled = alarmScheduled,
                        nextWindowLabel = nextLabel,
                        onScheduleWindow = { vm.scheduleCreatureWindowAlarm(item.id, item.name) },
                        onCancelWindow = { vm.cancelCreatureWindowAlarm(item.id) },
                    )
                }
            }
            composable("settings/recordatorios") {
                SettingsScreen(
                    profile = ui.profile,
                    adsMode = adsMode,
                    adsStatus = adsStatus,
                    privacyOptions = privacyOptions,
                    onRegion = { country, zone, origin, region ->
                        vm.updateRegion(country, zone, origin, region)
                    },
                    onPrivacy = onPrivacy,
                    onTerms = onTerms,
                    onAdPrivacy = onAdPrivacy,
                    onReminders = vm::saveReminders,
                    onExport = vm::exportBackup,
                    onImport = vm::importBackup,
                    isPro = isPro,
                    scrollToReminders = true,
                    adFreeUntilMillis = adRewards.adFreeUntilMillis,
                    onWatchAdFree = watchAdFree,
                    onRetryAds = ads::retryConsent,
                    onRepeatTutorial = onRepeatTutorial,
                    onRepeatUpdateNotes = onRepeatUpdateNotes,
                )
            }
            composable("settings") {
                SettingsScreen(
                    profile = ui.profile,
                    adsMode = adsMode,
                    adsStatus = adsStatus,
                    privacyOptions = privacyOptions,
                    onRegion = { country, zone, origin, region ->
                        vm.updateRegion(country, zone, origin, region)
                    },
                    onPrivacy = onPrivacy,
                    onTerms = onTerms,
                    onAdPrivacy = onAdPrivacy,
                    onReminders = vm::saveReminders,
                    onExport = vm::exportBackup,
                    onImport = vm::importBackup,
                    isPro = isPro,
                    adFreeUntilMillis = adRewards.adFreeUntilMillis,
                    onWatchAdFree = watchAdFree,
                    onRetryAds = ads::retryConsent,
                    onRepeatTutorial = onRepeatTutorial,
                    onRepeatUpdateNotes = onRepeatUpdateNotes,
                )
            }
            composable(
                "animal/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val animal = ui.animals.firstOrNull { it.id == id }
                if (animal == null) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Volver") }
                } else {
                    AnimalDetailScreen(
                        animal = animal,
                        annotation = ui.annotations[animal.id] ?: com.guiaheartopia.app.domain.AnimalAnnotation(),
                        sighted = animal.id in ui.sighted,
                        onToggleSighted = { vm.toggleSighted(animal.id) },
                        onSave = { vm.saveAnnotation(animal.id, it) },
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
        if (tutorialActive) {
            // TUTORIAL real (interactivo sobre la app real)
            TutorialOverlay(
                registry = tutorialRegistry,
                showAdSteps = showTutorialAdSteps,
                onNavigate = { tutorialOpen(it) },
                onFinish = { tutorialFinish() },
                onSkip = { tutorialFinish() },
            )
        }
        if (updateNotesActive) {
            // NOTAS DE ACTUALIZACIÓN (Inryukan), independiente del tutorial
            UpdateNotesDialog(
                versionName = BuildConfig.VERSION_NAME,
                notes = updateNotesFor(BuildConfig.VERSION_CODE),
                onDismiss = {
                    onUpdateNotesDismiss()
                    if (!tutorialActive) newsTutorialActive = true
                },
            )
        }
        if (newsTutorialActive && !tutorialActive && !updateNotesActive) {
            TutorialOverlay(
                registry = tutorialRegistry,
                showAdSteps = false,
                newsOnly = true,
                onNavigate = { tutorialOpen(it) },
                onFinish = {
                    newsTutorialActive = false
                    tutorialFinish()
                },
                onSkip = {
                    newsTutorialActive = false
                    tutorialFinish()
                },
            )
        }
    }
    }
}

private fun navigateTutorial(
    nav: NavHostController,
    currentRoute: String?,
    target: String,
) {
    if (target == currentRoute) return
    nav.navigate(target) {
        popUpTo(nav.graph.startDestinationId) { inclusive = false }
        launchSingleTop = true
    }
}

private fun closeTutorial(
    nav: NavHostController,
    currentRoute: String?,
    onFinish: () -> Unit,
) {
    if (currentRoute != "home") {
        nav.navigate("home") {
            popUpTo(nav.graph.startDestinationId) { inclusive = false }
            launchSingleTop = true
        }
    }
    onFinish()
}

@Composable
private fun HeaderActions(
    themeMode: ThemeMode,
    themeFlash: Boolean,
    onCycleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .testTag("theme_toggle")
                .size(38.dp)
                .tutorialTarget(TutorialAnchor.ThemeToggle)
                .clip(CircleShape)
                .background(if (themeFlash) GreenSoft else PaperSubtle)
                .border(1.dp, if (themeFlash) Green else Line, CircleShape)
                .clickable { onCycleTheme() }
                .semantics { contentDescription = "Cambiar tema" },
            contentAlignment = Alignment.Center,
        ) {
            val themeIcon = when (themeMode) {
                ThemeMode.SYSTEM -> com.guiaheartopia.app.R.drawable.ic_theme_system
                ThemeMode.LIGHT -> com.guiaheartopia.app.R.drawable.ic_theme_sun
                ThemeMode.DARK -> com.guiaheartopia.app.R.drawable.ic_theme_moon
            }
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(themeIcon),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
        }
        FeedbackMenu()
        Box(
            modifier = Modifier
                .testTag("open_settings")
                .size(38.dp)
                .tutorialTarget(TutorialAnchor.SettingsButton)
                .clip(CircleShape)
                .background(PaperSubtle)
                .border(1.dp, Line, CircleShape)
                .clickable { onOpenSettings() },
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.guiaheartopia.app.R.drawable.ic_settings),
                contentDescription = null,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun AppBottomBar(
    showBanner: Boolean,
    tabs: List<NavItem>,
    tab: String?,
    adsMode: com.guiaheartopia.app.ads.AdsMode,
    onTabBounds: ((route: String, rect: Rect) -> Unit)?,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.navigationBars
                    .union(WindowInsets.ime)
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showBanner && tab != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Publicidad",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                )
                DiscreteBanner(adsMode)
            }
        }
        PixelNavBar(
            items = tabs,
            current = tab,
            onItemBounds = onTabBounds,
            onSelect = onSelect,
        )
    }
}

private fun contentPercent(progress: ContentDownloadProgress?): Int = when {
    progress == null -> 0
    progress.totalBytes > 0 -> (progress.downloadedBytes * 100 / progress.totalBytes).toInt()
    progress.totalFiles > 0 -> progress.downloadedFiles * 100 / progress.totalFiles
    else -> 0
}.coerceIn(0, 100)
