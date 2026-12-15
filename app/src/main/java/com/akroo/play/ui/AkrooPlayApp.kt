package com.akroo.play.ui

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.ExternalVideoRequest
import com.akroo.play.R
import com.akroo.play.data.model.VideoItem
import com.akroo.play.media.MediaRepository
import com.akroo.play.navigation.Screen
import com.akroo.play.player.AkrooPlayerManager
import com.akroo.play.ui.screens.FolderDetailScreen
import com.akroo.play.ui.screens.HomeScreen
import com.akroo.play.ui.screens.PlayerScreen
import com.akroo.play.ui.screens.SearchScreen
import com.akroo.play.ui.screens.SettingsScreen
import com.akroo.play.ui.theme.AkrooPlayTheme
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusRoyalPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AkrooPlayApp(
    playerManager: AkrooPlayerManager,
    mediaRepository: MediaRepository,
    isInPipMode: Boolean,
    externalVideoRequest: ExternalVideoRequest? = null,
    onExternalVideoHandled: (Long) -> Unit = {},
    onPlayerScreenActive: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val favorites by prefs.favoritesFlow.collectAsState()
    val allVideos by mediaRepository.videosFlow.collectAsState()

    var showSplash by remember { mutableStateOf(externalVideoRequest == null) }

    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(850L)
            showSplash = false
        }
    }

    LaunchedEffect(externalVideoRequest?.id) {
        val request = externalVideoRequest ?: return@LaunchedEffect
        showSplash = false
        try {
            val resolved = mediaRepository.resolveExternalUri(request.uri)
            playerManager.playVideo(resolved, listOf(resolved))
            if (navController.currentDestination?.route != Screen.Player.route) {
                navController.navigate(Screen.Player.route) {
                    launchSingleTop = true
                }
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open selected video", Toast.LENGTH_SHORT).show()
        } finally {
            onExternalVideoHandled(request.id)
        }
    }

    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val isPlayer = destination.route == Screen.Player.route
            onPlayerScreenActive(isPlayer)
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    AkrooPlayTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
            // HOME SCREEN
            composable(Screen.Home.route) {
                HomeScreen(
                    mediaRepository = mediaRepository,
                    onVideoClick = { video, playlist ->
                        playerManager.playVideo(video, playlist)
                        navController.navigate(Screen.Player.route)
                    },
                    onMomentClick = { moment ->
                        playerManager.playMoment(moment, allVideos)
                        navController.navigate(Screen.Player.route)
                    },
                    onExternalUriPicked = { uri ->
                        scope.launch {
                            val resolved = mediaRepository.resolveExternalUri(uri)
                            playerManager.playVideo(resolved, listOf(resolved))
                            navController.navigate(Screen.Player.route)
                        }
                    },
                    onFolderClick = { folder ->
                        navController.navigate(
                            Screen.FolderDetail.createRoute(folder.bucketId, folder.name)
                        )
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onSettingsClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            // FOLDER DETAIL SCREEN
            composable(
                route = Screen.FolderDetail.route,
                arguments = listOf(
                    navArgument("bucketId") { type = NavType.StringType },
                    navArgument("folderName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val bucketId = backStackEntry.arguments?.getString("bucketId") ?: ""
                val rawFolderName = backStackEntry.arguments?.getString("folderName") ?: ""
                val folderName = try {
                    java.net.URLDecoder.decode(rawFolderName, "UTF-8")
                } catch (_: Exception) {
                    rawFolderName
                }

                FolderDetailScreen(
                    bucketId = bucketId,
                    folderName = folderName,
                    allVideos = allVideos,
                    mediaRepository = mediaRepository,
                    onVideoClick = { video, folderPlaylist ->
                        playerManager.playVideo(video, folderPlaylist)
                        navController.navigate(Screen.Player.route)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            // SEARCH SCREEN
            composable(Screen.Search.route) {
                SearchScreen(
                    allVideos = allVideos,
                    mediaRepository = mediaRepository,
                    onVideoClick = { video, filteredList ->
                        playerManager.playVideo(video, filteredList)
                        navController.navigate(Screen.Player.route)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            // SETTINGS SCREEN
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    mediaRepository = mediaRepository
                )
            }

            // PLAYER SCREEN
            composable(Screen.Player.route) {
                PlayerScreen(
                    playerManager = playerManager,
                    isInPipMode = isInPipMode,
                    onBackClick = {
                        playerManager.stopTemporarySpeed()
                        playerManager.stopPlayback()
                        navController.popBackStack()
                    }
                )
            }
        }

            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut(animationSpec = tween(durationMillis = 320))
            ) {
                AkrooSplashOverlay()
            }
        }
    }
}

@Composable
private fun AkrooSplashOverlay() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val logoScale by animateFloatAsState(
        targetValue = if (started) 1.0f else 0.86f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splash_logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (started) 1.0f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "splash_logo_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusAmoledBlack),
        contentAlignment = Alignment.Center
    ) {
        // Subtle purple radial lighting behind logo
        Box(
            modifier = Modifier
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            NexusRoyalPurple.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = logoScale
                scaleY = logoScale
                alpha = logoAlpha
            }
        ) {
            Image(
                painter = painterResource(id = R.drawable.akroo_logo),
                contentDescription = "AKROO PLAY",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(148.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = NexusRoyalPurple,
                trackColor = NexusElevatedSurface
            )
        }
    }
}
