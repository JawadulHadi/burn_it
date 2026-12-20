package com.example.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AshDark
import com.example.ui.theme.AshLight
import com.example.ui.theme.AshMid
import com.example.ui.theme.CharBlack
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.EmberDeep
import com.example.ui.theme.EmberPrimary
import com.example.ui.theme.PaperRuleLine
import com.example.ui.theme.ScorchBrown
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

/**
 * Computes the organic, jagged y-coordinate of the climbing burn edge at [xFraction] (0..1).
 *
 * The flame catches near the bottom-center (like touching a match to the note)
 * and licks unevenly upward across the entire sheet.
 */
internal fun computeBurnFrontY(
  xFraction: Float,
  progress: Float,
  height: Float,
): Float {
  // Normalize burn travel so the sheet is fully consumed around progress = 0.78
  val sweep = (progress / 0.78f).coerceIn(0f, 1.34f)
  val easedSweep = sweep.pow(0.90f)

  // Center ignites slightly ahead of the outer corners for a natural match-touch curve
  val centerDist = abs(xFraction - 0.5f) * 2f
  val archDelay = centerDist * centerDist * 0.24f * (1f - (sweep * 0.72f).coerceIn(0f, 1f))

  // Multi-harmonic organic flame undulation
  val wave1 = sin((xFraction * 3.1f + progress * 2.6f) * PI).toFloat() * 0.048f
  val wave2 = sin((xFraction * 7.3f - progress * 5.6f) * PI).toFloat() * 0.025f
  val wave3 = sin((xFraction * 13.7f + progress * 8.4f) * PI).toFloat() * 0.013f
  val flicker = (wave1 + wave2 + wave3) * (if (progress in 0.01f..0.86f) 1f else 0.2f)

  val normalizedY = 1.10f - easedSweep * 1.40f + archDelay + flicker
  return normalizedY * height
}

/**
 * Draws faint tactile stationery ruled lines & warm grain flecks across the paper surface.
 */
fun Modifier.paperTexture(): Modifier = drawWithContent {
  drawContent()
  val topMargin = 40.dp.toPx()
  val lineStep = 30.dp.toPx()
  val horizontalPad = 24.dp.toPx()

  var y = topMargin + lineStep
  while (y < size.height - 28.dp.toPx()) {
    drawLine(
      color = PaperRuleLine,
      start = Offset(horizontalPad, y),
      end = Offset(size.width - horizontalPad, y),
      strokeWidth = 1.dp.toPx(),
    )
    y += lineStep
  }

  // Subtle deterministic paper fiber flecks (no bitmap needed)
  val fleckColor = Color(0x0D6B5742)
  for (i in 0 until 75) {
    val fx = ((i * 73 + 19) % 100) / 100f * size.width
    val fy = ((i * 137 + 41) % 100) / 100f * size.height
    drawCircle(
      color = fleckColor,
      radius = (0.6f + (i % 3) * 0.35f).dp.toPx(),
      center = Offset(fx, fy),
    )
  }
}

/**
 * Wraps the paper card so that during [progress] > 0f, a dramatic organic fire front sweeps
 * upward: scorching paper & text ahead of it, burning with a molten layered ember line,
 * leaving a thin jagged char/ash rim trailing behind it before eroding away completely.
 */
