package com.example.ui

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AshDark
import com.example.ui.theme.AshLight
import com.example.ui.theme.AshMid
import com.example.ui.theme.CharcoalSoft
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberPrimary
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PaperEdgeTint
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperInkMuted
import kotlin.math.PI
import kotlin.math.sin

private const val BURN_DURATION_MS = 2500
private const val AMBIENT_CYCLE_MS = 24000
private const val MAX_NOTE_CHARS = 300
private const val SHOW_COUNTER_THRESHOLD = 200
private const val CRACKLE_BASE_VOLUME = 0.42f

@Composable
fun BurnItScreen(modifier: Modifier = Modifier) {
  // Strictly in-memory state: when the burn finishes, the note is discarded permanently.
  var noteText by remember { mutableStateOf("") }
  var phase by remember { mutableStateOf(BurnPhase.WRITING) }
  var burnSeed by remember { mutableIntStateOf(42) }

  val burnProgress = remember { Animatable(0f) }
  val particles = remember(burnSeed) { createBurnParticles(burnSeed) }
  val ambientMotes = remember { createAmbientMotes() }

  val ambientTransition = rememberInfiniteTransition(label = "ambient_motes")
  val ambientTime by ambientTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = AMBIENT_CYCLE_MS, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "ambient_time",
  )

  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusRequester = remember { FocusRequester() }

  var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

  DisposableEffect(Unit) {
    onDispose {
      activePlayer?.runCatching {
        if (isPlaying) stop()
        release()
      }
      activePlayer = null
    }
  }

  // Root-relative geometry so the unclipped smoke & spark canvas aligns seamlessly over the paper
  var rootOrigin by remember { mutableStateOf(Offset.Zero) }
  var paperOriginInRoot by remember { mutableStateOf(Offset.Zero) }
  var paperSize by remember { mutableStateOf(Size.Zero) }

  // Choreograph the ~2.5s burn animation + subtle crackle audio, then wipe the text from memory
  LaunchedEffect(phase) {
    if (phase == BurnPhase.BURNING) {
      val player = runCatching {
        MediaPlayer.create(context.applicationContext, R.raw.burn_crackle)?.apply {
          setVolume(CRACKLE_BASE_VOLUME, CRACKLE_BASE_VOLUME)
          start()
        }
      }.getOrNull()
      activePlayer = player

      try {
        burnProgress.snapTo(0f)
        burnProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(
            durationMillis = BURN_DURATION_MS,
            easing = CubicBezierEasing(0.32f, 0.0f, 0.38f, 1.0f),
          ),
        ) {
          val fade = 1f - ((value - 0.72f) / 0.28f).coerceIn(0f, 1f)
          val volume = CRACKLE_BASE_VOLUME * fade
          player?.runCatching { setVolume(volume, volume) }
        }
      } finally {
        player?.runCatching {
          if (isPlaying) stop()
          release()
        }
        activePlayer = null
      }

      noteText = ""
      burnProgress.snapTo(0f)
      phase = BurnPhase.ASH
    }
  }

  val isBurning = phase == BurnPhase.BURNING
  val progress = burnProgress.value
  val hearthIntensity = if (isBurning) {
    sin(progress * PI).toFloat().coerceIn(0f, 1f)
  } else {
    0f
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .onGloballyPositioned { rootOrigin = it.positionInRoot() }
      .drawBehind {
        drawAmbientHearthGlow(hearthIntensity)
        drawAmbientMotes(
          timeFraction = ambientTime,
          motes = ambientMotes,
          burnIntensity = hearthIntensity,
        )
      },
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .imePadding()
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Quiet, minimal serif/sans header mark
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.app_name).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AshMid.copy(alpha = if (isBurning) 0.45f else 0.78f),
      )

      Spacer(modifier = Modifier.weight(1f))

      AnimatedContent(
        targetState = phase == BurnPhase.ASH,
        transitionSpec = {
          fadeIn(tween(durationMillis = 700, easing = FastOutSlowInEasing)) togetherWith
            fadeOut(tween(durationMillis = 280))
        },
        label = "ritual_phase_transition",
      ) { isAsh ->
        if (!isAsh) {
          PaperRitualSection(
            noteText = noteText,
            onNoteChange = { updated ->
              if (!isBurning && updated.length <= MAX_NOTE_CHARS) {
                noteText = updated
              }
            },
            isBurning = isBurning,
            burnProgress = progress,
            focusRequester = focusRequester,
            onPaperBounds = { origin, size ->
              paperOriginInRoot = origin
              paperSize = size
            },
            onBurnClick = {
              if (noteText.isNotBlank() && !isBurning) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                focusManager.clearFocus()
                keyboardController?.hide()
                phase = BurnPhase.BURNING
              }
            },
          )
        } else {
          AshRestSection(
            onWriteAnother = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              noteText = ""
              burnSeed += 17
              phase = BurnPhase.WRITING
            },
          )
        }
      }

      Spacer(modifier = Modifier.weight(1.15f))
    }

    // Unclipped overlay canvas for rising smoke wisps, flying embers, and tumbling ash flakes
    if (isBurning && paperSize != Size.Zero) {
      val burningDescription = stringResource(R.string.cd_burning_paper)
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .semantics { contentDescription = burningDescription },
      ) {
        drawBurnAtmosphere(
          progress = progress,
          particles = particles,
          paperOrigin = paperOriginInRoot - rootOrigin,
          paperSize = paperSize,
        )
      }
    }
  }
}

