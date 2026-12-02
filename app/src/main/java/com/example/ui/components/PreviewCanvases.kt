package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CarBodyStyle
import com.example.model.GameMap
import com.example.model.NeonColor
import com.example.model.RaceCar
import com.example.model.RimStyle
import com.example.model.SceneryTheme
import com.example.model.SpoilerStyle
import com.example.model.TimeOfDay
import com.example.model.WeatherType
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.TelemetryCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CarPreviewCanvas(
    car: RaceCar,
    modifier: Modifier = Modifier
) {
    val bodyPath = remember { Path() }
    val cabinPath = remember { Path() }
    val windowPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Studio backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0D14), Color(0xFF131823), CarbonPanel)
            )
        )

        // Spotlight glow tinted with car primary/stripe color
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    car.primaryColor.copy(alpha = 0.28f),
                    car.stripeColor.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.52f),
                radius = maxOf(w, h) * 0.62f
            ),
            radius = maxOf(w, h) * 0.62f,
            center = Offset(w * 0.52f, h * 0.52f)
        )

        // Subtle studio floor perspective grid
        val floorY = h * 0.78f
        drawLine(
            color = car.stripeColor.copy(alpha = 0.28f),
            start = Offset(0f, floorY),
            end = Offset(w, floorY),
            strokeWidth = 1.5f
        )
        for (i in 1..4) {
            val gy = floorY + (h - floorY) * (i / 4f)
            drawLine(
                color = Color.White.copy(alpha = 0.05f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
        }

        // Neon underglow aura
        val neonColor = car.neonColor.color
        if (neonColor != null) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonColor.copy(alpha = 0.68f),
                        neonColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.79f),
                    radius = w * 0.44f
                ),
                topLeft = Offset(w * 0.08f, h * 0.69f),
                size = Size(w * 0.84f, h * 0.20f)
            )
        }

        // Ground shadow under car
        drawOval(
            color = Color.Black.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.11f, h * 0.72f),
            size = Size(w * 0.78f, h * 0.14f)
        )

        drawStyledSideCar(
            car = car,
            w = w,
            h = h,
            bodyPath = bodyPath,
            cabinPath = cabinPath,
            windowPath = windowPath
        )
    }
}

