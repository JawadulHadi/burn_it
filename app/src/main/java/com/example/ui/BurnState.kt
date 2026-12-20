package com.example.ui

/**
 * The three quiet stages of the nightly ritual.
 * All state lives strictly in memory — nothing is ever saved.
 */
enum class BurnPhase {
  WRITING,
  BURNING,
  ASH,
}

/** Deterministic ember spark spawned along the moving burn edge. */
internal data class EmberParticle(
  val xFraction: Float,
  val spawnAt: Float,
  val lifetime: Float,
  val riseDistance: Float,
  val drift: Float,
  val swayFreq: Float,
  val radiusDp: Float,
)

/** Deterministic translucent smoke puff rising gently from the flame front. */
internal data class SmokeWisp(
  val xFraction: Float,
  val spawnAt: Float,
  val lifetime: Float,
  val riseDistance: Float,
  val drift: Float,
  val baseRadiusDp: Float,
  val maxAlpha: Float,
)

/** Deterministic crumbling ash flake detaching after the fire passes. */
internal data class AshFlake(
  val xFraction: Float,
  val yFraction: Float,
  val spawnAt: Float,
  val lifetime: Float,
  val widthDp: Float,
  val heightDp: Float,
  val driftX: Float,
  val driftY: Float,
  val spinDeg: Float,
)

internal data class BurnParticles(
  val embers: List<EmberParticle>,
  val smoke: List<SmokeWisp>,
  val flakes: List<AshFlake>,
)

/** Builds deterministic particle sets so recompositions stay zero-allocation and smooth. */
internal fun createBurnParticles(seed: Int = 42): BurnParticles {
  val rng = kotlin.random.Random(seed)
  val embers = List(42) {
    EmberParticle(
      xFraction = 0.05f + rng.nextFloat() * 0.90f,
      spawnAt = rng.nextFloat() * 0.72f,
      lifetime = 0.22f + rng.nextFloat() * 0.26f,
      riseDistance = 0.35f + rng.nextFloat() * 0.55f,
      drift = (rng.nextFloat() - 0.5f) * 0.22f,
      swayFreq = 4f + rng.nextFloat() * 6f,
      radiusDp = 1.4f + rng.nextFloat() * 2.4f,
    )
  }
  val smoke = List(22) {
    SmokeWisp(
      xFraction = 0.08f + rng.nextFloat() * 0.84f,
      spawnAt = 0.02f + rng.nextFloat() * 0.68f,
      lifetime = 0.32f + rng.nextFloat() * 0.30f,
      riseDistance = 0.45f + rng.nextFloat() * 0.60f,
      drift = (rng.nextFloat() - 0.5f) * 0.26f,
      baseRadiusDp = 24f + rng.nextFloat() * 34f,
      maxAlpha = 0.09f + rng.nextFloat() * 0.12f,
    )
  }
  val flakes = List(34) {
    AshFlake(
      xFraction = 0.04f + rng.nextFloat() * 0.92f,
      yFraction = 0.05f + rng.nextFloat() * 0.88f,
      spawnAt = 0.14f + rng.nextFloat() * 0.62f,
      lifetime = 0.26f + rng.nextFloat() * 0.24f,
      widthDp = 6f + rng.nextFloat() * 14f,
      heightDp = 4f + rng.nextFloat() * 9f,
      driftX = (rng.nextFloat() - 0.5f) * 0.30f,
      driftY = -0.14f - rng.nextFloat() * 0.36f,
      spinDeg = (rng.nextFloat() - 0.5f) * 180f,
    )
  }
  return BurnParticles(embers = embers, smoke = smoke, flakes = flakes)
}

/** Slow-drifting background ember or dust mote floating behind the paper card. */
internal data class AmbientMote(
  val xFraction: Float,
  val yOffset: Float,
  val speedCycles: Int,
  val swayAmpDp: Float,
  val swayCycles: Int,
  val phaseOffset: Float,
  val radiusDp: Float,
  val baseAlpha: Float,
  val isEmber: Boolean,
)

/** Creates calm, seamlessly looping ambient embers and dust motes. */
internal fun createAmbientMotes(seed: Int = 99): List<AmbientMote> {
  val rng = kotlin.random.Random(seed)
  return List(44) { index ->
    val isEmber = index < 16
    AmbientMote(
      xFraction = rng.nextFloat(),
      yOffset = rng.nextFloat(),
      speedCycles = if (isEmber) 1 + rng.nextInt(2) else 1,
      swayAmpDp = if (isEmber) 12f + rng.nextFloat() * 16f else 7f + rng.nextFloat() * 12f,
      swayCycles = 1 + rng.nextInt(2),
      phaseOffset = rng.nextFloat(),
      radiusDp = if (isEmber) 1.3f + rng.nextFloat() * 2.0f else 0.9f + rng.nextFloat() * 1.5f,
      baseAlpha = if (isEmber) 0.28f + rng.nextFloat() * 0.36f else 0.10f + rng.nextFloat() * 0.16f,
      isEmber = isEmber,
    )
  }
}
