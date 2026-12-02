package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.RacingEngine
import com.example.game.RacingSessionState
import com.example.model.CarBodyStyle
import com.example.model.GameMap
import com.example.model.GraphicsQuality
import com.example.model.RaceCar
import com.example.model.SceneryTheme
import com.example.model.SpoilerStyle
import com.example.model.WeatherType
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.TelemetryCyan
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val LANE_DIVIDER_OFFSETS = floatArrayOf(-0.25f, 0.25f)

private fun perspectiveProgress(z: Float): Float {
    val clamped = z.coerceIn(0f, 1.2f)
    return 0.24f * clamped + 0.76f * clamped * clamped
}

private fun perspectiveY(z: Float, horizonY: Float, totalH: Float): Float {
    return horizonY + (totalH - horizonY) * perspectiveProgress(z)
}

private fun perspectiveRoadWidth(z: Float, topW: Float, bottomW: Float): Float {
    return topW + (bottomW - topW) * perspectiveProgress(z)
}

private fun perspectiveCenterX(
    z: Float,
    vanishX: Float,
    baseCenterX: Float,
    curveOffset: Float,
    viewportWidth: Float
): Float {
    val linearCenter = vanishX + (baseCenterX - vanishX) * perspectiveProgress(z)
    val curveFactor = (1f - z).coerceIn(0f, 1f)
    return linearCenter + curveOffset * viewportWidth * 0.20f * curveFactor * curveFactor
}