internal fun Modifier.burnPaperClipAndScorch(
  progress: Float,
  isBurning: Boolean,
): Modifier = drawWithContent {
  if (!isBurning || progress <= 0f) {
    drawContent()
    return@drawWithContent
  }

  if (progress >= 0.86f) {
    // Paper is completely consumed; only drifting ash & smoke remain in the overlay layer.
    return@drawWithContent
  }

  val steps = 40
  val frontYs = FloatArray(steps + 1) { i ->
    computeBurnFrontY(i.toFloat() / steps, progress, size.height)
  }

  // Thin trailing charred ash edge that sits behind the active ember line as the paper erodes
  val charBandPx = 28.dp.toPx()
  val charYs = FloatArray(steps + 1) { i ->
    val xf = i.toFloat() / steps
    val jag = sin((xf * 11f + progress * 3.5f) * PI).toFloat() * 7.dp.toPx() +
      sin((xf * 23f - progress * 2.1f) * PI).toFloat() * 4.dp.toPx()
    frontYs[i] + charBandPx + jag
  }

  val unburnedPath = Path().apply {
    moveTo(-4f, -4f)
    lineTo(size.width + 4f, -4f)
    for (i in steps downTo 0) {
      lineTo(i.toFloat() / steps * size.width, frontYs[i])
    }
    close()
  }

  val trailingCharPath = Path().apply {
    moveTo(0f, frontYs[0] - 2f)
    for (i in 1..steps) {
      lineTo(i.toFloat() / steps * size.width, frontYs[i] - 2f)
    }
    for (i in steps downTo 0) {
      lineTo(i.toFloat() / steps * size.width, charYs[i])
    }
    close()
  }

  val emberEdgePath = Path().apply {
    moveTo(0f, frontYs[0])
    for (i in 1..steps) {
      lineTo(i.toFloat() / steps * size.width, frontYs[i])
    }
  }

  val minFrontY = frontYs.minOrNull() ?: 0f
  val maxFrontY = frontYs.maxOrNull() ?: size.height
  val avgFrontY = (minFrontY + maxFrontY) * 0.5f

  val edgeIntensity = when {
    progress < 0.08f -> (progress / 0.08f).coerceIn(0f, 1f)
    progress > 0.68f -> (1f - (progress - 0.68f) / 0.18f).coerceIn(0f, 1f)
    else -> 1f
  }
  val overallFade = 1f - ((progress - 0.70f) / 0.16f).coerceIn(0f, 1f)

  // 1. Trailing dark char/ash ribbon curling behind the flame line
  drawPath(
    path = trailingCharPath,
    brush = Brush.verticalGradient(
      0.0f to CharBlack.copy(alpha = 0.96f * overallFade),
      0.55f to AshDark.copy(alpha = 0.88f * overallFade),
      1.0f to AshDark.copy(alpha = 0.15f * overallFade),
      startY = minFrontY,
      endY = (maxFrontY + charBandPx * 1.4f).coerceAtLeast(minFrontY + 8f),
    ),
  )

  // Scattered tiny glowing ember flecks left smoldering inside the fresh ash band
  for (i in 2 until steps step 4) {
    val px = i.toFloat() / steps * size.width
    val flicker = 0.5f + 0.5f * sin(progress * 42f + i * 2.3f)
    val py = frontYs[i] + charBandPx * (0.28f + 0.25f * (i % 2))
    drawCircle(
      color = EmberPrimary.copy(alpha = 0.72f * flicker * edgeIntensity),
      radius = (1.1f + (i % 3) * 0.45f).dp.toPx(),
      center = Offset(px, py),
    )
  }

  // 2. Unburned paper & user text clipped above the flame front, darkened toward ash
  clipPath(unburnedPath) {
    this@drawWithContent.drawContent()

    // Wide heat-scorch darkening gradient climbing ahead of the flame edge (turns ink to ash)
    val scorchHeight = 112.dp.toPx()
    drawRect(
      brush = Brush.verticalGradient(
        0.0f to Color.Transparent,
        0.42f to ScorchBrown.copy(alpha = 0.30f),
        0.74f to ScorchBrown.copy(alpha = 0.76f),
        0.90f to CharBlack.copy(alpha = 0.92f),
        1.0f to CharBlack,
        startY = (avgFrontY - scorchHeight).coerceAtMost(size.height),
        endY = (maxFrontY + 10.dp.toPx()).coerceAtLeast(avgFrontY + 4.dp.toPx()),
      ),
      size = size,
    )

    // Warm orange backlit translucency bleeding upward into the paper
    val heatGlowHeight = 58.dp.toPx()
    drawRect(
      brush = Brush.verticalGradient(
        0.0f to Color.Transparent,
        0.55f to EmberDeep.copy(alpha = 0.30f),
        0.88f to EmberPrimary.copy(alpha = 0.68f),
        1.0f to EmberBright.copy(alpha = 0.85f),
        startY = avgFrontY - heatGlowHeight,
        endY = (maxFrontY + 2.dp.toPx()).coerceAtLeast(avgFrontY + 4.dp.toPx()),
      ),
      size = size,
    )

    if (overallFade < 0.99f) {
      drawRect(
        color = AshDark.copy(alpha = (1f - overallFade) * 0.80f),
        size = size,
      )
    }
  }

  // 3. Dramatic multi-layered molten ember glow line right along the jagged edge
  val pulse = 0.86f + 0.14f * sin(progress * 58f)
  if (edgeIntensity > 0.01f) {
    drawPath(
      path = emberEdgePath,
      color = EmberDeep.copy(alpha = 0.48f * edgeIntensity * pulse),
      style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
      path = emberEdgePath,
      color = EmberPrimary.copy(alpha = 0.86f * edgeIntensity * pulse),
      style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
      path = emberEdgePath,
      color = EmberBright.copy(alpha = 0.95f * edgeIntensity),
      style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
      path = emberEdgePath,
      color = EmberCore.copy(alpha = 0.92f * edgeIntensity * pulse),
      style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

/**
 * Unclipped overlay drawn on top of the paper card so curling smoke wisps, soft plumes,
 * flying ember sparks, and tumbling ash flakes rise freely across the dark charcoal backdrop.
 */
internal fun DrawScope.drawBurnAtmosphere(
  progress: Float,
  particles: BurnParticles,
  paperOrigin: Offset,
  paperSize: Size,
) {
  if (progress <= 0f || progress >= 1f) return

  // 1. Soft drifting radial smoke plumes
  for (wisp in particles.smoke) {
    val age = ((progress - wisp.spawnAt) / wisp.lifetime).coerceIn(0f, 1f)
    if (age <= 0f || age >= 1f) continue

    val startX = paperOrigin.x + wisp.xFraction * paperSize.width
    val startY = paperOrigin.y + computeBurnFrontY(
      wisp.xFraction,
      wisp.spawnAt.coerceAtMost(0.75f),
      paperSize.height,
    )
    val x = startX + wisp.drift * paperSize.width * age +
      sin(age * 4.5f + wisp.xFraction * 9f) * 16.dp.toPx()
    val y = startY - wisp.riseDistance * paperSize.height * age
    val radius = wisp.baseRadiusDp.dp.toPx() * (0.65f + age * 1.25f)
    val fade = sin(age * PI).toFloat()
    val alpha = wisp.maxAlpha * fade

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          AshLight.copy(alpha = alpha * 0.65f),
          AshMid.copy(alpha = alpha * 0.85f),
          AshDark.copy(alpha = alpha * 0.35f),
          Color.Transparent,
        ),
        center = Offset(x, y),
        radius = radius,
      ),
      radius = radius,
      center = Offset(x, y),
    )
  }

  // 2. Seven distinct curling smoke wisp ribbons rising with varying size & alpha
  for (i in 0 until 7) {
    val spawn = 0.03f + i * 0.085f
    val life = 0.44f + (i % 3) * 0.09f
    val age = ((progress - spawn) / life).coerceIn(0f, 1f)
    if (age <= 0f || age >= 1f) continue

    val xf = 0.14f + i * 0.12f
    val baseX = paperOrigin.x + xf * paperSize.width
    val baseY = paperOrigin.y + computeBurnFrontY(xf, spawn.coerceAtMost(0.75f), paperSize.height)
    val rise = (110f + (i % 3) * 48f).dp.toPx() * age
    val swayDir = if (i % 2 == 0) 1f else -1f
    val swayAmp = (14f + (i % 4) * 7f).dp.toPx()
    val tailOffset = rise * 0.55f

    val ribbon = Path().apply {
      moveTo(baseX + sin(age * 5f + i) * 6.dp.toPx(), baseY - tailOffset * 0.25f)
      cubicTo(
        baseX + swayDir * swayAmp,
        baseY - rise * 0.38f,
        baseX - swayDir * swayAmp * 0.9f,
        baseY - rise * 0.72f,
        baseX + swayDir * swayAmp * 0.45f,
        baseY - rise,
      )
    }

    val wispAlpha = sin(age * PI).toFloat() * (0.14f + (i % 3) * 0.06f)
    val wispWidth = (5f + (i % 3) * 3.5f).dp.toPx() * (0.7f + age * 0.9f)
    drawPath(
      path = ribbon,
      brush = Brush.verticalGradient(
        0.0f to Color.Transparent,
        0.45f to AshLight.copy(alpha = wispAlpha),
        1.0f to AshMid.copy(alpha = wispAlpha * 0.3f),
        startY = baseY - rise,
        endY = baseY - tailOffset * 0.25f,
      ),
      style = Stroke(width = wispWidth, cap = StrokeCap.Round),
    )
  }

  // 3. Crumbling ash flakes drifting & tumbling away
  for (flake in particles.flakes) {
    val age = ((progress - flake.spawnAt) / flake.lifetime).coerceIn(0f, 1f)
    if (age <= 0f || age >= 1f) continue

    val startX = paperOrigin.x + flake.xFraction * paperSize.width
    val startY = paperOrigin.y + flake.yFraction * paperSize.height
    val x = startX + flake.driftX * paperSize.width * age +
      sin(age * 6f + flake.yFraction * 12f) * 8.dp.toPx()
    val y = startY + flake.driftY * paperSize.height * age
    val scale = 1f - age * 0.52f
    val alpha = sin(age * PI).toFloat() * 0.92f
    val w = flake.widthDp.dp.toPx() * scale
    val h = flake.heightDp.dp.toPx() * scale
    val color = if (age < 0.22f) EmberDeep.copy(alpha = alpha) else AshDark.copy(alpha = alpha)

    rotate(degrees = flake.spinDeg * age, pivot = Offset(x, y)) {
      drawRect(
        color = color,
        topLeft = Offset(x - w * 0.5f, y - h * 0.5f),
        size = Size(w, h),
      )
      if (age < 0.36f) {
        drawCircle(
          color = EmberPrimary.copy(alpha = (1f - age / 0.36f) * 0.78f),
          radius = 1.7.dp.toPx(),
          center = Offset(x, y),
        )
      }
    }
  }

  // 4. Rising crackling embers / sparks
  for (ember in particles.embers) {
    val age = ((progress - ember.spawnAt) / ember.lifetime).coerceIn(0f, 1f)
    if (age <= 0f || age >= 1f) continue

    val startX = paperOrigin.x + ember.xFraction * paperSize.width
    val startY = paperOrigin.y + computeBurnFrontY(
      ember.xFraction,
      ember.spawnAt.coerceAtMost(0.75f),
      paperSize.height,
    )
    val sway = sin(age * ember.swayFreq + ember.xFraction * 11f) * 18.dp.toPx()
    val x = startX + ember.drift * paperSize.width * age + sway
    val y = startY - ember.riseDistance * paperSize.height * age
    val radius = ember.radiusDp.dp.toPx() * (1f - age * 0.42f)
    val alpha = (1f - age).pow(0.68f) * (0.72f + 0.28f * sin(age * 18f))

    val emberColor = when {
      age < 0.25f -> EmberCore
      age < 0.6f -> EmberBright
      else -> EmberPrimary
    }

    drawCircle(
      color = emberColor.copy(alpha = alpha * 0.40f),
      radius = radius * 2.8f,
      center = Offset(x, y),
    )
    drawCircle(
      color = emberColor.copy(alpha = alpha),
      radius = radius,
      center = Offset(x, y),
    )
  }
}

