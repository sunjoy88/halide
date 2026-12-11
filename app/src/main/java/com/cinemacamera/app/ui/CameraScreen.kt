package com.cinemacamera.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cinemacamera.app.DeviceHealth
import com.cinemacamera.app.MainViewModel
import com.cinemacamera.app.diagnostics.IssueKind
import com.cinemacamera.camera.ExposureCompensationMapper
import com.cinemacamera.domain.AfPointStatus
import com.cinemacamera.domain.AspectGuide
import com.cinemacamera.domain.CaptureMode
import com.cinemacamera.domain.CaptureSettings
import com.cinemacamera.domain.ColorPipelineMode
import com.cinemacamera.domain.EnginePhase
import com.cinemacamera.domain.FilmStock
import com.cinemacamera.domain.FocusPointState
import com.cinemacamera.domain.GalleryItem
import com.cinemacamera.domain.RollState
import com.cinemacamera.domain.SlateInfo
import com.cinemacamera.domain.StreamStats
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

enum class ActiveSheet {
    NONE,
    FILM_SHELF,
    QUICK_CONTROLS,
    GALLERY,
    STUDIO_SETTINGS,
}

@Composable
fun CameraScreen(viewModel: MainViewModel) {
    val engineState by viewModel.engine.state.collectAsState()
    val stats by viewModel.engine.stats.collectAsState()
    val settings by viewModel.engine.settings.collectAsState()
    val audioLevels by viewModel.engine.audioLevels.collectAsState()
    val isRecording by viewModel.isRecording.collectAsState()
    val scopeConfig by viewModel.scopeConfig.collectAsState()
    val waveform by viewModel.waveform.collectAsState()
    val deviceHealth by viewModel.deviceHealth.collectAsState()
    val slateInfo by viewModel.slateInfo.collectAsState()
    val rollState by viewModel.rollState.collectAsState()
    val galleryItems by viewModel.galleryItems.collectAsState()
    val filmFavorites by viewModel.filmFavorites.collectAsState()
    val recentFilmKeys by viewModel.recentFilmKeys.collectAsState()
    val isCapturingPhoto by viewModel.isCapturingPhoto.collectAsState()
    val lastPhotoFlashMs by viewModel.lastPhotoFlashMs.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val zoomTopology by viewModel.zoomTopology.collectAsState()
    val uiZoomRatio by viewModel.uiZoomRatio.collectAsState()
    val equivFocalMm by viewModel.displayEquivFocalMm.collectAsState()
    val focusA by viewModel.focusA.collectAsState()
    val focusB by viewModel.focusB.collectAsState()
    val focusState by viewModel.focusState.collectAsState()
    val feedbackDraft by viewModel.feedbackDraft.collectAsState()
    val pendingCrash by viewModel.pendingCrash.collectAsState()

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var liveClockMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var zoomExpanded by remember { mutableStateOf(false) }
    var zoomDragging by remember { mutableStateOf(false) }
    var filmStripExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(isRecording, settings.captureMode) {
        if (isRecording || settings.captureMode == CaptureMode.VIDEO) {
            while (true) {
                liveClockMs = System.currentTimeMillis()
                delay(250L)
            }
        }
    }

    LaunchedEffect(settings.captureMode) {
        if (settings.captureMode == CaptureMode.VIDEO) {
            filmStripExpanded = false
        }
    }

    LaunchedEffect(zoomExpanded, zoomDragging, uiZoomRatio) {
        if (zoomExpanded && !zoomDragging) {
            delay(1600L)
            zoomExpanded = false
        }
    }

    LaunchedEffect(uiMessage) {
        if (uiMessage != null) {
            delay(3200L)
            viewModel.uiMessage.value = null
        }
    }

    var flashActive by remember { mutableStateOf(false) }
    LaunchedEffect(lastPhotoFlashMs) {
        if (lastPhotoFlashMs > 0L) {
            flashActive = true
            delay(180L)
            flashActive = false
        }
    }

    val view = LocalView.current
    val configuration = LocalConfiguration.current
    val displayRotDeg = when (view.display?.rotation) {
        Surface.ROTATION_90 -> 90
        Surface.ROTATION_180 -> 180
        Surface.ROTATION_270 -> 270
        else -> 0
    }
    LaunchedEffect(displayRotDeg, configuration.orientation) {
        viewModel.setDisplayRotationDegrees(displayRotDeg)
    }

    BackHandler(enabled = feedbackDraft != null || activeSheet != ActiveSheet.NONE || filmStripExpanded || zoomExpanded) {
        when {
            feedbackDraft != null -> viewModel.dismissFeedbackSheet()
            activeSheet != ActiveSheet.NONE -> activeSheet = ActiveSheet.NONE
            filmStripExpanded -> filmStripExpanded = false
            zoomExpanded -> zoomExpanded = false
        }
    }

    val activeStock = remember(settings.filmStockKey) {
        viewModel.currentFilmStock() ?: viewModel.filmStocks.firstOrNull()
    }
    val quickStripStocks = remember(filmFavorites, recentFilmKeys, settings.filmStockKey) {
        val byKey = viewModel.filmStocks.associateBy { it.key }
        val pinned = (listOf(settings.filmStockKey) + filmFavorites.toList() + recentFilmKeys)
            .mapNotNull { byKey[it] }
            .distinctBy { it.key }
        val defaults = listOf("portra400", "cinestill800t", "trix400", "gold200", "velvia50", "e100")
            .mapNotNull { byKey[it] }
        (pinned + defaults + viewModel.filmStocks).distinctBy { it.key }.take(10)
    }

    val selectCaptureMode: (CaptureMode) -> Unit = { mode ->
        zoomExpanded = false
        viewModel.updateSettings { it.copy(captureMode = mode) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Viewfinder),
    ) {
        val isLandscape = maxWidth > maxHeight
        val isCine = settings.captureMode == CaptureMode.VIDEO
        val previewOpen = activeSheet != ActiveSheet.GALLERY
        val timecodeText = remember(liveClockMs, isRecording, settings.fps) {
            viewModel.currentTimecode().toString()
        }

        if (isLandscape) {
            // Edge-to-edge full-height viewfinder beside a single 88dp translucent right thumb rail
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    if (previewOpen) {
                        ViewfinderPreviewLayer(
                            viewModel = viewModel,
                            guideAspect = settings.guideAspect,
                            flashActive = flashActive,
                            isRecording = isRecording,
                            focusState = focusState,
                            evBias = settings.filmPushEv,
                            onTapFocus = { nx, ny, w, h, lock ->
                                viewModel.tapToFocus(nx, ny, w, h, lock)
                            },
                        )
                    }

                    if (activeSheet == ActiveSheet.NONE && feedbackDraft == null && (filmStripExpanded || zoomExpanded)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                ) {
                                    filmStripExpanded = false
                                    zoomExpanded = false
                                },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
                                ),
                            ),
                    ) {
                        // Top-Start passive telemetry capsule
                        if (!isCine) {
                            StillMeterBadge(
                                settings = settings,
                                rollState = rollState,
                                deviceHealth = deviceHealth,
                                stats = stats,
                                equivFocalMm = equivFocalMm,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 12.dp, top = 10.dp),
                            )
                        } else {
                            CineTelemetryBadge(
                                settings = settings,
                                isRecording = isRecording,
                                timecodeText = timecodeText,
                                slateInfo = slateInfo,
                                deviceHealth = deviceHealth,
                                compactSingleLine = true,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 12.dp, top = 10.dp, end = 190.dp),
                            )
                        }

                        // Top-End compact translucent WFM + stacked VU (CINE)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            if (scopeConfig.waveform) {
                                WaveformOverlay(
                                    data = waveform,
                                    compact = true,
                                    onClick = { activeSheet = ActiveSheet.QUICK_CONTROLS },
                                )
                            }
                            if (isCine) {
                                VuMeter(
                                    levels = audioLevels,
                                    compact = true,
                                    modifier = Modifier.width(74.dp).height(44.dp),
                                )
                            }
                        }

                        // Inner-right vertical UW->Tele zoom thumb rail (zero preview height loss)
                        ZoomSliderControl(
                            topology = zoomTopology,
                            currentZoom = uiZoomRatio,
                            equivFocalMm = equivFocalMm,
                            isRecording = isRecording,
                            layoutMode = ZoomControlMode.VERTICAL_RAIL,
                            onZoomDrag = { z -> viewModel.setZoomFromSlider(z, commitSensor = false) },
                            onZoomCommit = { z -> viewModel.setZoomFromSlider(z, commitSensor = true) },
                            onSelectOpticalStop = { stop -> viewModel.selectOpticalStop(stop) },
                            onDragStateChange = { zoomDragging = it },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 10.dp, top = 46.dp, bottom = 50.dp),
                        )

                        // Bottom-Start / Bottom-Center on-demand film strip in STILL
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, end = 74.dp, bottom = 10.dp),
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = !isCine && filmStripExpanded,
                                enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ScrimDock)
                                        .border(1.dp, HairlineScrim, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    QuickFilmStrip(
                                        stocks = quickStripStocks,
                                        activeStockKey = settings.filmStockKey,
                                        isFilmPipeline = settings.colorPipelineMode == ColorPipelineMode.FILM_STOCK,
                                        previewLoader = { viewModel.loadFilmPreviewBitmap(it) },
                                        onSelectStock = { viewModel.selectFilmStock(it.key) },
                                        onOpenAll = {
                                            filmStripExpanded = false
                                            activeSheet = ActiveSheet.FILM_SHELF
                                        },
                                    )
                                }
                            }
                        }

                        // Bottom-End A->B Focus Pull in CINE
                        if (isCine) {
                            FocusPullRowControls(
                                focusAMarked = focusA != null,
                                focusBMarked = focusB != null,
                                onMarkA = { viewModel.markFocusA() },
                                onMarkB = { viewModel.markFocusB() },
                                onRunPull = { viewModel.runFocusPull((viewModel.proMoves.pullDurationS * 1000L).toLong()) },
                                translucent = true,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 10.dp)
                                    .widthIn(min = 160.dp, max = 216.dp),
                            )
                        }

                        if (focusState.locked) {
                            AfLockBadge(
                                focusDiopters = focusState.focusDiopters,
                                onUnlock = { viewModel.unlockFocus() },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp),
                            )
                        }

                        CameraStatusBannerHost(
                            uiMessage = uiMessage,
                            engineState = engineState,
                            pendingCrash = pendingCrash,
                            onDismissUiMessage = { viewModel.uiMessage.value = null },
                            onDismissCrash = { viewModel.dismissPendingCrash() },
                            onRetry = { viewModel.retryCameraStream() },
                            onReport = { err, crash -> viewModel.openFeedbackSheet(IssueKind.BUG_REPORT, err, crash) },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = if (focusState.locked) 46.dp else 10.dp),
                        )
                    }
                }

                LandscapeRightRail(
                    captureMode = settings.captureMode,
                    isCine = isCine,
                    isRecording = isRecording,
                    isCapturingPhoto = isCapturingPhoto,
                    settings = settings,
                    activeStock = activeStock,
                    filmStripExpanded = filmStripExpanded,
                    rollState = rollState,
                    latestItem = galleryItems.firstOrNull { it.isDeveloped || !rollState.blindDevelopMode },
                    slateInfo = slateInfo,
                    activeSheet = activeSheet,
                    onModeSelect = selectCaptureMode,
                    onToggleFilmStripOrOpenShelf = {
                        if (isCine) {
                            activeSheet = ActiveSheet.FILM_SHELF
                        } else {
                            filmStripExpanded = !filmStripExpanded
                        }
                    },
                    onShutterOrRecord = {
                        filmStripExpanded = false
                        if (isCine) viewModel.toggleRecording() else viewModel.captureStillPhoto()
                    },
                    onOpenQuickControls = {
                        filmStripExpanded = false
                        zoomExpanded = false
                        activeSheet = if (activeSheet == ActiveSheet.QUICK_CONTROLS) ActiveSheet.NONE else ActiveSheet.QUICK_CONTROLS
                    },
                    onOpenGallery = { activeSheet = ActiveSheet.GALLERY },
                    onOpenStudio = {
                        filmStripExpanded = false
                        zoomExpanded = false
                        activeSheet = if (activeSheet == ActiveSheet.STUDIO_SETTINGS) ActiveSheet.NONE else ActiveSheet.STUDIO_SETTINGS
                    },
                )
            }
        } else {
            // Portrait: Full-bleed Viewfinder canvas + look-only top corners + 100% controls in lower thumb arc
            Box(modifier = Modifier.fillMaxSize()) {
                if (previewOpen) {
                    ViewfinderPreviewLayer(
                        viewModel = viewModel,
                        guideAspect = settings.guideAspect,
                        flashActive = flashActive,
                        isRecording = isRecording,
                        focusState = focusState,
                        evBias = settings.filmPushEv,
                        onTapFocus = { nx, ny, w, h, lock ->
                            viewModel.tapToFocus(nx, ny, w, h, lock)
                        },
                    )
                }

                if (activeSheet == ActiveSheet.NONE && feedbackDraft == null && (filmStripExpanded || zoomExpanded)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                            ) {
                                filmStripExpanded = false
                                zoomExpanded = false
                            },
                    )
                }

                // Passive look-only Top HUD Corners (safe from notch/status bar)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    if (!isCine) {
                        StillMeterBadge(
                            settings = settings,
                            rollState = rollState,
                            deviceHealth = deviceHealth,
                            stats = stats,
                            equivFocalMm = equivFocalMm,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(end = 106.dp),
                        )
                    } else {
                        CineTelemetryBadge(
                            settings = settings,
                            isRecording = isRecording,
                            timecodeText = timecodeText,
                            slateInfo = slateInfo,
                            deviceHealth = deviceHealth,
                            compactSingleLine = false,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(end = 106.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.align(Alignment.TopEnd),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (scopeConfig.waveform) {
                            WaveformOverlay(
                                data = waveform,
                                compact = true,
                                onClick = { activeSheet = ActiveSheet.QUICK_CONTROLS },
                            )
                        }
                        if (isCine) {
                            VuMeter(
                                levels = audioLevels,
                                compact = true,
                                modifier = Modifier.width(96.dp),
                            )
                        }
                    }

                    if (focusState.locked) {
                        AfLockBadge(
                            focusDiopters = focusState.focusDiopters,
                            onUnlock = { viewModel.unlockFocus() },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 48.dp),
                        )
                    }

                    CameraStatusBannerHost(
                        uiMessage = uiMessage,
                        engineState = engineState,
                        pendingCrash = pendingCrash,
                        onDismissUiMessage = { viewModel.uiMessage.value = null },
                        onDismissCrash = { viewModel.dismissPendingCrash() },
                        onRetry = { viewModel.retryCameraStream() },
                        onReport = { err, crash -> viewModel.openFeedbackSheet(IssueKind.BUG_REPORT, err, crash) },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = if (focusState.locked) 84.dp else 48.dp),
                    )
                }

                // Floating Translucent Lower Thumb Dock (100% of interactive buttons inside thumb arc)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ScrimDock)
                        .border(1.dp, HairlineScrim, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnimatedVisibility(
                        visible = !isCine && filmStripExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        QuickFilmStrip(
                            stocks = quickStripStocks,
                            activeStockKey = settings.filmStockKey,
                            isFilmPipeline = settings.colorPipelineMode == ColorPipelineMode.FILM_STOCK,
                            previewLoader = { viewModel.loadFilmPreviewBitmap(it) },
                            onSelectStock = { viewModel.selectFilmStock(it.key) },
                            onOpenAll = {
                                filmStripExpanded = false
                                activeSheet = ActiveSheet.FILM_SHELF
                            },
                        )
                    }

                    AnimatedVisibility(
                        visible = zoomExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        ZoomSliderControl(
                            topology = zoomTopology,
                            currentZoom = uiZoomRatio,
                            equivFocalMm = equivFocalMm,
                            isRecording = isRecording,
                            layoutMode = ZoomControlMode.COLLAPSIBLE_PILL,
                            expanded = true,
                            onExpandedChange = { zoomExpanded = it },
                            onDragStateChange = { zoomDragging = it },
                            onZoomDrag = { z -> viewModel.setZoomFromSlider(z, commitSensor = false) },
                            onZoomCommit = { z -> viewModel.setZoomFromSlider(z, commitSensor = true) },
                            onSelectOpticalStop = { stop -> viewModel.selectOpticalStop(stop) },
                        )
                    }

                    AnimatedVisibility(
                        visible = !zoomExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!isCine) {
                                ModeIconSwitch(
                                    captureMode = settings.captureMode,
                                    isRecording = isRecording,
                                    onSelect = selectCaptureMode,
                                    keyWidth = 48.dp,
                                    keyHeight = 48.dp,
                                    gap = 4.dp,
                                    iconSize = 20.dp,
                                )
                            } else {
                                FocusPullRowControls(
                                    focusAMarked = focusA != null,
                                    focusBMarked = focusB != null,
                                    onMarkA = { viewModel.markFocusA() },
                                    onMarkB = { viewModel.markFocusB() },
                                    onRunPull = { viewModel.runFocusPull((viewModel.proMoves.pullDurationS * 1000L).toLong()) },
                                    compactDock = true,
                                )
                            }

                            ZoomSliderControl(
                                topology = zoomTopology,
                                currentZoom = uiZoomRatio,
                                equivFocalMm = equivFocalMm,
                                isRecording = isRecording,
                                layoutMode = ZoomControlMode.COLLAPSIBLE_PILL,
                                expanded = false,
                                onExpandedChange = { zoomExpanded = it },
                                onDragStateChange = { zoomDragging = it },
                                onZoomDrag = { z -> viewModel.setZoomFromSlider(z, commitSensor = false) },
                                onZoomCommit = { z -> viewModel.setZoomFromSlider(z, commitSensor = true) },
                                onSelectOpticalStop = { stop -> viewModel.selectOpticalStop(stop) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    PortraitBottomActionRow(
                        captureMode = settings.captureMode,
                        isCine = isCine,
                        isRecording = isRecording,
                        isCapturingPhoto = isCapturingPhoto,
                        settings = settings,
                        activeStock = activeStock,
                        filmStripExpanded = filmStripExpanded,
                        rollState = rollState,
                        latestItem = galleryItems.firstOrNull { it.isDeveloped || !rollState.blindDevelopMode },
                        activeSheet = activeSheet,
                        onModeSelect = selectCaptureMode,
                        onToggleFilmStrip = { filmStripExpanded = !filmStripExpanded },
                        onOpenFilmShelf = { activeSheet = ActiveSheet.FILM_SHELF },
                        onShutterOrRecord = {
                            filmStripExpanded = false
                            zoomExpanded = false
                            if (isCine) viewModel.toggleRecording() else viewModel.captureStillPhoto()
                        },
                        onOpenGallery = { activeSheet = ActiveSheet.GALLERY },
                        onOpenQuickControls = {
                            filmStripExpanded = false
                            zoomExpanded = false
                            activeSheet = if (activeSheet == ActiveSheet.QUICK_CONTROLS) ActiveSheet.NONE else ActiveSheet.QUICK_CONTROLS
                        },
                        onOpenStudio = {
                            filmStripExpanded = false
                            zoomExpanded = false
                            activeSheet = if (activeSheet == ActiveSheet.STUDIO_SETTINGS) ActiveSheet.NONE else ActiveSheet.STUDIO_SETTINGS
                        },
                    )
                }
            }
        }

        SheetHostOverlay(
            activeSheet = activeSheet,
            isLandscape = isLandscape,
            viewModel = viewModel,
            onDismiss = { activeSheet = ActiveSheet.NONE },
        )

        feedbackDraft?.let { draft ->
            DismissibleTranslucentOverlay(onDismiss = { viewModel.dismissFeedbackSheet() }) {
                FeedbackSheet(
                    draft = draft,
                    viewModel = viewModel,
                    isLandscape = isLandscape,
                    onDismiss = { viewModel.dismissFeedbackSheet() },
                    modifier = sheetPlacementModifier(isLandscape, portraitHeightFraction = 0.76f, landscapeWidthFraction = 0.56f)
                        .consumeSheetTaps(),
                )
            }
        }
    }
}