internal fun DrawScope.drawPseudo3DHighway(
    sessionState: RacingSessionState,
    map: GameMap,
    car: RaceCar,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    horizonRatio: Float,
    roadWidthScale: Float,
    camTrackMult: Float,
    chaseAlpha: Float,
    hoodAlpha: Float,
    cockpitAlpha: Float,
    scratchPath: Path,
    mountainPathBack: Path,
    mountainPathFront: Path
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val horizonY = h * horizonRatio

    val camShift = (sessionState.playerXNorm - 0.5f) * w * camTrackMult
    val vanishX = w * 0.5f - camShift
    val baseCenterX = w * 0.5f - camShift * (0.25f + (roadWidthScale - 1f) * 1.2f)
    val curveOffset = sessionState.roadCurveOffset

    val nightBlend = sessionState.nightBlend.coerceIn(0f, 1f)
    val effectiveNight = nightBlend > 0.45f
    val weather = sessionState.weather
    val weatherOvercast = when (weather) {
        WeatherType.RAIN -> 0.34f
        WeatherType.FOG -> 0.28f
        WeatherType.SNOW -> 0.20f
        WeatherType.SUNNY -> 0f
    }
    val skyDarkT = if (map.isNight) 0f else nightBlend * 0.92f
    val effSkyTop = lerpColor(lerpColor(map.skyTop, Color(0xFF02040A), skyDarkT), Color(0xFF334155), weatherOvercast)
    val effSkyMid = lerpColor(lerpColor(map.skyMid, Color(0xFF090D1C), skyDarkT), Color(0xFF475569), weatherOvercast)
    val effSkyHorizon = lerpColor(lerpColor(map.skyHorizon, Color(0xFF1E1B4B), skyDarkT), Color(0xFF94A3B8), weatherOvercast)
    val effTerrainLight = lerpColor(map.terrainLightColor, Color(0xFF0B101B), skyDarkT * 0.85f)
    val effTerrainDark = lerpColor(map.terrainDarkColor, Color(0xFF060911), skyDarkT * 0.85f)
    val effShoulder = lerpColor(
        lerpColor(map.shoulderColor, Color(0xFF1E293B), skyDarkT * 0.7f),
        Color(0xFFCBD5E1),
        if (weather == WeatherType.SNOW) 0.42f else 0f
    )
    val effRoadTop = lerpColor(map.roadTopColor, Color(0xFF121622), skyDarkT * 0.8f)
    val effRoadBottom = lerpColor(map.roadBottomColor, Color(0xFF07090F), skyDarkT * 0.8f)

    val isLandscapeViewport = w > h
    val bottomRoadW = if (isLandscapeViewport) {
        w * 0.84f * roadWidthScale
    } else {
        w * 0.94f * roadWidthScale
    }
    val topRoadW = w * (if (isLandscapeViewport) 0.135f else 0.145f) * (0.85f + 0.15f * roadWidthScale)

    // 1. Sky & celestial glow
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(effSkyTop, effSkyMid, effSkyHorizon),
            startY = 0f,
            endY = horizonY
        ),
        topLeft = Offset.Zero,
        size = Size(w, horizonY + 2f)
    )

    if (effectiveNight) {
        val starAlpha = ((nightBlend - 0.4f) * 1.4f).coerceIn(0f, 0.78f)
        val starCoords = floatArrayOf(
            0.08f, 0.14f, 0.19f, 0.28f, 0.31f, 0.11f, 0.46f, 0.22f,
            0.58f, 0.13f, 0.72f, 0.25f, 0.86f, 0.16f, 0.93f, 0.30f
        )
        for (i in starCoords.indices step 2) {
            drawCircle(
                color = PureWhite.copy(alpha = starAlpha),
                radius = 1.8f,
                center = Offset(w * starCoords[i], horizonY * starCoords[i + 1] * 2.1f)
            )
        }
    }

    val sunCenter = Offset(vanishX + w * 0.14f + curveOffset * w * 0.08f, horizonY * 0.70f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                map.sunOrMoonColor.copy(alpha = if (effectiveNight) 0.75f else 0.88f),
                map.sunOrMoonColor.copy(alpha = 0.25f),
                Color.Transparent
            ),
            center = sunCenter,
            radius = w * 0.24f
        ),
        radius = w * 0.24f,
        center = sunCenter
    )
    if (effectiveNight) {
        drawCircle(
            color = map.sunOrMoonColor,
            radius = minOf(w, h) * 0.032f,
            center = sunCenter
        )
    }

    // 2. Environment-specific Horizon Skyline
    drawEnvironmentHorizon(
        map = map,
        isNightLit = effectiveNight,
        w = w,
        h = h,
        horizonY = horizonY,
        camShift = camShift,
        curveOffset = curveOffset,
        scratchPath = scratchPath,
        mountainPathBack = mountainPathBack,
        mountainPathFront = mountainPathFront
    )

    // 3. Perspective ground bands
    val segmentCount = graphicsQuality.roadSlices.coerceAtLeast(8)
    val offset = sessionState.roadOffsetNorm
    for (i in 0 until segmentCount) {
        val z0 = i.toFloat() / segmentCount
        val z1 = (i + 1).toFloat() / segmentCount
        val y0 = perspectiveY(z0, horizonY, h)
        val y1 = perspectiveY(z1, horizonY, h)
        val bandIndex = (i - (offset * segmentCount).toInt() + segmentCount * 4) % 2
        val bandColor = if (bandIndex == 0) effTerrainLight else effTerrainDark
        drawRect(
            color = bandColor,
            topLeft = Offset(0f, y0),
            size = Size(w, (y1 - y0) + 1.5f)
        )

        // Coastal ocean water on the right side of the highway
        if (map.sceneryTheme == SceneryTheme.COASTAL_OCEAN) {
            val cMid = perspectiveCenterX((z0 + z1) * 0.5f, vanishX, baseCenterX, curveOffset, w)
            val rwMid = perspectiveRoadWidth((z0 + z1) * 0.5f, topRoadW, bottomRoadW)
            val beachColor = if (bandIndex == 0) Color(0xFFE7D09E) else Color(0xFFD6BA84)
            val seaColor = if (bandIndex == 0) Color(0xFF0284C7) else Color(0xFF0369A1)
            val leftW = (cMid - rwMid * 0.5f).coerceAtLeast(0f)
            if (leftW > 0f) {
                drawRect(color = beachColor, topLeft = Offset(0f, y0), size = Size(leftW, (y1 - y0) + 1.5f))
            }
            val rightStart = (cMid + rwMid * 0.59f).coerceIn(0f, w)
            if (rightStart < w) {
                drawRect(color = seaColor, topLeft = Offset(rightStart, y0), size = Size(w - rightStart, (y1 - y0) + 1.5f))
                if (bandIndex == 0) {
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.45f),
                        start = Offset(rightStart + 6f, (y0 + y1) * 0.5f),
                        end = Offset(w, (y0 + y1) * 0.5f),
                        strokeWidth = 2f
                    )
                }
            }
        }
    }

    // 4. Curved Road Shoulders & Asphalt Surface Slices
    val roadSlices = graphicsQuality.roadSlices.coerceAtLeast(8)
    for (i in 0 until roadSlices) {
        val z0 = i.toFloat() / roadSlices
        val z1 = (i + 1).toFloat() / roadSlices
        val y0 = perspectiveY(z0, horizonY, h)
        val y1 = perspectiveY(z1, horizonY, h)
        val rw0 = perspectiveRoadWidth(z0, topRoadW, bottomRoadW)
        val rw1 = perspectiveRoadWidth(z1, topRoadW, bottomRoadW)
        val c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, w)
        val c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, w)
        val sh0 = rw0 * 0.065f
        val sh1 = rw1 * 0.065f

        // Shoulder quad
        scratchPath.reset()
        scratchPath.moveTo(c0 - rw0 * 0.5f - sh0, y0)
        scratchPath.lineTo(c0 + rw0 * 0.5f + sh0, y0)
        scratchPath.lineTo(c1 + rw1 * 0.5f + sh1, y1 + 1f)
        scratchPath.lineTo(c1 - rw1 * 0.5f - sh1, y1 + 1f)
        scratchPath.close()
        drawPath(scratchPath, color = effShoulder)

        // Asphalt quad
        val t = (z0 + z1) * 0.5f
        val roadShade = lerpColor(effRoadTop, effRoadBottom, t)
        scratchPath.reset()
        scratchPath.moveTo(c0 - rw0 * 0.5f, y0)
        scratchPath.lineTo(c0 + rw0 * 0.5f, y0)
        scratchPath.lineTo(c1 + rw1 * 0.5f, y1 + 1f)
        scratchPath.lineTo(c1 - rw1 * 0.5f, y1 + 1f)
        scratchPath.close()
        drawPath(scratchPath, color = roadShade)
    }

    // Wet road sheen on rainy tracks
    if (weather == WeatherType.RAIN) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.08f), Color(0xFF0EA5E9).copy(alpha = 0.16f)),
                startY = horizonY,
                endY = h
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY)
        )
    }

    // Tire tracks, Edge lines & Double Central Divider along curved slices
    val centerDividerColor = if (map.isNight) Color(0xFFF59E0B) else Color(0xFFFACC15)
    for (i in 0 until roadSlices) {
        val z0 = i.toFloat() / roadSlices
        val z1 = (i + 1).toFloat() / roadSlices
        val y0 = perspectiveY(z0, horizonY, h)
        val y1 = perspectiveY(z1, horizonY, h)
        val rw0 = perspectiveRoadWidth(z0, topRoadW, bottomRoadW)
        val rw1 = perspectiveRoadWidth(z1, topRoadW, bottomRoadW)
        val c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, w)
        val c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, w)

        for (lane in 0 until RacingEngine.LANE_COUNT) {
            val laneNorm = RacingEngine.laneCenter(lane) - 0.5f
            drawLine(
                color = Color.Black.copy(alpha = 0.14f),
                start = Offset(c0 + rw0 * laneNorm, y0),
                end = Offset(c1 + rw1 * laneNorm, y1),
                strokeWidth = (5f + 13f * z1)
            )
        }

        // Dark center median strip + double solid divider lines separating two-way traffic
        drawLine(
            color = Color(0xFF0A0D12).copy(alpha = 0.72f),
            start = Offset(c0, y0),
            end = Offset(c1, y1),
            strokeWidth = 4f + 11f * z1
        )
        val centerLineStroke = 1.6f + 3.0f * z1
        drawLine(
            color = centerDividerColor,
            start = Offset(c0 - rw0 * 0.011f, y0),
            end = Offset(c1 - rw1 * 0.011f, y1),
            strokeWidth = centerLineStroke
        )
        drawLine(
            color = centerDividerColor,
            start = Offset(c0 + rw0 * 0.011f, y0),
            end = Offset(c1 + rw1 * 0.011f, y1),
            strokeWidth = centerLineStroke
        )

        val edgeStroke = 2f + 4.2f * z1
        drawLine(
            color = map.edgeLineColor,
            start = Offset(c0 - rw0 * 0.492f, y0),
            end = Offset(c1 - rw1 * 0.492f, y1),
            strokeWidth = edgeStroke
        )
        drawLine(
            color = map.edgeLineColor,
            start = Offset(c0 + rw0 * 0.492f, y0),
            end = Offset(c1 + rw1 * 0.492f, y1),
            strokeWidth = edgeStroke
        )
        val outerColor = if (map.isNight) TelemetryCyan.copy(alpha = 0.7f) else PureWhite.copy(alpha = 0.85f)
        drawLine(
            color = outerColor,
            start = Offset(c0 - rw0 * 0.532f, y0),
            end = Offset(c1 - rw1 * 0.532f, y1),
            strokeWidth = edgeStroke * 0.8f
        )
        drawLine(
            color = outerColor,
            start = Offset(c0 + rw0 * 0.532f, y0),
            end = Offset(c1 + rw1 * 0.532f, y1),
            strokeWidth = edgeStroke * 0.8f
        )
    }

    // 5. Animated scrolling dashed lane dividers
    val dashCount = 7
    val dashStep = 1f / dashCount
    val scrollZ = (sessionState.roadOffsetNorm * 2.5f) % dashStep
    val dashColor = if (map.isNight) TelemetryCyan.copy(alpha = 0.92f) else PureWhite.copy(alpha = 0.90f)
    for (d in 0..dashCount) {
        val zStart = (d * dashStep + scrollZ - dashStep).coerceAtLeast(0f)
        val zEnd = (zStart + dashStep * 0.52f).coerceAtMost(1.02f)
        if (zEnd <= 0f || zStart >= 1f) continue

        for (laneOffset in LANE_DIVIDER_OFFSETS) {
            drawPerspectiveQuadSegment(
                path = scratchPath,
                z0 = zStart,
                z1 = zEnd,
                xNormFromCenter = laneOffset,
                halfWidthNorm = 0.0065f,
                vanishX = vanishX,
                baseCenterX = baseCenterX,
                curveOffset = curveOffset,
                viewportWidth = w,
                topW = topRoadW,
                bottomW = bottomRoadW,
                horizonY = horizonY,
                totalH = h,
                color = dashColor
            )
        }

        // Raised reflective center median studs for crisp speed feedback
        val studEnd = (zStart + dashStep * 0.14f).coerceAtMost(1.02f)
        drawPerspectiveQuadSegment(
            path = scratchPath,
            z0 = zStart,
            z1 = studEnd,
            xNormFromCenter = 0f,
            halfWidthNorm = 0.0035f,
            vanishX = vanishX,
            baseCenterX = baseCenterX,
            curveOffset = curveOffset,
            viewportWidth = w,
            topW = topRoadW,
            bottomW = bottomRoadW,
            horizonY = horizonY,
            totalH = h,
            color = Color(0xFFFEF08A).copy(alpha = 0.92f)
        )
    }

    // 6. Curved Guardrails
    drawCurvedGuardrail(
        vanishX = vanishX,
        baseCenterX = baseCenterX,
        curveOffset = curveOffset,
        viewportWidth = w,
        topW = topRoadW,
        bottomW = bottomRoadW,
        horizonY = horizonY,
        totalH = h,
        isLeft = true,
        scrollNorm = sessionState.roadOffsetNorm,
        railColor = map.guardrailColor
    )
    drawCurvedGuardrail(
        vanishX = vanishX,
        baseCenterX = baseCenterX,
        curveOffset = curveOffset,
        viewportWidth = w,
        topW = topRoadW,
        bottomW = bottomRoadW,
        horizonY = horizonY,
        totalH = h,
        isLeft = false,
        scrollNorm = sessionState.roadOffsetNorm,
        railColor = map.guardrailColor
    )

    // 7. Environment-specific Roadside Scenery & Props
    val propCount = 6
    val propStep = 1f / propCount
    val propScroll = (sessionState.roadOffsetNorm * 1.8f) % propStep
    for (i in 0 until propCount) {
        val z = (i * propStep + propScroll).coerceIn(0.02f, 1.05f)
        val py = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cx = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w)
        val scale = 0.16f + 0.94f * perspectiveProgress(z)

        drawEnvironmentProps(
            theme = map.sceneryTheme,
            cx = cx,
            py = py,
            rw = rw,
            scale = scale,
            index = i,
            guardrailColor = map.guardrailColor
        )
    }

    // 8. Collectible spinning 3D gold coins
    val spinFactor = abs(cos(sessionState.elapsedSeconds * 5.5f)).coerceAtLeast(0.28f)
    sessionState.coins.forEach { coin ->
        val z = coin.yNorm.coerceIn(0f, 1.08f)
        val cy = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cxRoad = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w)
        val cx = cxRoad + (coin.xNorm - 0.5f) * rw
        val radius = (rw * 0.042f).coerceIn(4f, 20f)

        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(cx - radius * 0.8f, cy + radius * 0.65f),
            size = Size(radius * 1.6f, radius * 0.45f)
        )
        drawCircle(
            color = CoinGold.copy(alpha = if (map.isNight) 0.42f else 0.25f),
            radius = radius * 1.45f,
            center = Offset(cx, cy)
        )
        drawOval(
            color = CoinGold,
            topLeft = Offset(cx - radius * spinFactor, cy - radius),
            size = Size(radius * 2f * spinFactor, radius * 2f)
        )
        drawOval(
            color = Color(0xFFFFF3C4),
            topLeft = Offset(cx - radius * 0.45f * spinFactor, cy - radius * 0.55f),
            size = Size(radius * 0.9f * spinFactor, radius * 1.1f)
        )
    }

    // 9. Perspective Traffic Vehicles (sorted back-to-front by z)
    val sortedTraffic = sessionState.traffic.sortedBy { it.yNorm }
    sortedTraffic.forEach { trafficCar ->
        val z = trafficCar.yNorm.coerceIn(0f, 1.15f)
        val cy = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cxRoad = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w)
        val cx = cxRoad + (trafficCar.xNorm - 0.5f) * rw
        val depthScale = perspectiveProgress(z).coerceAtLeast(0.14f)
        val carW = minOf(rw * 0.155f, h * 0.30f * depthScale)
        val carH = minOf(carW * 0.88f, h * 0.21f * depthScale)

        val bodyColor = if (trafficCar.isOncoming) {
            when (trafficCar.styleIndex) {
                0 -> Color(0xFFE2E8F0)
                1 -> Color(0xFFDC2626)
                2 -> Color(0xFF3B82F6)
                else -> Color(0xFFF59E0B)
            }
        } else {
            when (trafficCar.styleIndex) {
                0 -> Color(0xFF2563EB)
                1 -> Color(0xFFD97706)
                2 -> Color(0xFF94A3B8)
                else -> Color(0xFF059669)
            }
        }
        drawPerspectiveTrafficCar(
            centerBottom = Offset(cx, cy),
            carSize = Size(carW, carH),
            bodyColor = bodyColor,
            isNight = effectiveNight,
            isOncoming = trafficCar.isOncoming,
            isBraking = trafficCar.isBraking,
            scratchPath = scratchPath
        )
    }

    // 10. Camera-Mode Vehicle / Cockpit Rendering
    val pz = RacingEngine.PLAYER_Y_NORM
    val py = perspectiveY(pz, horizonY, h)
    val pRoadW = perspectiveRoadWidth(pz, topRoadW, bottomRoadW)
    val pRoadCenter = perspectiveCenterX(pz, vanishX, baseCenterX, curveOffset, w)
    val px = pRoadCenter + (sessionState.playerXNorm - 0.5f) * pRoadW
    val rawCarW = pRoadW * (if (car.bodyStyle == CarBodyStyle.PERFORMANCE_SUV) 0.168f else 0.160f)
    val pCarW = minOf(rawCarW, h * 0.27f)
    val aspectRatio = if (car.bodyStyle == CarBodyStyle.PERFORMANCE_SUV) 0.96f else 0.84f
    val pCarH = minOf(pCarW * aspectRatio, h * 0.20f)
    val tiltDegrees = sessionState.smoothSteer * 5.5f
    val bounceAmplitude = 0.6f + (sessionState.speedFloatKmh / 240f) * 1.0f
    val bounceOffset = sin(sessionState.elapsedSeconds * 28f) * bounceAmplitude

    if (chaseAlpha > 0.02f) {
        drawPerspectivePlayerCar(
            centerBottom = Offset(px, py + bounceOffset),
            carSize = Size(pCarW, pCarH),
            car = car,
            isNight = effectiveNight || weather == WeatherType.FOG,
            tiltDegrees = tiltDegrees,
            smoothSteer = sessionState.smoothSteer,
            isBraking = sessionState.isBraking,
            isNitroActive = sessionState.isNitroActive,
            alpha = chaseAlpha,
            scratchPath = scratchPath
        )
    }

    if (hoodAlpha > 0.02f) {
        drawHoodCameraOverlay(
            centerX = px,
            roadWidth = pRoadW,
            primaryColor = car.primaryColor,
            stripeColor = car.stripeColor,
            smoothSteer = sessionState.smoothSteer,
            bounceOffset = bounceOffset,
            isNitroActive = sessionState.isNitroActive,
            isNight = effectiveNight,
            alpha = hoodAlpha,
            scratchPath = scratchPath
        )
    }

    if (cockpitAlpha > 0.02f) {
        drawCockpitCameraOverlay(
            primaryColor = car.primaryColor,
            stripeColor = car.stripeColor,
            smoothSteer = sessionState.smoothSteer,
            bounceOffset = bounceOffset,
            isBraking = sessionState.isBraking,
            isNitroActive = sessionState.isNitroActive,
            alpha = cockpitAlpha,
            scratchPath = scratchPath
        )
    }

    // Atmospheric horizon blend line
    drawLine(
        color = effSkyHorizon.copy(alpha = 0.42f),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 2f
    )

    // Weather Particle & Fog Effects (scaled by GraphicsQuality)
    when (weather) {
        WeatherType.FOG -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFCBD5E1).copy(alpha = 0.30f), Color(0xFFE2E8F0).copy(alpha = 0.56f), Color.Transparent),
                    startY = horizonY * 0.55f,
                    endY = h * 0.84f
                ),
                size = size
            )
        }
        WeatherType.RAIN -> {
            val dropCount = (44 * graphicsQuality.particleScale).toInt()
            if (dropCount > 0) {
                val timePhase = sessionState.elapsedSeconds
                for (d in 0 until dropCount) {
                    val rx = ((d * 0.173f + timePhase * 0.45f) % 1f) * w
                    val ry = ((d * 0.291f + timePhase * (1.8f + (d % 3) * 0.35f)) % 1f) * h
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.48f),
                        start = Offset(rx, ry),
                        end = Offset(rx - 10f, ry + 24f),
                        strokeWidth = 2f
                    )
                }
            }
        }
        WeatherType.SNOW -> {
            val flakeCount = (40 * graphicsQuality.particleScale).toInt()
            if (flakeCount > 0) {
                val timePhase = sessionState.elapsedSeconds
                for (s in 0 until flakeCount) {
                    val drift = sin(timePhase * 2f + s) * 18f
                    val sx = ((s * 0.217f) % 1f) * w + drift
                    val sy = ((s * 0.313f + timePhase * (0.42f + (s % 4) * 0.12f)) % 1f) * h
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.72f),
                        radius = 2.2f + (s % 3) * 1.1f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }
        WeatherType.SUNNY -> Unit
    }

    // Near-miss burst streak lines
    if (sessionState.nearMissBurstTimer > 0f) {
        val burstAlpha = (sessionState.nearMissBurstTimer / 0.55f).coerceIn(0f, 1f) * 0.55f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, CoinGold.copy(alpha = burstAlpha)),
                center = Offset(w * 0.5f, h * 0.55f),
                radius = maxOf(w, h) * 0.72f
            ),
            size = size
        )
    }

    // Nitro peripheral speed vignette
    if (sessionState.isNitroActive) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, TelemetryCyan.copy(alpha = 0.16f)),
                center = Offset(w * 0.5f, h * 0.55f),
                radius = maxOf(w, h) * 0.72f
            ),
            size = size
        )
    }

    // Crash flash
    if (sessionState.collisionFlashAlpha > 0f) {
        drawRect(
            color = RacingRedBright.copy(alpha = sessionState.collisionFlashAlpha * 0.45f),
            size = size
        )
    }
}