/**
 * Ambient hearth glow radiating behind the paper sheet during the burn,
 * then gently cooling back to quiet charcoal night.
 */
internal fun DrawScope.drawAmbientHearthGlow(burnIntensity: Float) {
  val center = Offset(size.width * 0.5f, size.height * 0.44f)
  val radius = size.maxDimension * 0.72f
  val innerColor = lerp(
    start = Color(0xFF211A16),
    stop = Color(0xFF6B2810),
    fraction = burnIntensity.coerceIn(0f, 1f),
  )
  drawRect(
    brush = Brush.radialGradient(
      colors = listOf(
        innerColor.copy(alpha = 0.88f),
        Color(0xFF151210),
        Color(0xFF0E0C0A),
      ),
      center = center,
      radius = radius,
    ),
    size = size,
  )
}

/**
 * Draws slow, seamlessly looping embers and warm dust motes drifting upward
 * behind the paper sheet to give the dark charcoal night subtle warmth and depth.
 */
internal fun DrawScope.drawAmbientMotes(
  timeFraction: Float,
  motes: List<AmbientMote>,
  burnIntensity: Float,
) {
  val twoPi = (2.0 * PI).toFloat()
  val glowBoost = 1f + burnIntensity.coerceIn(0f, 1f) * 0.55f

  for (mote in motes) {
    // Integer cycle multipliers ensure seamless looping at timeFraction = 0f / 1f
    val rawY = mote.yOffset - timeFraction * mote.speedCycles
    val wrappedY = ((rawY % 1f) + 1f) % 1f
    val y = wrappedY * size.height

    val angle = (timeFraction * mote.swayCycles + mote.phaseOffset) * twoPi
    val x = mote.xFraction * size.width + sin(angle) * mote.swayAmpDp.dp.toPx()

    // Soft fade near top & bottom screen edges so motes never pop in or out
    val edgeFade = sin(wrappedY * PI).toFloat().coerceIn(0f, 1f).pow(0.55f)
    val twinkle = 0.62f + 0.38f * sin(angle * 2f + mote.xFraction * 9f)
    val alpha = (mote.baseAlpha * edgeFade * twinkle * glowBoost).coerceIn(0f, 0.85f)
    val radius = mote.radiusDp.dp.toPx()

    if (mote.isEmber) {
      val coreColor = if (mote.phaseOffset > 0.55f) EmberBright else EmberPrimary
      // Delicate outer warm halo
      drawCircle(
        color = coreColor.copy(alpha = alpha * 0.28f),
        radius = radius * 3.4f,
        center = Offset(x, y),
      )
      drawCircle(
        color = coreColor.copy(alpha = alpha),
        radius = radius,
        center = Offset(x, y),
      )
    } else {
      drawCircle(
        color = AshLight.copy(alpha = alpha),
        radius = radius,
        center = Offset(x, y),
      )
    }
  }
}