@Composable
private fun ViewfinderPreviewLayer(
    viewModel: MainViewModel,
    guideAspect: Float,
    flashActive: Boolean,
    isRecording: Boolean,
    focusState: FocusPointState,
    evBias: Float,
    onTapFocus: (Float, Float, Int, Int, Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    var evDragging by remember { mutableStateOf(false) }
    var evDragOverlayVisible by remember { mutableStateOf(false) }
    var dragEvAccumulator by remember { mutableFloatStateOf(evBias) }
    val currentEvUpdated by rememberUpdatedState(evBias)
    val evDragSpanPx = with(density) { 210.dp.toPx() }

    LaunchedEffect(evDragging, evDragOverlayVisible, focusState.status) {
        if (!evDragging && evDragOverlayVisible && focusState.status == AfPointStatus.CONTINUOUS) {
            delay(2400L)
            evDragOverlayVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { surfaceSize = it }
            .pointerInput(surfaceSize) {
                detectTapGestures(
                    onTap = { pos ->
                        if (surfaceSize.width > 0 && surfaceSize.height > 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            evDragOverlayVisible = true
                            onTapFocus(
                                (pos.x / surfaceSize.width).coerceIn(0f, 1f),
                                (pos.y / surfaceSize.height).coerceIn(0f, 1f),
                                surfaceSize.width,
                                surfaceSize.height,
                                false,
                            )
                        }
                    },
                    onDoubleTap = { pos ->
                        if (surfaceSize.width > 0 && surfaceSize.height > 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            evDragOverlayVisible = true
                            onTapFocus(
                                (pos.x / surfaceSize.width).coerceIn(0f, 1f),
                                (pos.y / surfaceSize.height).coerceIn(0f, 1f),
                                surfaceSize.width,
                                surfaceSize.height,
                                true,
                            )
                        }
                    },
                )
            }
            .pointerInput(surfaceSize, evDragSpanPx) {
                detectVerticalDragGestures(
                    onDragStart = {
                        evDragging = true
                        evDragOverlayVisible = true
                        dragEvAccumulator = currentEvUpdated
                        viewModel.holdFocusReticle(true)
                    },
                    onVerticalDrag = { _, dragAmount ->
                        val prevStep = kotlin.math.round(dragEvAccumulator * 2f)
                        val nextEv = ExposureCompensationMapper.applyVerticalDragEv(
                            currentEv = dragEvAccumulator,
                            dragDeltaY = dragAmount,
                            dragSpanPx = evDragSpanPx,
                        )
                        dragEvAccumulator = nextEv
                        if (kotlin.math.round(nextEv * 2f) != prevStep) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        viewModel.setLiveViewfinderEv(nextEv)
                    },
                    onDragEnd = {
                        evDragging = false
                        viewModel.commitViewfinderEv()
                        viewModel.holdFocusReticle(false)
                    },
                    onDragCancel = {
                        evDragging = false
                        viewModel.commitViewfinderEv()
                        viewModel.holdFocusReticle(false)
                    },
                )
            },
    ) {
        AndroidView(
            factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            viewModel.onPreviewSurfaceAvailable(holder.surface)
                        }

                        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                            viewModel.onPreviewSurfaceAvailable(holder.surface)
                        }

                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            viewModel.onPreviewSurfaceDestroyed()
                        }
                    })
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        FramingGuideOverlay(
            guideAspect = guideAspect,
            modifier = Modifier.fillMaxSize(),
        )

        TapFocusReticleOverlay(
            focusState = focusState,
            evBias = evBias,
            evDragging = evDragging,
            showEvRail = evDragging || evDragOverlayVisible || focusState.status != AfPointStatus.CONTINUOUS,
            surfaceSize = surfaceSize,
        )

        val flashAlpha by animateFloatAsState(
            targetValue = if (flashActive) 0.85f else 0f,
            animationSpec = tween(durationMillis = 120),
            label = "shutterFlash",
        )
        if (flashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(flashAlpha)
                    .border(3.dp, TextPrimary),
            )
        }

        if (isRecording) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, FilmVermilion.copy(alpha = 0.72f)),
            )
        }
    }
}