private fun DrawScope.drawEnvironmentHorizon(
    map: GameMap,
    isNightLit: Boolean,
    w: Float,
    h: Float,
    horizonY: Float,
    camShift: Float,
    curveOffset: Float,
    scratchPath: Path,
    mountainPathBack: Path,
    mountainPathFront: Path
) {
    val parallaxBack = -camShift * 0.35f + curveOffset * w * 0.05f
    val parallaxFront = -camShift * 0.55f + curveOffset * w * 0.09f

    when (map.sceneryTheme) {
        SceneryTheme.CITY_SKYLINE, SceneryTheme.NIGHT_METROPOLIS -> {
            val heights = floatArrayOf(0.08f, 0.14f, 0.10f, 0.17f, 0.12f, 0.19f, 0.11f, 0.15f, 0.09f, 0.13f)
            val stepW = w / heights.size
            for (i in heights.indices) {
                val bx = i * stepW + parallaxFront * 0.45f
                val bh = h * heights[i]
                drawRect(
                    color = map.mountainBackColor,
                    topLeft = Offset(bx - stepW * 0.1f, horizonY - bh * 1.15f),
                    size = Size(stepW * 0.9f, bh * 1.15f + 2f)
                )
                drawRect(
                    color = map.mountainFrontColor,
                    topLeft = Offset(bx + stepW * 0.1f, horizonY - bh * 0.85f),
                    size = Size(stepW * 0.78f, bh * 0.85f + 2f)
                )
                if (isNightLit) {
                    val glow = if (i % 3 == 0) TelemetryCyan.copy(alpha = 0.65f) else CoinGold.copy(alpha = 0.6f)
                    for (r in 1..4) {
                        val wy = horizonY - bh * 0.80f + r * (bh * 0.16f)
                        if (wy < horizonY - 4f) {
                            drawRect(
                                color = glow,
                                topLeft = Offset(bx + stepW * 0.25f, wy),
                                size = Size(stepW * 0.44f, 3f)
                            )
                        }
                    }
                }
            }
        }
        SceneryTheme.DESERT_DUNES -> {
            // Flat-top canyon mesas & rolling desert ridges
            mountainPathBack.reset()
            mountainPathBack.moveTo(-50f, horizonY)
            mountainPathBack.lineTo(w * 0.08f + parallaxBack, horizonY - h * 0.09f)
            mountainPathBack.lineTo(w * 0.26f + parallaxBack, horizonY - h * 0.09f)
            mountainPathBack.lineTo(w * 0.34f + parallaxBack, horizonY - h * 0.025f)
            mountainPathBack.lineTo(w * 0.60f + parallaxBack, horizonY - h * 0.11f)
            mountainPathBack.lineTo(w * 0.80f + parallaxBack, horizonY - h * 0.11f)
            mountainPathBack.lineTo(w * 0.92f + parallaxBack, horizonY - h * 0.03f)
            mountainPathBack.lineTo(w + 50f, horizonY)
            mountainPathBack.close()
            drawPath(mountainPathBack, color = map.mountainBackColor.copy(alpha = 0.9f))
        }
        SceneryTheme.COASTAL_OCEAN -> {
            // Coastal headland on left and open ocean strip on right horizon
            mountainPathFront.reset()
            mountainPathFront.moveTo(-40f, horizonY)
            mountainPathFront.lineTo(w * 0.14f + parallaxFront, horizonY - h * 0.085f)
            mountainPathFront.lineTo(w * 0.38f + parallaxFront, horizonY - h * 0.05f)
            mountainPathFront.lineTo(w * 0.56f + parallaxFront, horizonY)
            mountainPathFront.close()
            drawPath(mountainPathFront, color = map.mountainFrontColor)
        }
        else -> {
            mountainPathBack.reset()
            mountainPathBack.moveTo(-40f, horizonY)
            mountainPathBack.lineTo(w * 0.10f + parallaxBack, horizonY - h * 0.09f)
            mountainPathBack.lineTo(w * 0.28f + parallaxBack, horizonY - h * 0.03f)
            mountainPathBack.lineTo(w * 0.48f + parallaxBack, horizonY - h * 0.12f)
            mountainPathBack.lineTo(w * 0.70f + parallaxBack, horizonY - h * 0.04f)
            mountainPathBack.lineTo(w * 0.90f + parallaxBack, horizonY - h * 0.10f)
            mountainPathBack.lineTo(w + 40f, horizonY)
            mountainPathBack.close()
            drawPath(mountainPathBack, color = map.mountainBackColor.copy(alpha = 0.9f))

            mountainPathFront.reset()
            mountainPathFront.moveTo(-40f, horizonY)
            mountainPathFront.lineTo(w * 0.18f + parallaxFront, horizonY - h * 0.06f)
            mountainPathFront.lineTo(w * 0.36f + parallaxFront, horizonY - h * 0.02f)
            mountainPathFront.lineTo(w * 0.60f + parallaxFront, horizonY - h * 0.075f)
            mountainPathFront.lineTo(w * 0.82f + parallaxFront, horizonY - h * 0.03f)
            mountainPathFront.lineTo(w + 40f, horizonY)
            mountainPathFront.close()
            drawPath(mountainPathFront, color = map.mountainFrontColor)

            if (map.sceneryTheme == SceneryTheme.SNOW_ALPINE) {
                scratchPath.reset()
                scratchPath.moveTo(w * 0.42f + parallaxBack, horizonY - h * 0.08f)
                scratchPath.lineTo(w * 0.48f + parallaxBack, horizonY - h * 0.12f)
                scratchPath.lineTo(w * 0.54f + parallaxBack, horizonY - h * 0.08f)
                scratchPath.close()
                drawPath(scratchPath, color = PureWhite.copy(alpha = 0.88f))
            }
        }
    }
}