@Composable
private fun PaperRitualSection(
  noteText: String,
  onNoteChange: (String) -> Unit,
  isBurning: Boolean,
  burnProgress: Float,
  focusRequester: FocusRequester,
  onPaperBounds: (Offset, Size) -> Unit,
  onBurnClick: () -> Unit,
) {
  val canBurn = noteText.isNotBlank() && !isBurning
  val shadowAlpha = if (isBurning) (1f - (burnProgress / 0.55f).coerceIn(0f, 1f)) else 1f
  val buttonAlpha = if (isBurning) (1f - (burnProgress / 0.22f).coerceIn(0f, 1f)) else 1f
  val curlAmount = if (isBurning) (burnProgress / 0.85f).coerceIn(0f, 1f) else 0f

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .widthIn(max = 520.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Tactile sheet of cream paper that gently curls and lifts as heat rises
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .onGloballyPositioned { coords ->
          onPaperBounds(
            coords.positionInRoot(),
            Size(coords.size.width.toFloat(), coords.size.height.toFloat()),
          )
        }
        .graphicsLayer {
          if (isBurning) {
            rotationZ = -curlAmount * 2.2f
            rotationX = curlAmount * 11f
            translationY = -curlAmount * 18.dp.toPx()
            scaleX = 1f - curlAmount * 0.04f
            scaleY = 1f - curlAmount * 0.06f
            cameraDistance = 12f * density
          }
        }
        .shadow(
          elevation = (22f * shadowAlpha).dp,
          shape = RoundedCornerShape(8.dp),
          ambientColor = Color.Black.copy(alpha = 0.65f * shadowAlpha),
          spotColor = (if (isBurning) EmberDeep else Color.Black).copy(alpha = 0.55f * shadowAlpha),
        )
        .burnPaperClipAndScorch(
          progress = burnProgress,
          isBurning = isBurning,
        )
        .background(
          color = PaperCream,
          shape = RoundedCornerShape(8.dp),
        )
        .paperTexture()
        .clickable(
          enabled = !isBurning,
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { focusRequester.requestFocus() },
        )
        .heightIn(min = 280.dp, max = 380.dp)
        .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
      // Quiet inner hairline border evoking pressed letter paper
      Surface(
        modifier = Modifier.matchParentSize(),
        color = Color.Transparent,
        border = BorderStroke(1.dp, PaperEdgeTint.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(4.dp),
      ) {}

      BasicTextField(
        value = noteText,
        onValueChange = onNoteChange,
        readOnly = isBurning,
        enabled = !isBurning,
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 22.dp)
          .focusRequester(focusRequester)
          .testTag("worry_input"),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = PaperInk),
        cursorBrush = SolidColor(EmberPrimary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        decorationBox = { innerTextField ->
          Box(modifier = Modifier.fillMaxWidth()) {
            if (noteText.isEmpty() && !isBurning) {
              Text(
                text = stringResource(R.string.prompt_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = PaperInkMuted,
              )
            }
            innerTextField()
          }
        },
      )

      if (noteText.length >= SHOW_COUNTER_THRESHOLD && !isBurning) {
        Text(
          text = "${noteText.length}/$MAX_NOTE_CHARS",
          style = MaterialTheme.typography.labelSmall,
          color = PaperInkMuted.copy(alpha = 0.72f),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 12.dp, bottom = 8.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(28.dp))

    // Primary "Burn It" button — gracefully fades as the fire catches
    Button(
      onClick = onBurnClick,
      enabled = canBurn,
      shape = CircleShape,
      colors = ButtonDefaults.buttonColors(
        containerColor = EmberPrimary,
        contentColor = PaperCream,
        disabledContainerColor = CharcoalSoft,
        disabledContentColor = AshMid.copy(alpha = 0.55f),
      ),
      elevation = ButtonDefaults.buttonElevation(
        defaultElevation = 4.dp,
        pressedElevation = 1.dp,
        disabledElevation = 0.dp,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .alpha(buttonAlpha)
        .testTag("burn_button"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.LocalFireDepartment,
          contentDescription = stringResource(R.string.cd_flame_icon),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.action_burn),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun AshRestSection(
  onWriteAnother: () -> Unit,
) {
  val breathe = rememberInfiniteTransition(label = "ember_breathe")
  val glowAlpha by breathe.animateFloat(
    initialValue = 0.25f,
    targetValue = 0.72f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "ember_dot_alpha",
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .widthIn(max = 420.dp)
      .padding(horizontal = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // One tiny fading ember still breathing in the dark
    Box(
      modifier = Modifier
        .size(8.dp)
        .background(
          color = EmberBright.copy(alpha = glowAlpha),
          shape = CircleShape,
        ),
    )

    Spacer(modifier = Modifier.height(28.dp))

    Text(
      text = stringResource(R.string.ash_message),
      style = MaterialTheme.typography.displaySmall,
      color = AshLight,
      textAlign = TextAlign.Center,
      modifier = Modifier.testTag("ash_message_text"),
    )

    Spacer(modifier = Modifier.height(20.dp))

    Box(
      modifier = Modifier
        .width(48.dp)
        .height(1.dp)
        .background(AshDark),
    )

    Spacer(modifier = Modifier.height(36.dp))

    OutlinedButton(
      onClick = onWriteAnother,
      shape = CircleShape,
      border = BorderStroke(1.dp, AshDark),
      colors = ButtonDefaults.outlinedButtonColors(
        contentColor = PaperCream,
      ),
      modifier = Modifier
        .heightIn(min = 52.dp)
        .testTag("write_another_button"),
    ) {
      Text(
        text = stringResource(R.string.action_write_another),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 16.dp),
      )
    }
  }
}
