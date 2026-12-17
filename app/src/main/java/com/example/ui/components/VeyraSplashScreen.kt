package com.example.ui.components

import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import kotlinx.coroutines.delay

/**
 * Splash Screen animado de arranque con el logo oficial de Veyra (`R.raw.veyra_splash`).
 * Reproduce la animación completa una sola vez sobre fondo negro puro (#000000) sin interrumpir
 * audio externo y da paso automáticamente a la aplicación al finalizar.
 */
@Composable
fun VeyraSplashScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {}

  val context = LocalContext.current
  val currentOnFinished by rememberUpdatedState(onFinished)
  val isRobolectric = remember { Build.FINGERPRINT.contains("robolectric", ignoreCase = true) }
  var completed by remember { mutableStateOf(false) }
  var activeVideoView by remember { mutableStateOf<VideoView?>(null) }

  fun finishOnce() {
    if (!completed) {
      completed = true
      currentOnFinished()
    }
  }

  LaunchedEffect(isRobolectric) {
    if (isRobolectric) {
      finishOnce()
    } else {
      // Respaldo de seguridad si algún dispositivo no dispara OnCompletion
      delay(7500L)
      finishOnce()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching { activeVideoView?.stopPlayback() }
      activeVideoView = null
    }
  }

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .testTag("veyra_splash_screen"),
  ) {
    if (!isRobolectric) {
      val videoUri = remember(context) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.veyra_splash}")
      }
      AndroidView(
        factory = { ctx ->
          val container = FrameLayout(ctx).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          }
          val videoView = VideoView(ctx).apply {
            layoutParams = FrameLayout.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
              Gravity.CENTER,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              setAudioFocusRequest(AudioManager.AUDIOFOCUS_NONE)
            }
            setOnPreparedListener { mediaPlayer ->
              mediaPlayer.isLooping = false
              runCatching { mediaPlayer.setVolume(0f, 0f) }
              start()
            }
            setOnCompletionListener {
              finishOnce()
            }
            setOnErrorListener { _, _, _ ->
              finishOnce()
              true
            }
            setVideoURI(videoUri)
          }
          activeVideoView = videoView
          container.addView(videoView)
          container
        },
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}