private fun DrawScope.drawStyledSideCar(
    car: RaceCar,
    w: Float,
    h: Float,
    bodyPath: Path,
    cabinPath: Path,
    windowPath: Path
) {
    val left = w * 0.13f
    val right = w * 0.87f
    val carW = right - left
    val groundY = h * 0.79f

    val rideHeight = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> h * 0.12f
        CarBodyStyle.MUSCLE_CAR -> h * 0.08f
        CarBodyStyle.SPORT_COUPE -> h * 0.065f
        CarBodyStyle.SUPERCAR -> h * 0.048f
        CarBodyStyle.RACE_GT -> h * 0.045f
        CarBodyStyle.HYPER_PROTO -> h * 0.040f
    }

    val bodyBottom = groundY - rideHeight
    val beltY = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> bodyBottom - h * 0.24f
        CarBodyStyle.MUSCLE_CAR -> bodyBottom - h * 0.20f
        CarBodyStyle.SPORT_COUPE -> bodyBottom - h * 0.18f
        CarBodyStyle.SUPERCAR -> bodyBottom - h * 0.16f
        CarBodyStyle.RACE_GT -> bodyBottom - h * 0.17f
        CarBodyStyle.HYPER_PROTO -> bodyBottom - h * 0.15f
    }
    val roofY = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> beltY - h * 0.19f
        CarBodyStyle.MUSCLE_CAR -> beltY - h * 0.15f
        CarBodyStyle.SPORT_COUPE -> beltY - h * 0.145f
        CarBodyStyle.SUPERCAR -> beltY - h * 0.125f
        CarBodyStyle.RACE_GT -> beltY - h * 0.135f
        CarBodyStyle.HYPER_PROTO -> beltY - h * 0.115f
    }

    // Rear spoiler or roof rack
    when (car.spoilerStyle) {
        SpoilerStyle.GT_WING -> {
            val wingX = left + carW * 0.06f
            drawLine(
                color = car.secondaryColor,
                start = Offset(wingX + carW * 0.05f, beltY + 4f),
                end = Offset(wingX + carW * 0.03f, beltY - h * 0.11f),
                strokeWidth = 5f
            )
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(wingX - carW * 0.02f, beltY - h * 0.13f),
                size = Size(carW * 0.14f, h * 0.035f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(
                color = car.stripeColor,
                topLeft = Offset(wingX - carW * 0.02f, beltY - h * 0.13f),
                size = Size(carW * 0.03f, h * 0.035f)
            )
        }
        SpoilerStyle.LIP -> {
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(left + carW * 0.01f, beltY - h * 0.035f),
                size = Size(carW * 0.09f, h * 0.035f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        SpoilerStyle.ROOF_RACK -> {
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(left + carW * 0.24f, roofY - h * 0.03f),
                size = Size(carW * 0.36f, h * 0.024f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        SpoilerStyle.NONE -> Unit
    }

    // Cabin / Greenhouse silhouette
    cabinPath.reset()
    when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> {
            cabinPath.moveTo(left + carW * 0.08f, beltY + 3f)
            cabinPath.lineTo(left + carW * 0.14f, roofY)
            cabinPath.lineTo(left + carW * 0.58f, roofY)
            cabinPath.lineTo(left + carW * 0.74f, beltY + 3f)
        }
        CarBodyStyle.MUSCLE_CAR -> {
            cabinPath.moveTo(left + carW * 0.16f, beltY + 3f)
            cabinPath.lineTo(left + carW * 0.29f, roofY)
            cabinPath.lineTo(left + carW * 0.54f, roofY)
            cabinPath.lineTo(left + carW * 0.67f, beltY + 3f)
        }
        CarBodyStyle.HYPER_PROTO -> {
            cabinPath.moveTo(left + carW * 0.20f, beltY + 3f)
            cabinPath.quadraticTo(left + carW * 0.44f, roofY - h * 0.02f, left + carW * 0.70f, beltY + 3f)
        }
        else -> {
            cabinPath.moveTo(left + carW * 0.17f, beltY + 3f)
            cabinPath.lineTo(left + carW * 0.33f, roofY)
            cabinPath.lineTo(left + carW * 0.56f, roofY)
            cabinPath.lineTo(left + carW * 0.71f, beltY + 3f)
        }
    }
    cabinPath.close()
    drawPath(cabinPath, color = car.primaryColor)

    // Tinted glass greenhouse respecting WindowTint
    windowPath.reset()
    when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> {
            windowPath.moveTo(left + carW * 0.13f, beltY - 1f)
            windowPath.lineTo(left + carW * 0.17f, roofY + h * 0.03f)
            windowPath.lineTo(left + carW * 0.55f, roofY + h * 0.03f)
            windowPath.lineTo(left + carW * 0.70f, beltY - 1f)
        }
        CarBodyStyle.HYPER_PROTO -> {
            windowPath.moveTo(left + carW * 0.25f, beltY - 1f)
            windowPath.quadraticTo(left + carW * 0.45f, roofY + h * 0.01f, left + carW * 0.67f, beltY - 1f)
        }
        else -> {
            windowPath.moveTo(left + carW * 0.22f, beltY - 1f)
            windowPath.lineTo(left + carW * 0.35f, roofY + h * 0.028f)
            windowPath.lineTo(left + carW * 0.54f, roofY + h * 0.028f)
            windowPath.lineTo(left + carW * 0.68f, beltY - 1f)
        }
    }
    windowPath.close()
    val tintAlpha = car.windowTint.darknessAlpha
    drawPath(
        path = windowPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF475569).copy(alpha = (1.35f - tintAlpha).coerceIn(0.18f, 0.85f)),
                Color(0xFF04070D).copy(alpha = tintAlpha)
            )
        )
    )

    // Main lower body silhouette
    bodyPath.reset()
    when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> {
            bodyPath.moveTo(left, bodyBottom - h * 0.04f)
            bodyPath.lineTo(left + carW * 0.02f, beltY)
            bodyPath.lineTo(left + carW * 0.74f, beltY)
            bodyPath.lineTo(right - carW * 0.02f, beltY + h * 0.06f)
            bodyPath.lineTo(right, bodyBottom - h * 0.03f)
            bodyPath.lineTo(left, bodyBottom)
        }
        CarBodyStyle.MUSCLE_CAR -> {
            bodyPath.moveTo(left, bodyBottom - h * 0.03f)
            bodyPath.lineTo(left + carW * 0.02f, beltY - h * 0.015f)
            bodyPath.lineTo(left + carW * 0.64f, beltY)
            bodyPath.lineTo(left + carW * 0.96f, beltY + h * 0.025f)
            bodyPath.lineTo(right, bodyBottom - h * 0.02f)
            bodyPath.lineTo(left, bodyBottom)
        }
        CarBodyStyle.SUPERCAR, CarBodyStyle.HYPER_PROTO -> {
            bodyPath.moveTo(left, bodyBottom - h * 0.03f)
            bodyPath.lineTo(left + carW * 0.04f, beltY - h * 0.01f)
            bodyPath.lineTo(left + carW * 0.70f, beltY + h * 0.015f)
            bodyPath.quadraticTo(right - carW * 0.04f, beltY + h * 0.055f, right, bodyBottom - h * 0.01f)
            bodyPath.lineTo(left, bodyBottom)
        }
        else -> {
            bodyPath.moveTo(left, bodyBottom - h * 0.03f)
            bodyPath.lineTo(left + carW * 0.03f, beltY)
            bodyPath.lineTo(left + carW * 0.70f, beltY + h * 0.01f)
            bodyPath.lineTo(right - carW * 0.03f, beltY + h * 0.065f)
            bodyPath.lineTo(right, bodyBottom - h * 0.015f)
            bodyPath.lineTo(left, bodyBottom)
        }
    }
    bodyPath.close()
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(car.primaryColor, car.primaryColor.copy(alpha = 0.82f)),
            startY = beltY,
            endY = bodyBottom
        )
    )

    // Racing stripe / side livery accent
    drawRoundRect(
        color = car.stripeColor.copy(alpha = 0.92f),
        topLeft = Offset(left + carW * 0.06f, beltY + (bodyBottom - beltY) * 0.34f),
        size = Size(carW * 0.82f, h * 0.028f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Carbon side skirt / diffuser / splitter
    drawRect(
        color = car.secondaryColor,
        topLeft = Offset(left + carW * 0.02f, bodyBottom - h * 0.032f),
        size = Size(carW * 0.96f, h * 0.032f)
    )
    if (car.bodyStyle == CarBodyStyle.RACE_GT || car.bodyStyle == CarBodyStyle.HYPER_PROTO) {
        drawRect(
            color = car.stripeColor,
            topLeft = Offset(right - carW * 0.06f, bodyBottom - h * 0.024f),
            size = Size(carW * 0.08f, h * 0.018f)
        )
    }

    // Side air intake scoop for supercars/racers
    if (car.bodyStyle == CarBodyStyle.SUPERCAR || car.bodyStyle == CarBodyStyle.RACE_GT || car.bodyStyle == CarBodyStyle.HYPER_PROTO) {
        drawRoundRect(
            color = Color(0xFF07090D),
            topLeft = Offset(left + carW * 0.35f, beltY + h * 0.045f),
            size = Size(carW * 0.14f, h * 0.075f),
            cornerRadius = CornerRadius(5f, 5f)
        )
    }

    // Headlight & taillight LEDs
    drawRoundRect(
        color = PureWhite,
        topLeft = Offset(right - carW * 0.085f, beltY + h * 0.055f),
        size = Size(carW * 0.07f, h * 0.028f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = RacingRedBright,
        topLeft = Offset(left + carW * 0.012f, beltY + h * 0.032f),
        size = Size(carW * 0.055f, h * 0.028f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Exhaust tip(s)
    drawCircle(
        color = Color(0xFFCBD5E1),
        radius = h * 0.016f,
        center = Offset(left + carW * 0.02f, bodyBottom - h * 0.015f)
    )
    if (car.quadExhaust) {
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = h * 0.014f,
            center = Offset(left + carW * 0.05f, bodyBottom - h * 0.015f)
        )
    }

    // Wheels
    val wheelRadius = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> h * 0.128f
        else -> h * 0.112f
    }
    val rearWheelCenter = Offset(left + carW * 0.22f, groundY - wheelRadius)
    val frontWheelCenter = Offset(left + carW * 0.77f, groundY - wheelRadius)

    drawStudioWheel(rearWheelCenter, wheelRadius, car.stripeColor, car.rimStyle)
    drawStudioWheel(frontWheelCenter, wheelRadius, car.stripeColor, car.rimStyle)
}

private fun DrawScope.drawStudioWheel(
    center: Offset,
    radius: Float,
    caliperColor: Color,
    rimStyle: RimStyle
) {
    drawCircle(color = Color(0xFF07090C), radius = radius, center = center)
    drawCircle(
        color = Color(0xFF334155),
        radius = radius * 0.88f,
        center = center,
        style = Stroke(width = 2f)
    )
    val rimColor = when (rimStyle) {
        RimStyle.STOCK -> Color(0xFF64748B)
        RimStyle.SPORT_FIVE -> Color(0xFFCBD5E1)
        RimStyle.TRACK_MULTI -> Color(0xFFF59E0B)
        RimStyle.DEEP_DISH -> Color(0xFFE2E8F0)
        RimStyle.AERO_BLADE -> TelemetryCyan
    }
    drawCircle(color = Color(0xFF141821), radius = radius * 0.65f, center = center)
    drawCircle(color = caliperColor.copy(alpha = 0.8f), radius = radius * 0.26f, center = Offset(center.x + radius * 0.18f, center.y))

    val spokeCount = when (rimStyle) {
        RimStyle.STOCK -> 4
        RimStyle.SPORT_FIVE -> 5
        RimStyle.TRACK_MULTI -> 8
        RimStyle.DEEP_DISH -> 6
        RimStyle.AERO_BLADE -> 3
    }
    val innerR = radius * 0.16f
    val outerR = radius * 0.62f
    for (i in 0 until spokeCount) {
        val angle = (2.0 * PI * i / spokeCount)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color = rimColor,
            start = Offset(center.x + dx * innerR, center.y + dy * innerR),
            end = Offset(center.x + dx * outerR, center.y + dy * outerR),
            strokeWidth = if (rimStyle == RimStyle.AERO_BLADE) 3.4f else 2.2f
        )
    }
    if (rimStyle == RimStyle.DEEP_DISH) {
        drawCircle(color = rimColor, radius = radius * 0.62f, center = center, style = Stroke(width = 3f))
    }
    drawCircle(color = Color(0xFF94A3B8), radius = radius * 0.16f, center = center)
}

@Composable
fun MapPreviewCanvas(
    map: GameMap,
    modifier: Modifier = Modifier,
    weather: WeatherType = WeatherType.SUNNY,
    timeOfDay: TimeOfDay = if (map.isNight) TimeOfDay.NIGHT else TimeOfDay.DAY
) {
    val path = remember { Path() }
    val showNight = map.isNight || timeOfDay == TimeOfDay.NIGHT

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val horizonY = h * 0.44f

        // 1. Sky
        val skyTop = if (showNight && !map.isNight) Color(0xFF02040A) else map.skyTop
        val skyMid = if (showNight && !map.isNight) Color(0xFF0F172A) else map.skyMid
        val skyHor = if (showNight && !map.isNight) Color(0xFF1E1B4B) else map.skyHorizon
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(skyTop, skyMid, skyHor),
                startY = 0f,
                endY = horizonY
            ),
            topLeft = Offset.Zero,
            size = Size(w, horizonY + 2f)
        )

        if (showNight) {
            val stars = floatArrayOf(0.12f, 0.16f, 0.27f, 0.09f, 0.42f, 0.20f, 0.65f, 0.12f, 0.84f, 0.18f)
            for (i in stars.indices step 2) {
                drawCircle(
                    color = PureWhite.copy(alpha = 0.65f),
                    radius = 1.8f,
                    center = Offset(w * stars[i], horizonY * stars[i + 1] * 2.5f)
                )
            }
        }

        // Sun / Moon
        val celestialPos = Offset(w * 0.76f, horizonY * 0.42f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    map.sunOrMoonColor.copy(alpha = 0.9f),
                    map.sunOrMoonColor.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                center = celestialPos,
                radius = w * 0.18f
            ),
            radius = w * 0.18f,
            center = celestialPos
        )
        drawCircle(
            color = map.sunOrMoonColor,
            radius = h * 0.065f,
            center = celestialPos
        )

        // 2. Environment-specific Horizon Silhouette
        when (map.sceneryTheme) {
            SceneryTheme.CITY_SKYLINE, SceneryTheme.NIGHT_METROPOLIS -> {
                val buildingWidths = floatArrayOf(0.08f, 0.07f, 0.09f, 0.06f, 0.10f, 0.07f, 0.08f, 0.09f, 0.07f)
                val buildingHeights = floatArrayOf(0.16f, 0.26f, 0.20f, 0.30f, 0.18f, 0.28f, 0.22f, 0.25f, 0.15f)
                var bx = 0.04f
                for (i in buildingWidths.indices) {
                    val bw = w * buildingWidths[i]
                    val bh = h * buildingHeights[i]
                    drawRect(
                        color = map.mountainFrontColor,
                        topLeft = Offset(w * bx, horizonY - bh),
                        size = Size(bw * 0.92f, bh + 2f)
                    )
                    if (map.isNight) {
                        val winColor = if (i % 2 == 0) CoinGold.copy(alpha = 0.65f) else TelemetryCyan.copy(alpha = 0.65f)
                        for (row in 1..3) {
                            drawRect(
                                color = winColor,
                                topLeft = Offset(w * bx + bw * 0.24f, horizonY - bh + row * 12f),
                                size = Size(bw * 0.42f, 3f)
                            )
                        }
                    }
                    bx += buildingWidths[i] + 0.015f
                }
            }
            SceneryTheme.DESERT_DUNES -> {
                path.reset()
                path.moveTo(0f, horizonY)
                path.lineTo(w * 0.12f, horizonY - h * 0.14f)
                path.lineTo(w * 0.30f, horizonY - h * 0.14f)
                path.lineTo(w * 0.38f, horizonY - h * 0.04f)
                path.lineTo(w * 0.62f, horizonY - h * 0.16f)
                path.lineTo(w * 0.82f, horizonY - h * 0.16f)
                path.lineTo(w, horizonY - h * 0.06f)
                path.lineTo(w, horizonY)
                path.close()
                drawPath(path, color = map.mountainFrontColor)
            }
            else -> {
                path.reset()
                path.moveTo(0f, horizonY)
                path.lineTo(w * 0.16f, horizonY - h * 0.16f)
                path.lineTo(w * 0.34f, horizonY - h * 0.07f)
                path.lineTo(w * 0.54f, horizonY - h * 0.20f)
                path.lineTo(w * 0.74f, horizonY - h * 0.08f)
                path.lineTo(w * 0.90f, horizonY - h * 0.15f)
                path.lineTo(w, horizonY - h * 0.04f)
                path.lineTo(w, horizonY)
                path.close()
                drawPath(path, color = map.mountainFrontColor)
                if (map.sceneryTheme == SceneryTheme.SNOW_ALPINE) {
                    path.reset()
                    path.moveTo(w * 0.49f, horizonY - h * 0.14f)
                    path.lineTo(w * 0.54f, horizonY - h * 0.20f)
                    path.lineTo(w * 0.59f, horizonY - h * 0.14f)
                    path.close()
                    drawPath(path, color = PureWhite.copy(alpha = 0.9f))
                }
            }
        }

        // 3. Terrain
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(map.terrainDarkColor, map.terrainLightColor),
                startY = horizonY,
                endY = h
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY)
        )

        if (map.sceneryTheme == SceneryTheme.COASTAL_OCEAN) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0369A1), Color(0xFF0EA5E9)),
                    startY = horizonY,
                    endY = h
                ),
                topLeft = Offset(w * 0.52f, horizonY),
                size = Size(w * 0.48f, h - horizonY)
            )
            drawRect(
                color = Color(0xFFE5C794),
                topLeft = Offset(0f, horizonY),
                size = Size(w * 0.52f, h - horizonY)
            )
        }

        // 4. Curved 4-Lane Two-Way Road Preview
        val curveShift = w * 0.09f * map.roadCurvatureStrength
        val topCenter = w * 0.5f + curveShift
        val botCenter = w * 0.5f
        val topRoadW = w * 0.14f
        val botRoadW = w * 0.72f

        path.reset()
        path.moveTo(topCenter - topRoadW * 0.56f, horizonY)
        path.lineTo(topCenter + topRoadW * 0.56f, horizonY)
        path.lineTo(botCenter + botRoadW * 0.55f, h)
        path.lineTo(botCenter - botRoadW * 0.55f, h)
        path.close()
        drawPath(path, color = map.shoulderColor)

        path.reset()
        path.moveTo(topCenter - topRoadW * 0.5f, horizonY)
        path.lineTo(topCenter + topRoadW * 0.5f, horizonY)
        path.lineTo(botCenter + botRoadW * 0.5f, h)
        path.lineTo(botCenter - botRoadW * 0.5f, h)
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(map.roadTopColor, map.roadBottomColor),
                startY = horizonY,
                endY = h
            )
        )

        // Outer edge lines
        drawLine(
            color = map.edgeLineColor,
            start = Offset(topCenter - topRoadW * 0.47f, horizonY),
            end = Offset(botCenter - botRoadW * 0.47f, h),
            strokeWidth = 2.5f
        )
        drawLine(
            color = map.edgeLineColor,
            start = Offset(topCenter + topRoadW * 0.47f, horizonY),
            end = Offset(botCenter + botRoadW * 0.47f, h),
            strokeWidth = 2.5f
        )

        // Lane dashes for oncoming (left) and player-direction (right) pairs
        val dashColor = if (map.isNight) TelemetryCyan.copy(alpha = 0.85f) else PureWhite.copy(alpha = 0.80f)
        for (laneOffset in floatArrayOf(-0.25f, 0.25f)) {
            for (seg in 0 until 4) {
                val t0 = seg * 0.25f + 0.04f
                val t1 = t0 + 0.14f
                val x0 = topCenter + topRoadW * laneOffset + ((botCenter + botRoadW * laneOffset) - (topCenter + topRoadW * laneOffset)) * t0
                val y0 = horizonY + (h - horizonY) * t0
                val x1 = topCenter + topRoadW * laneOffset + ((botCenter + botRoadW * laneOffset) - (topCenter + topRoadW * laneOffset)) * t1
                val y1 = horizonY + (h - horizonY) * t1
                drawLine(
                    color = dashColor,
                    start = Offset(x0, y0),
                    end = Offset(x1, y1),
                    strokeWidth = 1.8f
                )
            }
        }

        // Double center divider separating two-way traffic
        val centerDividerColor = if (map.isNight) Color(0xFFF59E0B) else Color(0xFFFACC15)
        drawLine(
            color = centerDividerColor,
            start = Offset(topCenter - topRoadW * 0.02f, horizonY),
            end = Offset(botCenter - botRoadW * 0.015f, h),
            strokeWidth = 2f
        )
        drawLine(
            color = centerDividerColor,
            start = Offset(topCenter + topRoadW * 0.02f, horizonY),
            end = Offset(botCenter + botRoadW * 0.015f, h),
            strokeWidth = 2f
        )

        // Foreground roadside prop accent
        when (map.sceneryTheme) {
            SceneryTheme.DESERT_DUNES -> {
                drawCircle(color = Color(0xFF15803D), radius = 6f, center = Offset(w * 0.14f, h * 0.70f))
                drawRect(color = Color(0xFF15803D), topLeft = Offset(w * 0.14f - 3f, h * 0.63f), size = Size(6f, 22f))
            }
            SceneryTheme.COASTAL_OCEAN -> {
                drawRect(color = Color(0xFF78350F), topLeft = Offset(w * 0.16f, h * 0.56f), size = Size(4f, 28f))
                drawCircle(color = Color(0xFF16A34A), radius = 9f, center = Offset(w * 0.18f, h * 0.54f))
            }
            SceneryTheme.FOREST_WOODS, SceneryTheme.MOUNTAIN_CLIFFS -> {
                drawCircle(color = Color(0xFF14532D), radius = 10f, center = Offset(w * 0.15f, h * 0.64f))
                drawCircle(color = Color(0xFF14532D), radius = 10f, center = Offset(w * 0.85f, h * 0.66f))
            }
            SceneryTheme.SNOW_ALPINE -> {
                drawCircle(color = Color(0xFF1E3A5F), radius = 10f, center = Offset(w * 0.15f, h * 0.65f))
                drawCircle(color = PureWhite, radius = 5f, center = Offset(w * 0.15f, h * 0.61f))
            }
            SceneryTheme.CITY_SKYLINE, SceneryTheme.NIGHT_METROPOLIS -> {
                val poleColor = map.guardrailColor
                drawRect(color = poleColor, topLeft = Offset(w * 0.16f, h * 0.50f), size = Size(3f, 34f))
                drawCircle(
                    color = if (map.isNight) TelemetryCyan else CoinGold,
                    radius = 5f,
                    center = Offset(w * 0.19f, h * 0.50f)
                )
            }
        }

        // Weather preview overlay
        when (weather) {
            WeatherType.RAIN -> {
                drawRect(color = Color(0xFF0F172A).copy(alpha = 0.24f), size = Size(w, h))
                for (r in 0..14) {
                    val rx = w * ((r * 0.073f + 0.04f) % 1f)
                    val ry = h * ((r * 0.19f + 0.08f) % 0.85f)
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.55f),
                        start = Offset(rx, ry),
                        end = Offset(rx - 6f, ry + 14f),
                        strokeWidth = 1.6f
                    )
                }
            }
            WeatherType.FOG -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFCBD5E1).copy(alpha = 0.20f), Color(0xFFE2E8F0).copy(alpha = 0.42f), Color.Transparent),
                        startY = horizonY * 0.4f,
                        endY = h * 0.85f
                    ),
                    size = Size(w, h)
                )
            }
            WeatherType.SNOW -> {
                for (s in 0..14) {
                    val sx = w * ((s * 0.089f + 0.05f) % 1f)
                    val sy = h * ((s * 0.17f + 0.06f) % 0.88f)
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.78f),
                        radius = 2.2f,
                        center = Offset(sx, sy)
                    )
                }
            }
            WeatherType.SUNNY -> Unit
        }

        // Bottom gradient fade into card surface
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, CarbonPanel.copy(alpha = 0.85f)),
                startY = h * 0.68f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.68f),
            size = Size(w, h * 0.32f)
        )
    }
}