private fun DrawScope.drawEnvironmentProps(
    theme: SceneryTheme,
    cx: Float,
    py: Float,
    rw: Float,
    scale: Float,
    index: Int,
    guardrailColor: Color
) {
    val leftX = cx - rw * 0.67f - scale * 20f
    val rightX = cx + rw * 0.67f + scale * 20f

    when (theme) {
        SceneryTheme.CITY_SKYLINE -> {
            drawStreetLamp(Offset(cx - rw * 0.57f, py), scale, isRightSide = false, isNight = false)
            drawStreetLamp(Offset(cx + rw * 0.57f, py), scale, isRightSide = true, isNight = false)
            drawCityBlock(Offset(leftX - scale * 16f, py), scale)
            drawCityBlock(Offset(rightX + scale * 16f, py), scale)
        }
        SceneryTheme.NIGHT_METROPOLIS -> {
            drawStreetLamp(Offset(cx - rw * 0.57f, py), scale, isRightSide = false, isNight = true)
            drawStreetLamp(Offset(cx + rw * 0.57f, py), scale, isRightSide = true, isNight = true)
            drawCityBlock(Offset(leftX - scale * 16f, py), scale, isNight = true)
            drawCityBlock(Offset(rightX + scale * 16f, py), scale, isNight = true)
        }
        SceneryTheme.DESERT_DUNES -> {
            drawDesertCactus(Offset(leftX, py), scale)
            drawDesertRock(Offset(rightX, py), scale)
            if (index % 2 == 0) drawRoadSign(Offset(cx - rw * 0.58f, py), scale, CoinGold)
        }
        SceneryTheme.MOUNTAIN_CLIFFS -> {
            drawConiferTree(Offset(leftX, py), scale, snowy = false)
            drawDesertRock(Offset(rightX, py), scale * 1.15f, rockColor = Color(0xFF475569))
            drawRoadSign(Offset(cx + (if (index % 2 == 0) -0.58f else 0.58f) * rw, py), scale, RacingRed)
        }
        SceneryTheme.FOREST_WOODS -> {
            drawConiferTree(Offset(leftX, py), scale * 1.1f, snowy = false)
            drawConiferTree(Offset(rightX, py), scale * 1.1f, snowy = false)
            drawRoadsideTree(Offset(leftX - scale * 24f, py), scale * 0.9f)
            drawRoadsideTree(Offset(rightX + scale * 24f, py), scale * 0.9f)
        }
        SceneryTheme.COASTAL_OCEAN -> {
            drawPalmTree(Offset(leftX, py), scale)
            // Bridge marker post on ocean guardrail
            drawRect(
                color = guardrailColor,
                topLeft = Offset(cx + rw * 0.58f, py - 24f * scale),
                size = Size(3f * scale, 24f * scale)
            )
        }
        SceneryTheme.SNOW_ALPINE -> {
            drawConiferTree(Offset(leftX, py), scale, snowy = true)
            drawConiferTree(Offset(rightX, py), scale, snowy = true)
            if (index % 2 == 1) drawRoadSign(Offset(cx - rw * 0.58f, py), scale, TelemetryCyan)
        }
    }
}