@Composable
private fun TapFocusReticleOverlay(
    focusState: FocusPointState,
    evBias: Float,
    evDragging: Boolean,
    showEvRail: Boolean,
    surfaceSize: IntSize,
) {
    val reticleVisible = focusState.status != AfPointStatus.CONTINUOUS
    val visible = (reticleVisible || showEvRail) && surfaceSize.width > 0 && surfaceSize.height > 0
    if (!visible) return

    val reticleSizeDp = 64.dp
    val density = LocalDensity.current
    val reticlePx = with(density) { reticleSizeDp.toPx() }
    val halfPx = reticlePx * 0.5f
    val rawCx = focusState.normX.coerceIn(0f, 1f) * surfaceSize.width
    val rawCy = focusState.normY.coerceIn(0f, 1f) * surfaceSize.height
    val cx = rawCx.coerceIn(halfPx, (surfaceSize.width - halfPx).coerceAtLeast(halfPx))
    val cy = rawCy.coerceIn(halfPx, (surfaceSize.height - halfPx).coerceAtLeast(halfPx))

    val pulseScale by animateFloatAsState(
        targetValue = when (focusState.status) {
            AfPointStatus.SEARCHING -> 1.18f
            AfPointStatus.LOCKED -> 0.94f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "focusReticleScale",
    )

    val strokeColor = when (focusState.status) {
        AfPointStatus.LOCKED -> FilmAmber
        AfPointStatus.FOCUSED -> LiveGreen
        AfPointStatus.FAILED -> FilmVermilion
        else -> FilmAmber
    }

    val placeRailOnLeft = cx > surfaceSize.width * 0.78f
    val railWidthPx = with(density) { 46.dp.toPx() }
    val trackHeightDp = 104.dp
    val trackHeightPx = with(density) { trackHeightDp.toPx() }
    val evNorm = ((evBias - ExposureCompensationMapper.MIN_EV) /
        (ExposureCompensationMapper.MAX_EV - ExposureCompensationMapper.MIN_EV)).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        if (reticleVisible || evDragging) {
            Column(
                modifier = Modifier.offset {
                    IntOffset(
                        x = (cx - halfPx).toInt(),
                        y = (cy - halfPx).toInt(),
                    )
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(reticleSizeDp)
                        .scale(pulseScale),
                ) {
                    val w = size.width
                    val h = size.height
                    val arm = w * 0.24f
                    val stroke = 2.dp.toPx()
                    val corners = listOf(
                        Triple(Offset(0f, 0f), Offset(arm, 0f), Offset(0f, arm)),
                        Triple(Offset(w, 0f), Offset(w - arm, 0f), Offset(w, arm)),
                        Triple(Offset(0f, h), Offset(arm, h), Offset(0f, h - arm)),
                        Triple(Offset(w, h), Offset(w - arm, h), Offset(w, h - arm)),
                    )
                    corners.forEach { (corner, hEnd, vEnd) ->
                        drawLine(strokeColor, corner, hEnd, strokeWidth = stroke, cap = StrokeCap.Round)
                        drawLine(strokeColor, corner, vEnd, strokeWidth = stroke, cap = StrokeCap.Round)
                    }
                    if (focusState.status == AfPointStatus.LOCKED) {
                        drawCircle(
                            color = strokeColor.copy(alpha = 0.85f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(w * 0.5f, h * 0.5f),
                        )
                    }
                }
                val tag = when (focusState.status) {
                    AfPointStatus.LOCKED -> "AF LOCK"
                    AfPointStatus.FOCUSED -> "AF"
                    AfPointStatus.SEARCHING -> "..."
                    AfPointStatus.FAILED -> "AF"
                    AfPointStatus.CONTINUOUS -> if (evDragging) "EV" else ""
                }
                if (tag.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xBB0D0E11))
                            .border(0.75.dp, strokeColor.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (focusState.status == AfPointStatus.LOCKED) {
                            Icon(
                                imageVector = MFilmIcons.Lock,
                                contentDescription = null,
                                tint = strokeColor,
                                modifier = Modifier.size(10.dp),
                            )
                        }
                        MonoText(tag, color = strokeColor, size = 9, weight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showEvRail) {
            val railOffsetX = if (placeRailOnLeft) {
                (cx - halfPx - railWidthPx - with(density) { 8.dp.toPx() }).coerceAtLeast(with(density) { 8.dp.toPx() })
            } else {
                (cx + halfPx + with(density) { 10.dp.toPx() }).coerceAtMost((surfaceSize.width - railWidthPx).coerceAtLeast(0f))
            }
            val railOffsetY = (cy - trackHeightPx * 0.5f)
                .coerceIn(with(density) { 12.dp.toPx() }, (surfaceSize.height - trackHeightPx - with(density) { 28.dp.toPx() }).coerceAtLeast(0f))

            Column(
                modifier = Modifier.offset {
                    IntOffset(x = railOffsetX.toInt(), y = railOffsetY.toInt())
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(trackHeightDp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val centerX = size.width * 0.5f
                        val padV = 10.dp.toPx()
                        val usableH = (size.height - padV * 2f).coerceAtLeast(1f)
                        val sunY = padV + (1f - evNorm) * usableH
                        val midY = padV + usableH * 0.5f
                        // Track line above & below sun knob (Vivo camera style)
                        drawLine(
                            color = Color.White.copy(alpha = if (evDragging) 0.55f else 0.34f),
                            start = Offset(centerX, padV),
                            end = Offset(centerX, (sunY - 12.dp.toPx()).coerceAtLeast(padV)),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = FilmAmber.copy(alpha = if (evDragging) 0.9f else 0.65f),
                            start = Offset(centerX, (sunY + 12.dp.toPx()).coerceAtMost(size.height - padV)),
                            end = Offset(centerX, size.height - padV),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = FilmAmber.copy(alpha = 0.7f),
                            radius = 2.dp.toPx(),
                            center = Offset(centerX, midY),
                        )
                    }

                    val sunIconY = with(density) {
                        val padV = 10.dp.toPx()
                        val usableH = (trackHeightPx - padV * 2f).coerceAtLeast(1f)
                        padV + (1f - evNorm) * usableH - 10.dp.toPx()
                    }
                    Icon(
                        imageVector = MFilmIcons.Sun,
                        contentDescription = "Exposure Compensation",
                        tint = FilmAmber,
                        modifier = Modifier
                            .offset { IntOffset(0, sunIconY.toInt()) }
                            .size(20.dp),
                    )
                }

                if (evDragging || kotlin.math.abs(evBias) > 0.04f) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xCC0D0E11))
                            .border(0.75.dp, FilmAmber.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    ) {
                        MonoText(
                            text = String.format(Locale.US, "%+.1f EV", evBias),
                            color = FilmAmber,
                            size = 9,
                            weight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AfLockBadge(
    focusDiopters: Float,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (focusDiopters > 0.01f) {
        val m = 1f / focusDiopters
        "AF LOCK · ${"%.2f".format(Locale.US, m)}m"
    } else if (focusDiopters == 0f) {
        "AF LOCK · INF"
    } else {
        "AF LOCK"
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(SpecPillRadius))
            .background(Color(0xDD14161A))
            .border(1.dp, FilmAmber.copy(alpha = 0.85f), RoundedCornerShape(SpecPillRadius))
            .clickable(onClick = onUnlock)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = MFilmIcons.Lock,
            contentDescription = "Focus Locked — tap to unlock",
            tint = FilmAmber,
            modifier = Modifier.size(12.dp),
        )
        MonoText(label, color = FilmAmber, size = 10, weight = FontWeight.Bold)
        MonoText("UNLOCK", color = TextDim, size = 9, weight = FontWeight.Medium)
    }
}

/**
 * Icon-only STILL (`Camera`) vs CINE (`Video`) switcher built with Lucide vector paths.
 */
@Composable
private fun ModeIconSwitch(
    captureMode: CaptureMode,
    isRecording: Boolean,
    onSelect: (CaptureMode) -> Unit,
    keyWidth: Dp = 48.dp,
    keyHeight: Dp = 48.dp,
    gap: Dp = 4.dp,
    iconSize: Dp = 20.dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ModeIconKey(
            icon = MFilmIcons.StillCamera,
            contentDescription = "Still Photography Mode",
            selected = captureMode == CaptureMode.PHOTO,
            accent = FilmAmber,
            enabled = !isRecording,
            width = keyWidth,
            height = keyHeight,
            iconSize = iconSize,
            onClick = { onSelect(CaptureMode.PHOTO) },
        )
        ModeIconKey(
            icon = MFilmIcons.CineCamera,
            contentDescription = "Cinema Video Mode",
            selected = captureMode == CaptureMode.VIDEO,
            accent = SpecRedText,
            enabled = !isRecording,
            width = keyWidth,
            height = keyHeight,
            iconSize = iconSize,
            onClick = { onSelect(CaptureMode.VIDEO) },
        )
    }
}

@Composable
private fun ModeIconKey(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    accent: Color,
    enabled: Boolean,
    width: Dp,
    height: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(SpecPillRadius)
    val bg = if (selected) ElevatedSurface else CardSurface.copy(alpha = 0.72f)
    val borderColor = if (selected) accent else HairlineRule
    val tint = when {
        selected -> accent
        !enabled -> TextFaint
        else -> TextDim
    }
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(shape)
            .background(bg)
            .border(width = if (selected) 1.2.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(accent),
            )
        }
    }
}

@Composable
private fun StillMeterBadge(
    settings: CaptureSettings,
    rollState: RollState,
    deviceHealth: DeviceHealth,
    stats: StreamStats,
    equivFocalMm: Int,
    modifier: Modifier = Modifier,
) {
    val aspectLabel = AspectGuide.fromRatio(settings.guideAspect).label
    val evStr = String.format(Locale.US, "%+.1f EV", settings.filmPushEv)
    val afStr = if (settings.focusDiopters < 0f) "AF" else "MF"
    val expTag = if (settings.exposure.auto) {
        "AUTO $afStr"
    } else {
        val ns = settings.exposure.effectiveShutterNs(settings.fps).coerceAtLeast(1L)
        val denom = (1_000_000_000.0 / ns).toInt().coerceAtLeast(1)
        "1/$denom · ISO ${settings.exposure.iso} · $afStr"
    }
    val extraTag = when {
        rollState.enabled -> " · #${rollState.rollNumber} ${rollState.frameCount}/${rollState.capacity}"
        deviceHealth.thermalStatus != "OK" -> " · ${deviceHealth.thermalStatus}"
        stats.fps > 1f -> " · ${equivFocalMm}mm"
        else -> ""
    }
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(ScrimHud)
            .border(1.dp, HairlineScrim, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MonoText(aspectLabel, color = TextPrimary, size = 10, weight = FontWeight.Bold)
        MonoText("·", color = TextFaint, size = 10)
        MonoText(
            text = evStr,
            color = if (settings.filmPushEv != 0f) FilmAmber else TextDim,
            size = 10,
            weight = FontWeight.Bold,
        )
        MonoText("·", color = TextFaint, size = 10)
        MonoText("$expTag$extraTag", color = TextPrimary, size = 10, weight = FontWeight.Medium)
    }
}

@Composable
private fun CineTelemetryBadge(
    settings: CaptureSettings,
    isRecording: Boolean,
    timecodeText: String,
    slateInfo: SlateInfo,
    deviceHealth: DeviceHealth,
    compactSingleLine: Boolean,
    modifier: Modifier = Modifier,
) {
    val shutterText = remember(settings.exposure, settings.fps) {
        val ns = settings.exposure.effectiveShutterNs(settings.fps).coerceAtLeast(1L)
        val denom = (1_000_000_000.0 / ns).toInt().coerceAtLeast(1)
        if (settings.exposure.shutterNs == 0L) "${settings.exposure.shutterAngle.toInt()}°" else "1/$denom"
    }
    val isoText = if (settings.exposure.auto) "AUTO" else "ISO ${settings.exposure.iso}"
    val focusText = remember(settings.focusDiopters) {
        when {
            settings.focusDiopters < 0f -> "C-AF"
            settings.focusDiopters <= 0.05f -> "INF"
            else -> String.format(Locale.US, "%.1fm", 1f / settings.focusDiopters)
        }
    }
    val codecText = if (settings.outputMode.name == "CINEMA_DNG") "CDNG" else if (settings.codec.name == "HEVC") "HEVC" else "AVC"
    val storageText = if (deviceHealth.freeStorageGb > 0f) "${deviceHealth.freeStorageGb.toInt()}G" else "${settings.bitrateMbps}M"
    val shape = RoundedCornerShape(SpecPillRadius)
    val borderColor = if (isRecording) FilmVermilion else FilmVermilion.copy(alpha = 0.65f)

    Column(
        modifier = modifier
            .clip(shape)
            .background(ScrimHud)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (compactSingleLine) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isRecording) FilmVermilion else TextFaint),
                )
                MonoText(
                    text = "$timecodeText · ${settings.fps}P · $shutterText · $isoText · $focusText · $codecText $storageText",
                    color = TextPrimary,
                    size = 10,
                    weight = FontWeight.Bold,
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isRecording) FilmVermilion else TextFaint),
                )
                MonoText(
                    text = "${if (isRecording) "REC " else ""}$timecodeText · ${slateInfo.roll} T${slateInfo.take}",
                    color = if (isRecording) SpecRedText else TextPrimary,
                    size = 10,
                    weight = FontWeight.Bold,
                )
            }
            MonoText(
                text = "${settings.fps}P · $shutterText · $isoText · $focusText · $codecText $storageText",
                color = TextDim,
                size = 9,
                weight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun ActiveFilmSwatchButton(
    settings: CaptureSettings,
    activeStock: FilmStock?,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFilm = settings.colorPipelineMode == ColorPipelineMode.FILM_STOCK && activeStock != null
    val bg = if (isFilm) parseHexColor(activeStock!!.badge.bgHex, CardSurface) else ElevatedSurface
    val accent = if (isFilm) parseHexColor(activeStock!!.badge.accentHex, FilmAmber) else LiveGreen
    val fg = contrastForegroundFor(bg)
    val shortTitle = if (isFilm) {
        activeStock!!.name.uppercase()
            .replace("CINESTILL ", "")
            .replace("FUJICHROME ", "")
            .replace("KODAK ", "")
            .replace(Regex("\\s+\\d{2,4}$"), "")
    } else {
        settings.logProfile.name.take(7)
    }
    val subLine = if (isFilm) {
        val push = if (settings.filmPushEv == 0f) "" else String.format(Locale.US, " · %+.0f", settings.filmPushEv)
        "${activeStock!!.boxIso}$push"
    } else {
        "LOG"
    }
    val shape = RoundedCornerShape(SpecPillRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(width = if (expanded) 1.5.dp else 1.dp, color = accent, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Active Film Look $shortTitle, tap to expand film strip" },
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accent),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FilmTitleText(
                text = shortTitle,
                color = fg,
                size = 11,
                weight = FontWeight.Bold,
                maxLines = 1,
            )
            MonoText(
                text = subLine,
                color = fg.copy(alpha = 0.85f),
                size = 8,
                weight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun QuickFilmStrip(
    stocks: List<FilmStock>,
    activeStockKey: String,
    isFilmPipeline: Boolean,
    previewLoader: suspend (FilmStock) -> Bitmap?,
    onSelectStock: (FilmStock) -> Unit,
    onOpenAll: () -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(end = 4.dp),
    ) {
        items(stocks, key = { it.key }) { stock ->
            val selected = isFilmPipeline && stock.key == activeStockKey
            val bg = parseHexColor(stock.badge.bgHex, CardSurface)
            val accent = parseHexColor(stock.badge.accentHex, FilmAmber)
            val fg = contrastForegroundFor(bg)
            val shape = RoundedCornerShape(SpecCellRadius)
            val previewBmp by produceState<Bitmap?>(initialValue = null, key1 = stock.key) {
                value = previewLoader(stock)
            }

            Column(
                modifier = Modifier
                    .width(80.dp)
                    .clip(shape)
                    .background(if (selected) bg else CardSurface)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) accent else HairlineRule,
                        shape = shape,
                    )
                    .clickable { onSelectStock(stock) },
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(if (selected) accent else HairlineRule),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(bg.copy(alpha = 0.45f)),
                ) {
                    previewBmp?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "${stock.name} preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) {
                    FilmTitleText(
                        text = stock.name.uppercase(),
                        color = if (selected) fg else TextPrimary,
                        size = 10,
                        weight = FontWeight.Bold,
                    )
                    MonoText(
                        text = "ISO ${stock.boxIso}",
                        color = if (selected) fg.copy(alpha = 0.85f) else TextFaint,
                        size = 9,
                    )
                }
            }
        }

        item {
            val shape = RoundedCornerShape(SpecCellRadius)
            Row(
                modifier = Modifier
                    .defaultMinSize(minWidth = 58.dp, minHeight = 78.dp)
                    .clip(shape)
                    .background(ElevatedSurface)
                    .border(1.dp, FilmAmber.copy(alpha = 0.65f), shape)
                    .clickable(onClick = onOpenAll)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = MFilmIcons.FilmRoll,
                    contentDescription = "All 68 Film Stocks",
                    tint = FilmAmber,
                    modifier = Modifier.size(16.dp),
                )
                MonoText("68", color = FilmAmber, size = 11, weight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FocusPullRowControls(
    focusAMarked: Boolean,
    focusBMarked: Boolean,
    onMarkA: () -> Unit,
    onMarkB: () -> Unit,
    onRunPull: () -> Unit,
    modifier: Modifier = Modifier,
    compactDock: Boolean = false,
    translucent: Boolean = false,
) {
    val bg = if (translucent) ScrimDock else CardSurface
    val border = if (translucent) HairlineScrim else HairlineRule
    Row(
        modifier = modifier
            .height(48.dp)
            .specCell(bg = bg, border = border)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val btnW = if (compactDock) 36.dp else 44.dp
        MarkFocusButton("A", focusAMarked, onMarkA, Modifier.size(width = btnW, height = 40.dp))
        MarkFocusButton("B", focusBMarked, onMarkB, Modifier.size(width = btnW, height = 40.dp))
        PullExecuteButton(
            enabled = focusAMarked && focusBMarked,
            compactLabel = compactDock || translucent,
            onClick = onRunPull,
            modifier = Modifier
                .defaultMinSize(minWidth = if (compactDock) 44.dp else 56.dp, minHeight = 40.dp)
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun MarkFocusButton(
    label: String,
    marked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(SpecCellRadius))
            .background(if (marked) ElevatedSurface else Color.Transparent)
            .border(1.dp, if (marked) FilmAmber else HairlineRule, RoundedCornerShape(SpecCellRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        MonoText(label, color = if (marked) FilmAmber else TextDim, size = 11, weight = FontWeight.Bold)
    }
}

@Composable
private fun PullExecuteButton(
    enabled: Boolean,
    compactLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(SpecCellRadius))
            .background(if (enabled) FilmAmber else ElevatedSurface)
            .border(
                1.dp,
                if (enabled) FilmAmber else HairlineRule,
                RoundedCornerShape(SpecCellRadius),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        MonoText(
            text = if (compactLabel) "PULL" else "PULL A→B",
            color = if (enabled) Viewfinder else TextFaint,
            size = 10,
            weight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PortraitBottomActionRow(
    captureMode: CaptureMode,
    isCine: Boolean,
    isRecording: Boolean,
    isCapturingPhoto: Boolean,
    settings: CaptureSettings,
    activeStock: FilmStock?,
    filmStripExpanded: Boolean,
    rollState: RollState,
    latestItem: GalleryItem?,
    activeSheet: ActiveSheet,
    onModeSelect: (CaptureMode) -> Unit,
    onToggleFilmStrip: () -> Unit,
    onOpenFilmShelf: () -> Unit,
    onShutterOrRecord: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenQuickControls: () -> Unit,
    onOpenStudio: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
    ) {
        val tight = maxWidth < 344.dp
        val cineLeftW = if (tight) 38.dp else 44.dp

        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            horizontalArrangement = Arrangement.spacedBy(if (isCine) 4.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isCine) {
                GalleryThumbButton(
                    item = latestItem,
                    rollState = rollState,
                    onClick = onOpenGallery,
                    size = 48.dp,
                )
                ActiveFilmSwatchButton(
                    settings = settings,
                    activeStock = activeStock,
                    expanded = filmStripExpanded,
                    onClick = onToggleFilmStrip,
                    modifier = Modifier
                        .width(if (tight) 68.dp else 76.dp)
                        .height(48.dp),
                )
            } else {
                ModeIconSwitch(
                    captureMode = captureMode,
                    isRecording = isRecording,
                    onSelect = onModeSelect,
                    keyWidth = cineLeftW,
                    keyHeight = 48.dp,
                    gap = 4.dp,
                    iconSize = 19.dp,
                )
                IconSquareButton(
                    icon = MFilmIcons.FilmRoll,
                    contentDescription = "Film & Log Looks",
                    onClick = onOpenFilmShelf,
                    selected = activeSheet == ActiveSheet.FILM_SHELF,
                    accent = FilmAmber,
                    width = cineLeftW,
                    height = 48.dp,
                    iconSize = 20.dp,
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.Center)) {
            ShutterRecordButton(
                isCine = isCine,
                isRecording = isRecording,
                busy = isCapturingPhoto,
                onClick = onShutterOrRecord,
                buttonSize = 68.dp,
            )
        }

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconSquareButton(
                icon = MFilmIcons.Sliders,
                contentDescription = "Optics & Exposure",
                onClick = onOpenQuickControls,
                selected = activeSheet == ActiveSheet.QUICK_CONTROLS,
                size = 48.dp,
                iconSize = 20.dp,
            )
            IconSquareButton(
                icon = MFilmIcons.Settings,
                contentDescription = "Studio Settings",
                onClick = onOpenStudio,
                selected = activeSheet == ActiveSheet.STUDIO_SETTINGS,
                size = 48.dp,
                iconSize = 20.dp,
            )
        }
    }
}

@Composable
private fun LandscapeRightRail(
    captureMode: CaptureMode,
    isCine: Boolean,
    isRecording: Boolean,
    isCapturingPhoto: Boolean,
    settings: CaptureSettings,
    activeStock: FilmStock?,
    filmStripExpanded: Boolean,
    rollState: RollState,
    latestItem: GalleryItem?,
    slateInfo: SlateInfo,
    activeSheet: ActiveSheet,
    onModeSelect: (CaptureMode) -> Unit,
    onToggleFilmStripOrOpenShelf: () -> Unit,
    onShutterOrRecord: () -> Unit,
    onOpenQuickControls: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenStudio: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .background(ScrimRail)
            .border(1.dp, HairlineRule)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.End + WindowInsetsSides.Top + WindowInsetsSides.Bottom,
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Slot 1: Lucide Icon-Only Mode Switch [Camera | Video]
            ModeIconSwitch(
                captureMode = captureMode,
                isRecording = isRecording,
                onSelect = onModeSelect,
                keyWidth = 36.dp,
                keyHeight = 46.dp,
                gap = 4.dp,
                iconSize = 18.dp,
            )

            // Slot 2: Stock Swatch / Look Capsule
            if (!isCine) {
                ActiveFilmSwatchButton(
                    settings = settings,
                    activeStock = activeStock,
                    expanded = filmStripExpanded,
                    onClick = onToggleFilmStripOrOpenShelf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                )
            } else {
                val lookTag = if (settings.colorPipelineMode == ColorPipelineMode.FILM_STOCK && activeStock != null) {
                    activeStock.name.uppercase().take(7)
                } else {
                    settings.logProfile.name.take(7)
                }
                val shape = RoundedCornerShape(SpecPillRadius)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(shape)
                        .background(CardSurface)
                        .border(1.dp, HairlineScrim, shape)
                        .clickable(role = Role.Button, onClick = onToggleFilmStripOrOpenShelf)
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    MonoText(lookTag, color = FilmAmber, size = 9, weight = FontWeight.Bold)
                    MonoText("${slateInfo.roll} T${slateInfo.take}", color = TextDim, size = 8)
                }
            }

            // Slot 3: Tactile Shutter / CINE REC
            ShutterRecordButton(
                isCine = isCine,
                isRecording = isRecording,
                busy = isCapturingPhoto,
                onClick = onShutterOrRecord,
                buttonSize = 68.dp,
            )

            // Slot 4: Optics & Studio Lucide Keycaps side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconSquareButton(
                    icon = MFilmIcons.Sliders,
                    contentDescription = "Optics & Exposure",
                    onClick = onOpenQuickControls,
                    selected = activeSheet == ActiveSheet.QUICK_CONTROLS,
                    width = 36.dp,
                    height = 48.dp,
                    iconSize = 18.dp,
                )
                IconSquareButton(
                    icon = MFilmIcons.Settings,
                    contentDescription = "Studio Settings",
                    onClick = onOpenStudio,
                    selected = activeSheet == ActiveSheet.STUDIO_SETTINGS,
                    width = 36.dp,
                    height = 48.dp,
                    iconSize = 18.dp,
                )
            }

            // Slot 5: Gallery Contact Sheet Thumbnail
            GalleryThumbButton(
                item = latestItem,
                rollState = rollState,
                onClick = onOpenGallery,
                size = 52.dp,
            )
        }
    }
}

@Composable
private fun ShutterRecordButton(
    isCine: Boolean,
    isRecording: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    buttonSize: Dp = 68.dp,
) {
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (busy) 0.90f else 1.0f,
        animationSpec = tween(durationMillis = 90),
        label = "shutterScale",
    )
    val outerBorder = if (isCine) FilmAmber else TextDim
    val innerColor = FilmVermilion
    val innerShape = if (isCine && isRecording) RoundedCornerShape(8.dp) else CircleShape
    val innerSize = if (isCine && isRecording) buttonSize * 0.42f else buttonSize * 0.78f

    Box(
        modifier = Modifier
            .size(buttonSize)
            .scale(scale)
            .clip(CircleShape)
            .background(DarkroomSurface)
            .border(2.5.dp, outerBorder, CircleShape)
            .clickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .semantics {
                contentDescription = if (isCine) {
                    if (isRecording) "Stop Video Recording" else "Start Video Recording"
                } else {
                    "Capture Photograph"
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(innerSize)
                .clip(innerShape)
                .background(if (busy) innerColor.copy(alpha = 0.65f) else innerColor),
        )
    }
}

@Composable
private fun GalleryThumbButton(
    item: GalleryItem?,
    rollState: RollState,
    onClick: () -> Unit,
    size: Dp = 48.dp,
) {
    val ctx = LocalContext.current
    val thumb by produceState<Bitmap?>(initialValue = null, item?.id, item?.uri, item?.filePath) {
        value = if (item == null) null else withContext(Dispatchers.IO) {
            loadThumbBitmap(ctx, item, 180)
        }
    }
    val shape = RoundedCornerShape(SpecPillRadius)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(CardSurface)
            .border(1.dp, if (rollState.enabled && rollState.frameCount > 0) FilmAmber else HairlineRule, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Open Contact Sheet Gallery" },
        contentAlignment = Alignment.Center,
    ) {
        if (thumb != null) {
            Image(
                bitmap = thumb!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = MFilmIcons.GalleryGrid,
                contentDescription = null,
                tint = TextDim,
                modifier = Modifier.size(20.dp),
            )
        }
        if (rollState.enabled && rollState.frameCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xDD0D0E10))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                MonoText("${rollState.frameCount}", color = FilmAmber, size = 9, weight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CameraStatusBannerHost(
    uiMessage: String?,
    engineState: com.cinemacamera.domain.EngineState,
    pendingCrash: com.cinemacamera.app.diagnostics.CrashRecord?,
    onDismissUiMessage: () -> Unit,
    onDismissCrash: () -> Unit,
    onRetry: () -> Unit,
    onReport: (errorMessage: String?, crash: com.cinemacamera.app.diagnostics.CrashRecord?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bannerCrash = pendingCrash.takeIf {
        engineState.phase != EnginePhase.ERROR && uiMessage == null && it != null
    }
    TransientBanner(
        message = when {
            bannerCrash != null -> "Halide recovered from an unexpected close"
            else -> uiMessage ?: engineState.message
        },
        onDismiss = {
            if (bannerCrash != null) onDismissCrash() else onDismissUiMessage()
        },
        actionLabel = when {
            engineState.phase == EnginePhase.ERROR -> "RETRY"
            bannerCrash != null -> "REPORT"
            else -> null
        },
        onAction = {
            if (bannerCrash != null) onReport(null, bannerCrash) else onRetry()
        },
        secondaryActionLabel = when {
            engineState.phase == EnginePhase.ERROR -> "REPORT"
            bannerCrash != null -> "DISMISS"
            else -> null
        },
        onSecondaryAction = {
            if (engineState.phase == EnginePhase.ERROR) onReport(engineState.message, null) else if (bannerCrash != null) onDismissCrash()
        },
        modifier = modifier,
    )
}

@Composable
private fun TransientBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .clip(RoundedCornerShape(SpecPillRadius))
                .background(Color(0xEE15171A))
                .border(1.dp, FilmAmber.copy(alpha = 0.7f), RoundedCornerShape(SpecPillRadius))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LabelText(
                text = message ?: "",
                color = TextPrimary,
                size = 12,
                maxLines = 2,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(FilmAmber)
                        .clickable(onClick = onAction)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MonoText(actionLabel, color = Color.Black, size = 10, weight = FontWeight.Bold)
                }
            }
            if (!secondaryActionLabel.isNullOrBlank() && onSecondaryAction != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CardSurface)
                        .border(1.dp, HairlineRule, RoundedCornerShape(6.dp))
                        .clickable(onClick = onSecondaryAction)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MonoText(secondaryActionLabel, color = TextPrimary, size = 10, weight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DismissibleTranslucentOverlay(
    onDismiss: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.14f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
        content = content,
    )
}

private fun BoxScope.sheetPlacementModifier(
    isLandscape: Boolean,
    portraitHeightFraction: Float,
    landscapeWidthFraction: Float,
): Modifier = if (isLandscape) {
    Modifier
        .align(Alignment.CenterEnd)
        .fillMaxHeight()
        .fillMaxWidth(landscapeWidthFraction)
} else {
    Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .fillMaxHeight(portraitHeightFraction)
}

@Composable
private fun Modifier.consumeSheetTaps(): Modifier = clickable(
    indication = null,
    interactionSource = remember { MutableInteractionSource() },
    onClick = {},
)

@Composable
private fun SheetHostOverlay(
    activeSheet: ActiveSheet,
    isLandscape: Boolean,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
) {
    when (activeSheet) {
        ActiveSheet.NONE -> Unit
        ActiveSheet.FILM_SHELF -> DismissibleTranslucentOverlay(onDismiss = onDismiss) {
            FilmShelfSheet(
                viewModel = viewModel,
                isLandscape = isLandscape,
                onDismiss = onDismiss,
                modifier = sheetPlacementModifier(isLandscape, portraitHeightFraction = 0.56f, landscapeWidthFraction = 0.54f)
                    .consumeSheetTaps(),
            )
        }
        ActiveSheet.QUICK_CONTROLS -> DismissibleTranslucentOverlay(onDismiss = onDismiss) {
            QuickControlsSheet(
                viewModel = viewModel,
                isLandscape = isLandscape,
                onDismiss = onDismiss,
                modifier = sheetPlacementModifier(isLandscape, portraitHeightFraction = 0.56f, landscapeWidthFraction = 0.48f)
                    .consumeSheetTaps(),
            )
        }
        ActiveSheet.STUDIO_SETTINGS -> DismissibleTranslucentOverlay(onDismiss = onDismiss) {
            StudioSettingsSheet(
                viewModel = viewModel,
                isLandscape = isLandscape,
                onDismiss = onDismiss,
                modifier = sheetPlacementModifier(isLandscape, portraitHeightFraction = 0.72f, landscapeWidthFraction = 0.56f)
                    .consumeSheetTaps(),
            )
        }
        ActiveSheet.GALLERY -> GalleryScreen(
            viewModel = viewModel,
            onDismiss = onDismiss,
        )
    }
}

private fun loadThumbBitmap(
    context: android.content.Context,
    item: GalleryItem,
    maxDim: Int,
): Bitmap? = runCatching {
    val path = item.filePath
    val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    if (path != null && File(path).exists()) {
        BitmapFactory.decodeFile(path, optsBounds)
        val scale = maxOf(1, maxOf(optsBounds.outWidth, optsBounds.outHeight) / maxDim)
        BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = scale })
    } else if (item.uri.isNotBlank()) {
        val uri = android.net.Uri.parse(item.uri)
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, optsBounds)
        }
        val scale = maxOf(1, maxOf(optsBounds.outWidth, optsBounds.outHeight) / maxDim)
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = scale })
        }
    } else {
        null
    }
}.getOrNull()