private fun DrawScope.drawStreetLamp(
    basePos: Offset,
    scale: Float,
    isRightSide: Boolean,
    isNight: Boolean
) {
    val poleH = 62f * scale
    val armLen = (if (isRightSide) -18f else 18f) * scale
    drawRect(
        color = Color(0xFF64748B),
        topLeft = Offset(basePos.x - 1.8f * scale, basePos.y - poleH),
        size = Size(3.6f * scale, poleH)
    )
    drawLine(
        color = Color(0xFF94A3B8),
        start = Offset(basePos.x, basePos.y - poleH),
        end = Offset(basePos.x + armLen, basePos.y - poleH + 4f * scale),
        strokeWidth = 3f * scale
    )
    val bulbCenter = Offset(basePos.x + armLen, basePos.y - poleH + 5f * scale)
    if (isNight) {
        drawCircle(
            color = TelemetryCyan.copy(alpha = 0.25f),
            radius = 20f * scale,
            center = bulbCenter
        )
        drawCircle(
            color = PureWhite,
            radius = 5f * scale,
            center = bulbCenter
        )
    } else {
        drawCircle(
            color = Color(0xFFFEF08A),
            radius = 3.8f * scale,
            center = bulbCenter
        )
    }
}

private fun DrawScope.drawCityBlock(
    basePos: Offset,
    scale: Float,
    isNight: Boolean = false
) {
    val bw = 38f * scale
    val bh = 74f * scale
    drawRect(
        color = if (isNight) Color(0xFF0F172A) else Color(0xFF1E293B),
        topLeft = Offset(basePos.x - bw * 0.5f, basePos.y - bh),
        size = Size(bw, bh)
    )
    val winColor = if (isNight) TelemetryCyan.copy(alpha = 0.55f) else Color(0xFF93C5FD).copy(alpha = 0.35f)
    for (r in 1..3) {
        drawRect(
            color = winColor,
            topLeft = Offset(basePos.x - bw * 0.32f, basePos.y - bh + r * 15f * scale),
            size = Size(bw * 0.64f, 4f * scale)
        )
    }
}

private fun DrawScope.drawDesertCactus(basePos: Offset, scale: Float) {
    val w = 8f * scale
    val h = 38f * scale
    val cactusGreen = Color(0xFF15803D)
    drawRoundRect(
        color = cactusGreen,
        topLeft = Offset(basePos.x - w * 0.5f, basePos.y - h),
        size = Size(w, h),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
    drawRoundRect(
        color = cactusGreen,
        topLeft = Offset(basePos.x - w * 1.7f, basePos.y - h * 0.68f),
        size = Size(w * 1.4f, w * 0.7f),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )
    drawRoundRect(
        color = cactusGreen,
        topLeft = Offset(basePos.x + w * 0.3f, basePos.y - h * 0.52f),
        size = Size(w * 1.4f, w * 0.7f),
        cornerRadius = CornerRadius(3f * scale, 3f * scale)
    )
}

private fun DrawScope.drawDesertRock(
    basePos: Offset,
    scale: Float,
    rockColor: Color = Color(0xFF9A3412)
) {
    val rw = 30f * scale
    val rh = 20f * scale
    drawOval(
        color = rockColor,
        topLeft = Offset(basePos.x - rw * 0.5f, basePos.y - rh),
        size = Size(rw, rh)
    )
}

private fun DrawScope.drawConiferTree(basePos: Offset, scale: Float, snowy: Boolean) {
    val trunkW = 7f * scale
    val trunkH = 16f * scale
    drawRect(
        color = Color(0xFF452719),
        topLeft = Offset(basePos.x - trunkW * 0.5f, basePos.y - trunkH),
        size = Size(trunkW, trunkH)
    )
    val baseTreeColor = if (snowy) Color(0xFF1E3A5F) else Color(0xFF14532D)
    val crownW = 34f * scale
    val crownH = 44f * scale
    drawCircle(
        color = baseTreeColor,
        radius = crownW * 0.52f,
        center = Offset(basePos.x, basePos.y - trunkH - crownH * 0.28f)
    )
    drawCircle(
        color = if (snowy) PureWhite else Color(0xFF16A34A),
        radius = crownW * 0.36f,
        center = Offset(basePos.x, basePos.y - trunkH - crownH * 0.56f)
    )
}

private fun DrawScope.drawPalmTree(basePos: Offset, scale: Float) {
    val trunkH = 48f * scale
    drawRect(
        color = Color(0xFF78350F),
        topLeft = Offset(basePos.x - 3f * scale, basePos.y - trunkH),
        size = Size(6f * scale, trunkH)
    )
    val top = Offset(basePos.x, basePos.y - trunkH)
    drawOval(
        color = Color(0xFF16A34A),
        topLeft = Offset(top.x - 22f * scale, top.y - 6f * scale),
        size = Size(44f * scale, 12f * scale)
    )
    drawOval(
        color = Color(0xFF22C55E),
        topLeft = Offset(top.x - 14f * scale, top.y - 14f * scale),
        size = Size(28f * scale, 10f * scale)
    )
}

private fun DrawScope.drawRoadsideTree(basePos: Offset, scale: Float) {
    val trunkW = 8f * scale
    val trunkH = 22f * scale
    val crownR = 26f * scale

    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(basePos.x - crownR * 0.7f, basePos.y - 3f * scale),
        size = Size(crownR * 1.4f, 8f * scale)
    )
    drawRect(
        color = Color(0xFF452719),
        topLeft = Offset(basePos.x - trunkW / 2f, basePos.y - trunkH),
        size = Size(trunkW, trunkH)
    )
    drawCircle(
        color = Color(0xFF14532D),
        radius = crownR,
        center = Offset(basePos.x, basePos.y - trunkH - crownR * 0.65f)
    )
    drawCircle(
        color = Color(0xFF16A34A),
        radius = crownR * 0.78f,
        center = Offset(basePos.x - crownR * 0.14f, basePos.y - trunkH - crownR * 0.95f)
    )
}

private fun DrawScope.drawRoadSign(basePos: Offset, scale: Float, boardColor: Color) {
    val poleH = 30f * scale
    val boardW = 14f * scale
    val boardH = 18f * scale
    drawRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(basePos.x - 1.5f * scale, basePos.y - poleH),
        size = Size(3f * scale, poleH)
    )
    drawRect(
        color = boardColor,
        topLeft = Offset(basePos.x - boardW / 2f, basePos.y - poleH - boardH),
        size = Size(boardW, boardH)
    )
    drawRect(
        color = PureWhite,
        topLeft = Offset(basePos.x - boardW * 0.3f, basePos.y - poleH - boardH * 0.75f),
        size = Size(boardW * 0.6f, boardH * 0.5f)
    )
}

private fun DrawScope.drawPerspectiveQuadSegment(
    path: Path,
    z0: Float,
    z1: Float,
    xNormFromCenter: Float,
    halfWidthNorm: Float,
    vanishX: Float,
    baseCenterX: Float,
    curveOffset: Float,
    viewportWidth: Float,
    topW: Float,
    bottomW: Float,
    horizonY: Float,
    totalH: Float,
    color: Color
) {
    val y0 = perspectiveY(z0, horizonY, totalH)
    val y1 = perspectiveY(z1, horizonY, totalH)
    val w0 = perspectiveRoadWidth(z0, topW, bottomW)
    val w1 = perspectiveRoadWidth(z1, topW, bottomW)
    val c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, viewportWidth)
    val c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, viewportWidth)

    path.reset()
    path.moveTo(c0 + w0 * (xNormFromCenter - halfWidthNorm), y0)
    path.lineTo(c0 + w0 * (xNormFromCenter + halfWidthNorm), y0)
    path.lineTo(c1 + w1 * (xNormFromCenter + halfWidthNorm), y1)
    path.lineTo(c1 + w1 * (xNormFromCenter - halfWidthNorm), y1)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawCurvedGuardrail(
    vanishX: Float,
    baseCenterX: Float,
    curveOffset: Float,
    viewportWidth: Float,
    topW: Float,
    bottomW: Float,
    horizonY: Float,
    totalH: Float,
    isLeft: Boolean,
    scrollNorm: Float,
    railColor: Color
) {
    val edgeMult = if (isLeft) -0.56f else 0.56f
    val segments = 10
    for (i in 0 until segments) {
        val z0 = i.toFloat() / segments
        val z1 = (i + 1).toFloat() / segments
        val y0 = perspectiveY(z0, horizonY, totalH) - 3f
        val y1 = perspectiveY(z1, horizonY, totalH) - 18f * z1
        val x0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, viewportWidth) +
            perspectiveRoadWidth(z0, topW, bottomW) * edgeMult
        val x1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, viewportWidth) +
            perspectiveRoadWidth(z1, topW, bottomW) * edgeMult

        drawLine(
            color = railColor,
            start = Offset(x0, y0),
            end = Offset(x1, y1),
            strokeWidth = 3f + 3.5f * z1
        )
    }

    val postCount = 8
    val step = 1f / postCount
    val scrollZ = (scrollNorm * 2.2f) % step
    for (i in 0 until postCount) {
        val z = (i * step + scrollZ).coerceIn(0.02f, 1.05f)
        val py = perspectiveY(z, horizonY, totalH)
        val rw = perspectiveRoadWidth(z, topW, bottomW)
        val cx = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, viewportWidth)
        val px = cx + rw * edgeMult
        val postH = 6f + 22f * perspectiveProgress(z)
        val postW = 2f + 4f * perspectiveProgress(z)
        drawRect(
            color = Color(0xFF475569),
            topLeft = Offset(px - postW / 2f, py - postH),
            size = Size(postW, postH)
        )
    }
}

private fun DrawScope.drawPerspectiveTrafficCar(
    centerBottom: Offset,
    carSize: Size,
    bodyColor: Color,
    isNight: Boolean,
    isOncoming: Boolean,
    isBraking: Boolean,
    scratchPath: Path
) {
    val w = carSize.width
    val h = carSize.height
    val left = centerBottom.x - w / 2f
    val top = centerBottom.y - h

    if (isOncoming) {
        // Oncoming headlight beam cast toward the player camera
        val beamAlpha = if (isNight) 0.36f else 0.14f
        scratchPath.reset()
        scratchPath.moveTo(left + w * 0.10f, top + h * 0.62f)
        scratchPath.lineTo(left + w * 0.90f, top + h * 0.62f)
        scratchPath.lineTo(left + w * 1.32f, centerBottom.y + h * 0.95f)
        scratchPath.lineTo(left - w * 0.32f, centerBottom.y + h * 0.95f)
        scratchPath.close()
        drawPath(
            path = scratchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFEF9C3).copy(alpha = beamAlpha), Color.Transparent),
                startY = top + h * 0.62f,
                endY = centerBottom.y + h * 0.95f
            )
        )
    }

    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(left - w * 0.08f, centerBottom.y - h * 0.16f),
        size = Size(w * 1.16f, h * 0.28f)
    )

    val wheelW = w * 0.18f
    val wheelH = h * 0.28f
    drawRoundRect(Color(0xFF090A0D), Offset(left + w * 0.04f, centerBottom.y - wheelH * 0.9f), Size(wheelW, wheelH), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFF090A0D), Offset(left + w - wheelW - w * 0.04f, centerBottom.y - wheelH * 0.9f), Size(wheelW, wheelH), CornerRadius(3f, 3f))

    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(left, top + h * 0.34f),
        size = Size(w, h * 0.58f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )

    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.12f, top + h * 0.38f)
    scratchPath.lineTo(left + w * 0.22f, top)
    scratchPath.lineTo(left + w * 0.78f, top)
    scratchPath.lineTo(left + w * 0.88f, top + h * 0.38f)
    scratchPath.close()
    drawPath(scratchPath, color = bodyColor.copy(alpha = 0.88f))

    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.18f, top + h * 0.36f)
    scratchPath.lineTo(left + w * 0.25f, top + h * 0.08f)
    scratchPath.lineTo(left + w * 0.75f, top + h * 0.08f)
    scratchPath.lineTo(left + w * 0.82f, top + h * 0.36f)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        color = if (isOncoming) Color(0xFF1E293B) else Color(0xFF0F172A)
    )

    if (isOncoming) {
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(left + w * 0.30f, top + h * 0.54f),
            size = Size(w * 0.40f, h * 0.20f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(left + w * 0.08f, top + h * 0.78f),
            size = Size(w * 0.84f, h * 0.12f)
        )
        val glowAlpha = if (isNight) 0.58f else 0.30f
        drawCircle(Color(0xFFFEF9C3).copy(alpha = glowAlpha), radius = w * 0.20f, center = Offset(left + w * 0.18f, top + h * 0.58f))
        drawCircle(Color(0xFFFEF9C3).copy(alpha = glowAlpha), radius = w * 0.20f, center = Offset(left + w * 0.82f, top + h * 0.58f))
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(left + w * 0.07f, top + h * 0.50f),
            size = Size(w * 0.20f, h * 0.14f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(left + w * 0.73f, top + h * 0.50f),
            size = Size(w * 0.20f, h * 0.14f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    } else {
        drawRect(
            color = Color(0xFF111318),
            topLeft = Offset(left + w * 0.05f, top + h * 0.74f),
            size = Size(w * 0.90f, h * 0.16f)
        )
        if (isNight || isBraking) {
            val tailGlow = if (isBraking) 0.55f else 0.35f
            drawCircle(RacingRedBright.copy(alpha = tailGlow), radius = w * 0.19f, center = Offset(left + w * 0.19f, top + h * 0.55f))
            drawCircle(RacingRedBright.copy(alpha = tailGlow), radius = w * 0.19f, center = Offset(left + w * 0.81f, top + h * 0.55f))
        }
        val lampColor = if (isBraking) Color(0xFFFF4D42) else RacingRedBright
        drawRoundRect(
            color = lampColor,
            topLeft = Offset(left + w * 0.08f, top + h * 0.48f),
            size = Size(w * 0.22f, h * 0.14f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = lampColor,
            topLeft = Offset(left + w * 0.70f, top + h * 0.48f),
            size = Size(w * 0.22f, h * 0.14f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        if (isBraking) {
            drawRect(
                color = Color(0xFFFF4D42),
                topLeft = Offset(left + w * 0.38f, top + h * 0.39f),
                size = Size(w * 0.24f, h * 0.06f)
            )
        }
    }
}

private fun DrawScope.drawPerspectivePlayerCar(
    centerBottom: Offset,
    carSize: Size,
    car: RaceCar,
    isNight: Boolean,
    tiltDegrees: Float,
    smoothSteer: Float,
    isBraking: Boolean,
    isNitroActive: Boolean,
    alpha: Float,
    scratchPath: Path
) {
    val w = carSize.width
    val h = carSize.height
    val left = centerBottom.x - w / 2f
    val top = centerBottom.y - h

    // Forward headlight cone glow onto asphalt (brighter at night)
    val coneAlpha = (if (isNight) 0.44f else 0.20f) * alpha
    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.15f, top + h * 0.15f)
    scratchPath.lineTo(left + w * 0.85f, top + h * 0.15f)
    scratchPath.lineTo(left + w * 1.45f, top - h * 1.65f)
    scratchPath.lineTo(left - w * 0.45f, top - h * 1.65f)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, (if (isNight) Color(0xFFE0F2FE) else TelemetryCyan).copy(alpha = coneAlpha)),
            startY = top - h * 1.65f,
            endY = top + h * 0.15f
        )
    )

    // Neon Underglow ring beneath player car
    val neon = car.neonColor.color
    if (neon != null) {
        drawOval(
            color = neon.copy(alpha = (if (isNight) 0.58f else 0.38f) * alpha),
            topLeft = Offset(left - w * 0.18f, centerBottom.y - h * 0.22f),
            size = Size(w * 1.36f, h * 0.36f)
        )
    }

    drawOval(
        color = Color.Black.copy(alpha = 0.65f * alpha),
        topLeft = Offset(left - w * 0.12f - smoothSteer * 6f, centerBottom.y - h * 0.18f),
        size = Size(w * 1.24f, h * 0.30f)
    )

    rotate(degrees = tiltDegrees, pivot = Offset(centerBottom.x, centerBottom.y - h * 0.4f)) {
        val wheelW = w * 0.19f
        val wheelH = h * 0.30f
        drawRoundRect(Color(0xFF07080B).copy(alpha = alpha), Offset(left - w * 0.02f, centerBottom.y - wheelH * 0.92f), Size(wheelW, wheelH), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF07080B).copy(alpha = alpha), Offset(left + w - wheelW + w * 0.02f, centerBottom.y - wheelH * 0.92f), Size(wheelW, wheelH), CornerRadius(5f, 5f))

        drawRoundRect(
            color = car.primaryColor.copy(alpha = alpha),
            topLeft = Offset(left, top + h * 0.30f),
            size = Size(w, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )

        val cabinInset = when (car.bodyStyle) {
            CarBodyStyle.PERFORMANCE_SUV -> 0.10f
            CarBodyStyle.HYPER_PROTO -> 0.22f
            else -> 0.14f
        }
        scratchPath.reset()
        scratchPath.moveTo(left + w * cabinInset, top + h * 0.36f)
        scratchPath.lineTo(left + w * (cabinInset + 0.12f), top + h * 0.02f)
        scratchPath.lineTo(left + w * (1f - cabinInset - 0.12f), top + h * 0.02f)
        scratchPath.lineTo(left + w * (1f - cabinInset), top + h * 0.36f)
        scratchPath.close()
        drawPath(scratchPath, color = car.primaryColor.copy(alpha = alpha))

        scratchPath.reset()
        scratchPath.moveTo(left + w * (cabinInset + 0.06f), top + h * 0.34f)
        scratchPath.lineTo(left + w * (cabinInset + 0.15f), top + h * 0.08f)
        scratchPath.lineTo(left + w * (1f - cabinInset - 0.15f), top + h * 0.08f)
        scratchPath.lineTo(left + w * (1f - cabinInset - 0.06f), top + h * 0.34f)
        scratchPath.close()
        val glassTint = car.windowTint.darknessAlpha * alpha
        drawPath(
            path = scratchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1E293B).copy(alpha = glassTint), Color(0xFF04070D).copy(alpha = glassTint)),
                startY = top + h * 0.08f,
                endY = top + h * 0.34f
            )
        )

        // Center racing stripe
        drawRect(
            color = car.stripeColor.copy(alpha = 0.88f * alpha),
            topLeft = Offset(centerBottom.x - w * 0.055f, top + h * 0.03f),
            size = Size(w * 0.11f, h * 0.84f)
        )

        // Spoiler / Roof Rack per car configuration
        when (car.spoilerStyle) {
            SpoilerStyle.GT_WING -> {
                drawRect(car.secondaryColor.copy(alpha = alpha), Offset(left + w * 0.22f, top + h * 0.19f), Size(w * 0.06f, h * 0.15f))
                drawRect(car.secondaryColor.copy(alpha = alpha), Offset(left + w * 0.72f, top + h * 0.19f), Size(w * 0.06f, h * 0.15f))
                drawRoundRect(
                    color = car.secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(left + w * 0.02f, top + h * 0.12f),
                    size = Size(w * 0.96f, h * 0.09f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            SpoilerStyle.LIP -> {
                drawRoundRect(
                    color = car.secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(left + w * 0.08f, top + h * 0.30f),
                    size = Size(w * 0.84f, h * 0.05f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
            SpoilerStyle.ROOF_RACK -> {
                drawRoundRect(
                    color = car.secondaryColor.copy(alpha = alpha),
                    topLeft = Offset(left + w * 0.22f, top - h * 0.02f),
                    size = Size(w * 0.56f, h * 0.05f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
            SpoilerStyle.NONE -> Unit
        }

        // Diffuser & Exhausts
        drawRoundRect(
            color = car.secondaryColor.copy(alpha = alpha),
            topLeft = Offset(left + w * 0.08f, top + h * 0.72f),
            size = Size(w * 0.84f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(Color(0xFF94A3B8).copy(alpha = alpha), radius = w * 0.045f, center = Offset(left + w * 0.24f, top + h * 0.82f))
        drawCircle(Color(0xFF94A3B8).copy(alpha = alpha), radius = w * 0.045f, center = Offset(left + w * 0.76f, top + h * 0.82f))
        if (car.quadExhaust) {
            drawCircle(Color(0xFFCBD5E1).copy(alpha = alpha), radius = w * 0.036f, center = Offset(left + w * 0.34f, top + h * 0.82f))
            drawCircle(Color(0xFFCBD5E1).copy(alpha = alpha), radius = w * 0.036f, center = Offset(left + w * 0.66f, top + h * 0.82f))
        }

        // Nitro flames
        if (isNitroActive) {
            val exhaustOffsets = if (car.quadExhaust) {
                floatArrayOf(left + w * 0.24f, left + w * 0.34f, left + w * 0.66f, left + w * 0.76f)
            } else {
                floatArrayOf(left + w * 0.24f, left + w * 0.76f)
            }
            for (exhaustX in exhaustOffsets) {
                scratchPath.reset()
                scratchPath.moveTo(exhaustX - w * 0.04f, top + h * 0.85f)
                scratchPath.lineTo(exhaustX + w * 0.04f, top + h * 0.85f)
                scratchPath.lineTo(exhaustX, top + h * 1.18f)
                scratchPath.close()
                drawPath(scratchPath, color = TelemetryCyan.copy(alpha = 0.9f * alpha))
            }
        }

        // Taillights
        val taillightColor = if (isBraking) Color(0xFFFF4D42) else RacingRedBright
        if (isBraking || isNight) {
            val glowA = if (isBraking) 0.42f else 0.24f
            drawCircle(RacingRedBright.copy(alpha = glowA * alpha), radius = w * 0.20f, center = Offset(left + w * 0.22f, top + h * 0.55f))
            drawCircle(RacingRedBright.copy(alpha = glowA * alpha), radius = w * 0.20f, center = Offset(left + w * 0.78f, top + h * 0.55f))
        }
        drawRoundRect(
            color = taillightColor.copy(alpha = alpha),
            topLeft = Offset(left + w * 0.09f, top + h * 0.50f),
            size = Size(w * 0.26f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = taillightColor.copy(alpha = alpha),
            topLeft = Offset(left + w * 0.65f, top + h * 0.50f),
            size = Size(w * 0.26f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = taillightColor.copy(alpha = (if (isBraking) 0.95f else 0.65f) * alpha),
            topLeft = Offset(left + w * 0.35f, top + h * 0.53f),
            size = Size(w * 0.30f, h * 0.04f)
        )
    }
}

private fun DrawScope.drawHoodCameraOverlay(
    centerX: Float,
    roadWidth: Float,
    primaryColor: Color,
    stripeColor: Color,
    smoothSteer: Float,
    bounceOffset: Float,
    isNitroActive: Boolean,
    isNight: Boolean,
    alpha: Float,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    val hoodTopY = h * 0.78f + bounceOffset * 1.4f
    val hoodHalfTopW = (roadWidth * 0.18f).coerceIn(w * 0.13f, w * 0.26f)
    val hoodHalfBotW = (roadWidth * 0.28f).coerceIn(w * 0.20f, w * 0.38f)

    scratchPath.reset()
    scratchPath.moveTo(centerX - hoodHalfTopW * 0.85f, hoodTopY + 4f)
    scratchPath.lineTo(centerX + hoodHalfTopW * 0.85f, hoodTopY + 4f)
    scratchPath.lineTo(centerX + hoodHalfTopW * 1.95f, h * 0.44f)
    scratchPath.lineTo(centerX - hoodHalfTopW * 1.95f, h * 0.44f)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                (if (isNitroActive) TelemetryCyan else Color(0xFFE0F2FE)).copy(alpha = (if (isNight) 0.36f else 0.22f) * alpha)
            ),
            startY = h * 0.44f,
            endY = hoodTopY + 4f
        )
    )

    rotate(degrees = smoothSteer * 2.2f, pivot = Offset(centerX, h)) {
        scratchPath.reset()
        scratchPath.moveTo(centerX - hoodHalfBotW, h + 12f)
        scratchPath.lineTo(centerX - hoodHalfTopW, hoodTopY)
        scratchPath.quadraticTo(centerX, hoodTopY - 14f, centerX + hoodHalfTopW, hoodTopY)
        scratchPath.lineTo(centerX + hoodHalfBotW, h + 12f)
        scratchPath.close()
        drawPath(
            path = scratchPath,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = alpha), primaryColor.copy(alpha = 0.82f * alpha)),
                startY = hoodTopY - 14f,
                endY = h
            )
        )

        val stripeTopW = hoodHalfTopW * 0.24f
        val stripeBotW = hoodHalfBotW * 0.24f
        scratchPath.reset()
        scratchPath.moveTo(centerX - stripeBotW, h + 12f)
        scratchPath.lineTo(centerX - stripeTopW, hoodTopY - 5f)
        scratchPath.lineTo(centerX + stripeTopW, hoodTopY - 5f)
        scratchPath.lineTo(centerX + stripeBotW, h + 12f)
        scratchPath.close()
        drawPath(scratchPath, color = stripeColor.copy(alpha = 0.9f * alpha))

        val ventW = hoodHalfTopW * 0.26f
        val ventH = h * 0.038f
        drawRoundRect(
            color = Color(0xFF0A0C10).copy(alpha = 0.9f * alpha),
            topLeft = Offset(centerX - hoodHalfTopW * 0.62f, hoodTopY + h * 0.045f),
            size = Size(ventW, ventH),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFF0A0C10).copy(alpha = 0.9f * alpha),
            topLeft = Offset(centerX + hoodHalfTopW * 0.62f - ventW, hoodTopY + h * 0.045f),
            size = Size(ventW, ventH),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

private fun DrawScope.drawCockpitCameraOverlay(
    primaryColor: Color,
    stripeColor: Color,
    smoothSteer: Float,
    bounceOffset: Float,
    isBraking: Boolean,
    isNitroActive: Boolean,
    alpha: Float,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    val dashTopY = h * 0.77f + bounceOffset * 1.1f

    val hoodPeekTopY = dashTopY - h * 0.055f
    scratchPath.reset()
    scratchPath.moveTo(w * 0.22f, dashTopY + 4f)
    scratchPath.lineTo(w * 0.30f, hoodPeekTopY)
    scratchPath.lineTo(w * 0.70f, hoodPeekTopY)
    scratchPath.lineTo(w * 0.78f, dashTopY + 4f)
    scratchPath.close()
    drawPath(scratchPath, color = primaryColor.copy(alpha = 0.92f * alpha))
    drawRect(
        color = stripeColor.copy(alpha = 0.85f * alpha),
        topLeft = Offset(w * 0.475f, hoodPeekTopY),
        size = Size(w * 0.05f, dashTopY - hoodPeekTopY + 4f)
    )

    val pillarW = w * 0.07f
    scratchPath.reset()
    scratchPath.moveTo(0f, 0f)
    scratchPath.lineTo(w * 0.14f, 0f)
    scratchPath.lineTo(pillarW, dashTopY)
    scratchPath.lineTo(0f, dashTopY)
    scratchPath.close()
    drawPath(scratchPath, color = Color(0xFF090B0F).copy(alpha = 0.92f * alpha))

    scratchPath.reset()
    scratchPath.moveTo(w, 0f)
    scratchPath.lineTo(w * 0.86f, 0f)
    scratchPath.lineTo(w - pillarW, dashTopY)
    scratchPath.lineTo(w, dashTopY)
    scratchPath.close()
    drawPath(scratchPath, color = Color(0xFF090B0F).copy(alpha = 0.92f * alpha))

    drawRect(
        color = Color(0xFF07090C).copy(alpha = 0.72f * alpha),
        topLeft = Offset.Zero,
        size = Size(w, h * 0.06f)
    )

    scratchPath.reset()
    scratchPath.moveTo(0f, dashTopY + h * 0.03f)
    scratchPath.quadraticTo(w * 0.5f, dashTopY - h * 0.04f, w, dashTopY + h * 0.03f)
    scratchPath.lineTo(w, h)
    scratchPath.lineTo(0f, h)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF1A1E28).copy(alpha = 0.96f * alpha), Color(0xFF0A0C10).copy(alpha = 0.98f * alpha)),
            startY = dashTopY - h * 0.04f,
            endY = h
        )
    )

    val dashAccent = when {
        isNitroActive -> TelemetryCyan
        isBraking -> RacingRedBright
        else -> RacingRed
    }
    drawLine(
        color = dashAccent.copy(alpha = 0.75f * alpha),
        start = Offset(w * 0.12f, dashTopY + h * 0.025f),
        end = Offset(w * 0.88f, dashTopY + h * 0.025f),
        strokeWidth = 4f
    )

    val wheelCenter = Offset(w * 0.5f, h * 0.91f)
    val wheelRadius = minOf(w * 0.16f, h * 0.14f)
    val wheelAngle = smoothSteer * 32f

    rotate(degrees = wheelAngle, pivot = wheelCenter) {
        drawCircle(
            color = Color(0xFF0D1016).copy(alpha = 0.96f * alpha),
            radius = wheelRadius,
            center = wheelCenter,
            style = Stroke(width = wheelRadius * 0.22f)
        )
        drawLine(
            color = RacingRedBright.copy(alpha = alpha),
            start = Offset(wheelCenter.x, wheelCenter.y - wheelRadius - wheelRadius * 0.1f),
            end = Offset(wheelCenter.x, wheelCenter.y - wheelRadius + wheelRadius * 0.12f),
            strokeWidth = 7f
        )
        drawLine(
            color = Color(0xFF2D3342).copy(alpha = alpha),
            start = Offset(wheelCenter.x - wheelRadius * 0.88f, wheelCenter.y),
            end = Offset(wheelCenter.x + wheelRadius * 0.88f, wheelCenter.y),
            strokeWidth = wheelRadius * 0.18f
        )
        drawLine(
            color = Color(0xFF2D3342).copy(alpha = alpha),
            start = wheelCenter,
            end = Offset(wheelCenter.x, wheelCenter.y + wheelRadius * 0.88f),
            strokeWidth = wheelRadius * 0.18f
        )
        drawCircle(color = Color(0xFF191C24).copy(alpha = alpha), radius = wheelRadius * 0.28f, center = wheelCenter)
        drawCircle(color = RacingRed.copy(alpha = alpha), radius = wheelRadius * 0.12f, center = wheelCenter)
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}
