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
import androidx.compose.ui.graphics.lerp
import com.example.model.CarBodyStyle
import com.example.model.GameMap
import com.example.model.RaceCar
import com.example.model.RimStyle
import com.example.model.SceneryTheme
import com.example.model.SpoilerStyle
import com.example.model.TimeOfDay
import com.example.model.WeatherType
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.ShowroomFloor
import com.example.ui.theme.TelemetryCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CarPreviewCanvas(
    car: RaceCar,
    modifier: Modifier = Modifier,
    ambientPhase: Float = 0f
) {
    val bodyPath = remember { Path() }
    val cabinPath = remember { Path() }
    val windowPath = remember { Path() }
    val lightConePath = remember { Path() }
    val sheenPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val floorY = h * 0.77f
        val pulse = 0.5f + 0.5f * sin(ambientPhase)

        // 1. Deep showroom dome backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF06080D),
                    Color(0xFF0E131E),
                    Color(0xFF151B28),
                    ShowroomFloor
                )
            )
        )

        // 2. Overhead studio light beam cone
        lightConePath.reset()
        lightConePath.moveTo(w * 0.24f, 0f)
        lightConePath.lineTo(w * 0.76f, 0f)
        lightConePath.lineTo(w * 0.94f, floorY)
        lightConePath.lineTo(w * 0.06f, floorY)
        lightConePath.close()
        drawPath(
            path = lightConePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.07f + pulse * 0.025f),
                    car.primaryColor.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = floorY
            )
        )

        // 3. Ambient colored halo behind the car silhouette
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    car.primaryColor.copy(alpha = 0.30f + pulse * 0.06f),
                    car.stripeColor.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.48f),
                radius = maxOf(w, h) * 0.58f
            ),
            radius = maxOf(w, h) * 0.58f,
            center = Offset(w * 0.50f, h * 0.48f)
        )

        // Subtle horizon strip dividing studio wall and reflective floor
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    TelemetryCyan.copy(alpha = 0.28f),
                    car.stripeColor.copy(alpha = 0.38f),
                    TelemetryCyan.copy(alpha = 0.28f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, floorY - h * 0.06f),
            end = Offset(w, floorY - h * 0.06f),
            strokeWidth = 1.5f
        )

        // 4. Reflective showroom floor & turntable platform rings
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0D14), ShowroomFloor),
                startY = floorY - h * 0.06f,
                endY = h
            ),
            topLeft = Offset(0f, floorY - h * 0.06f),
            size = Size(w, h - (floorY - h * 0.06f))
        )

        // Outer turntable ring
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    TelemetryCyan.copy(alpha = 0.34f),
                    PureWhite.copy(alpha = 0.26f),
                    car.stripeColor.copy(alpha = 0.38f),
                    Color.Transparent
                )
            ),
            topLeft = Offset(w * 0.05f, floorY - h * 0.045f),
            size = Size(w * 0.90f, h * 0.19f),
            style = Stroke(width = 2.2f)
        )
        drawOval(
            color = PureWhite.copy(alpha = 0.05f),
            topLeft = Offset(w * 0.10f, floorY - h * 0.025f),
            size = Size(w * 0.80f, h * 0.14f),
            style = Stroke(width = 1.2f)
        )

        // Subtle perspective grid lines on floor
        for (i in 1..4) {
            val gy = floorY + (h - floorY) * (i / 4f)
            drawLine(
                color = Color.White.copy(alpha = 0.04f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
        }

        // 5. Soft showroom floor reflection under chassis
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    car.primaryColor.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                startY = floorY,
                endY = h * 0.94f
            ),
            topLeft = Offset(w * 0.12f, floorY),
            size = Size(w * 0.76f, h * 0.15f)
        )

        // 6. Neon underglow aura (if equipped)
        val neonColor = car.neonColor.color
        if (neonColor != null) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        neonColor.copy(alpha = 0.72f),
                        neonColor.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, floorY + h * 0.01f),
                    radius = w * 0.46f
                ),
                topLeft = Offset(w * 0.06f, floorY - h * 0.07f),
                size = Size(w * 0.88f, h * 0.20f)
            )
        }

        // 7. Multi-layered contact shadow & ambient occlusion under the car
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.06f, floorY - h * 0.04f),
            size = Size(w * 0.88f, h * 0.16f)
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.82f),
            topLeft = Offset(w * 0.11f, floorY - h * 0.015f),
            size = Size(w * 0.78f, h * 0.095f)
        )

        // 8. Detailed layered side-profile racing car illustration
        drawStyledSideCar(
            car = car,
            w = w,
            h = h,
            floorY = floorY,
            bodyPath = bodyPath,
            cabinPath = cabinPath,
            windowPath = windowPath,
            sheenPath = sheenPath
        )
    }
}

private fun DrawScope.drawStyledSideCar(
    car: RaceCar,
    w: Float,
    h: Float,
    floorY: Float,
    bodyPath: Path,
    cabinPath: Path,
    windowPath: Path,
    sheenPath: Path
) {
    val left = w * 0.09f
    val right = w * 0.91f
    val carW = right - left
    val groundY = floorY + h * 0.015f

    val rideHeight = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> h * 0.125f
        CarBodyStyle.MUSCLE_CAR -> h * 0.082f
        CarBodyStyle.SPORT_COUPE -> h * 0.068f
        CarBodyStyle.SUPERCAR -> h * 0.050f
        CarBodyStyle.RACE_GT -> h * 0.046f
        CarBodyStyle.HYPER_PROTO -> h * 0.042f
    }

    val bodyBottom = groundY - rideHeight
    val beltY = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> bodyBottom - h * 0.25f
        CarBodyStyle.MUSCLE_CAR -> bodyBottom - h * 0.21f
        CarBodyStyle.SPORT_COUPE -> bodyBottom - h * 0.19f
        CarBodyStyle.SUPERCAR -> bodyBottom - h * 0.17f
        CarBodyStyle.RACE_GT -> bodyBottom - h * 0.18f
        CarBodyStyle.HYPER_PROTO -> bodyBottom - h * 0.16f
    }
    val roofY = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> beltY - h * 0.20f
        CarBodyStyle.MUSCLE_CAR -> beltY - h * 0.155f
        CarBodyStyle.SPORT_COUPE -> beltY - h * 0.15f
        CarBodyStyle.SUPERCAR -> beltY - h * 0.13f
        CarBodyStyle.RACE_GT -> beltY - h * 0.14f
        CarBodyStyle.HYPER_PROTO -> beltY - h * 0.12f
    }

    val highlightPaint = lerp(car.primaryColor, PureWhite, 0.26f)
    val shadowPaint = lerp(car.primaryColor, Color.Black, 0.34f)

    // Rear spoiler or roof rack
    when (car.spoilerStyle) {
        SpoilerStyle.GT_WING -> {
            val wingX = left + carW * 0.05f
            drawLine(
                color = car.secondaryColor,
                start = Offset(wingX + carW * 0.05f, beltY + 4f),
                end = Offset(wingX + carW * 0.025f, beltY - h * 0.12f),
                strokeWidth = 6f
            )
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(wingX - carW * 0.025f, beltY - h * 0.145f),
                size = Size(carW * 0.155f, h * 0.038f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(
                color = car.stripeColor,
                topLeft = Offset(wingX - carW * 0.025f, beltY - h * 0.145f),
                size = Size(carW * 0.032f, h * 0.038f)
            )
        }
        SpoilerStyle.LIP -> {
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(left + carW * 0.008f, beltY - h * 0.038f),
                size = Size(carW * 0.095f, h * 0.038f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        SpoilerStyle.ROOF_RACK -> {
            drawRoundRect(
                color = car.secondaryColor,
                topLeft = Offset(left + carW * 0.22f, roofY - h * 0.032f),
                size = Size(carW * 0.38f, h * 0.025f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
        SpoilerStyle.NONE -> Unit
    }

    // Cabin / Greenhouse silhouette with metallic roof shading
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
            cabinPath.moveTo(left + carW * 0.19f, beltY + 3f)
            cabinPath.quadraticTo(left + carW * 0.44f, roofY - h * 0.025f, left + carW * 0.71f, beltY + 3f)
        }
        else -> {
            cabinPath.moveTo(left + carW * 0.16f, beltY + 3f)
            cabinPath.lineTo(left + carW * 0.32f, roofY)
            cabinPath.lineTo(left + carW * 0.56f, roofY)
            cabinPath.lineTo(left + carW * 0.72f, beltY + 3f)
        }
    }
    cabinPath.close()
    drawPath(
        path = cabinPath,
        brush = Brush.verticalGradient(
            colors = listOf(highlightPaint, car.primaryColor),
            startY = roofY,
            endY = beltY
        )
    )

    // Tinted glass greenhouse respecting WindowTint + glass reflection streak
    windowPath.reset()
    when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> {
            windowPath.moveTo(left + carW * 0.13f, beltY - 1f)
            windowPath.lineTo(left + carW * 0.17f, roofY + h * 0.03f)
            windowPath.lineTo(left + carW * 0.55f, roofY + h * 0.03f)
            windowPath.lineTo(left + carW * 0.70f, beltY - 1f)
        }
        CarBodyStyle.HYPER_PROTO -> {
            windowPath.moveTo(left + carW * 0.24f, beltY - 1f)
            windowPath.quadraticTo(left + carW * 0.45f, roofY + h * 0.01f, left + carW * 0.68f, beltY - 1f)
        }
        else -> {
            windowPath.moveTo(left + carW * 0.21f, beltY - 1f)
            windowPath.lineTo(left + carW * 0.34f, roofY + h * 0.028f)
            windowPath.lineTo(left + carW * 0.54f, roofY + h * 0.028f)
            windowPath.lineTo(left + carW * 0.68f, beltY - 1f)
        }
    }
    windowPath.close()
    val tintAlpha = car.windowTint.darknessAlpha
    drawPath(
        path = windowPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF64748B).copy(alpha = (1.38f - tintAlpha).coerceIn(0.20f, 0.85f)),
                Color(0xFF0A111D).copy(alpha = tintAlpha),
                Color(0xFF020408).copy(alpha = tintAlpha)
            ),
            start = Offset(left + carW * 0.30f, roofY),
            end = Offset(left + carW * 0.56f, beltY)
        )
    )
    // Specular diagonal glass streak
    drawLine(
        color = PureWhite.copy(alpha = (0.45f - tintAlpha * 0.25f).coerceAtLeast(0.12f)),
        start = Offset(left + carW * 0.36f, roofY + h * 0.035f),
        end = Offset(left + carW * 0.46f, beltY - 3f),
        strokeWidth = 3f
    )
    // B-pillar separation
    if (car.bodyStyle != CarBodyStyle.HYPER_PROTO) {
        drawLine(
            color = Color(0xFF0B0E14),
            start = Offset(left + carW * 0.43f, roofY + h * 0.025f),
            end = Offset(left + carW * 0.42f, beltY),
            strokeWidth = 3.2f
        )
    }

    // Main lower body silhouette with sculpted metallic gradient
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
            colors = listOf(highlightPaint, car.primaryColor, shadowPaint),
            startY = beltY,
            endY = bodyBottom
        )
    )

    // Lacquer reflection sweep across body panel
    sheenPath.reset()
    val midBodyY = beltY + (bodyBottom - beltY) * 0.36f
    sheenPath.moveTo(left + carW * 0.10f, beltY + h * 0.02f)
    sheenPath.lineTo(left + carW * 0.72f, beltY + h * 0.025f)
    sheenPath.lineTo(left + carW * 0.64f, midBodyY)
    sheenPath.lineTo(left + carW * 0.14f, midBodyY - h * 0.01f)
    sheenPath.close()
    drawPath(
        path = sheenPath,
        brush = Brush.verticalGradient(
            colors = listOf(PureWhite.copy(alpha = 0.22f), Color.Transparent),
            startY = beltY,
            endY = midBodyY
        )
    )

    // Crisp beltline crease highlight & door seam
    drawLine(
        color = PureWhite.copy(alpha = 0.36f),
        start = Offset(left + carW * 0.05f, beltY + h * 0.014f),
        end = Offset(left + carW * 0.72f, beltY + h * 0.024f),
        strokeWidth = 1.6f
    )
    drawLine(
        color = Color.Black.copy(alpha = 0.35f),
        start = Offset(left + carW * 0.37f, beltY + h * 0.02f),
        end = Offset(left + carW * 0.36f, bodyBottom - h * 0.035f),
        strokeWidth = 1.6f
    )

    // Racing stripe / side livery accent
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                car.stripeColor.copy(alpha = 0.75f),
                car.stripeColor,
                car.stripeColor.copy(alpha = 0.85f)
            )
        ),
        topLeft = Offset(left + carW * 0.06f, beltY + (bodyBottom - beltY) * 0.44f),
        size = Size(carW * 0.82f, h * 0.028f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Side wing mirror
    drawRoundRect(
        color = highlightPaint,
        topLeft = Offset(left + carW * 0.58f, beltY - h * 0.022f),
        size = Size(carW * 0.042f, h * 0.026f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Carbon side skirt / diffuser / splitter
    drawRect(
        color = car.secondaryColor,
        topLeft = Offset(left + carW * 0.02f, bodyBottom - h * 0.034f),
        size = Size(carW * 0.96f, h * 0.034f)
    )
    if (car.bodyStyle == CarBodyStyle.RACE_GT || car.bodyStyle == CarBodyStyle.HYPER_PROTO) {
        drawRect(
            color = car.stripeColor,
            topLeft = Offset(right - carW * 0.065f, bodyBottom - h * 0.026f),
            size = Size(carW * 0.085f, h * 0.020f)
        )
    }

    // Side air intake scoop for supercars/racers
    if (car.bodyStyle == CarBodyStyle.SUPERCAR || car.bodyStyle == CarBodyStyle.RACE_GT || car.bodyStyle == CarBodyStyle.HYPER_PROTO) {
        drawRoundRect(
            color = Color(0xFF06080D),
            topLeft = Offset(left + carW * 0.34f, beltY + h * 0.045f),
            size = Size(carW * 0.145f, h * 0.080f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawLine(
            color = car.stripeColor.copy(alpha = 0.65f),
            start = Offset(left + carW * 0.35f, beltY + h * 0.085f),
            end = Offset(left + carW * 0.47f, beltY + h * 0.085f),
            strokeWidth = 2f
        )
    }

    // Headlight & DRL beam glow
    val headlightPos = Offset(right - carW * 0.055f, beltY + h * 0.068f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                PureWhite.copy(alpha = 0.48f),
                TelemetryCyan.copy(alpha = 0.18f),
                Color.Transparent
            ),
            center = headlightPos,
            radius = h * 0.13f
        ),
        radius = h * 0.13f,
        center = headlightPos
    )
    drawRoundRect(
        color = PureWhite,
        topLeft = Offset(right - carW * 0.09f, beltY + h * 0.055f),
        size = Size(carW * 0.075f, h * 0.030f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Taillight LED + crimson bloom
    val taillightPos = Offset(left + carW * 0.035f, beltY + h * 0.045f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(RacingRedBright.copy(alpha = 0.45f), Color.Transparent),
            center = taillightPos,
            radius = h * 0.09f
        ),
        radius = h * 0.09f,
        center = taillightPos
    )
    drawRoundRect(
        color = RacingRedBright,
        topLeft = Offset(left + carW * 0.010f, beltY + h * 0.032f),
        size = Size(carW * 0.058f, h * 0.030f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Exhaust tip(s)
    drawCircle(
        color = Color(0xFFCBD5E1),
        radius = h * 0.017f,
        center = Offset(left + carW * 0.02f, bodyBottom - h * 0.016f)
    )
    if (car.quadExhaust) {
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = h * 0.015f,
            center = Offset(left + carW * 0.052f, bodyBottom - h * 0.016f)
        )
    }

    // Recessed fender wheel-arch wells + larger detailed wheels
    val wheelRadius = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> h * 0.138f
        else -> h * 0.122f
    }
    val rearWheelCenter = Offset(left + carW * 0.22f, groundY - wheelRadius)
    val frontWheelCenter = Offset(left + carW * 0.78f, groundY - wheelRadius)

    drawWheelArchWell(rearWheelCenter, wheelRadius)
    drawWheelArchWell(frontWheelCenter, wheelRadius)

    drawStudioWheel(rearWheelCenter, wheelRadius, car.stripeColor, car.rimStyle)
    drawStudioWheel(frontWheelCenter, wheelRadius, car.stripeColor, car.rimStyle)
}

private fun DrawScope.drawWheelArchWell(center: Offset, wheelRadius: Float) {
    val archRadius = wheelRadius * 1.18f
    drawCircle(
        color = Color(0xFF04060A),
        radius = archRadius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = archRadius,
        center = center,
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawStudioWheel(
    center: Offset,
    radius: Float,
    caliperColor: Color,
    rimStyle: RimStyle
) {
    // Tire outer rubber + shoulder tread highlight
    drawCircle(color = Color(0xFF07090C), radius = radius, center = center)
    drawCircle(
        color = Color(0xFF2B3445),
        radius = radius * 0.89f,
        center = center,
        style = Stroke(width = 2.4f)
    )

    val rimColor = when (rimStyle) {
        RimStyle.STOCK -> Color(0xFF94A3B8)
        RimStyle.SPORT_FIVE -> Color(0xFFE2E8F0)
        RimStyle.TRACK_MULTI -> CoinGold
        RimStyle.DEEP_DISH -> PureWhite
        RimStyle.AERO_BLADE -> TelemetryCyan
    }

    // Brake disc rotor behind spokes
    drawCircle(color = Color(0xFF1A202C), radius = radius * 0.66f, center = center)
    drawCircle(
        color = Color(0xFF475569),
        radius = radius * 0.50f,
        center = center,
        style = Stroke(width = 4f)
    )

    // Performance brake caliper
    drawCircle(
        color = caliperColor.copy(alpha = 0.92f),
        radius = radius * 0.25f,
        center = Offset(center.x + radius * 0.22f, center.y - radius * 0.06f)
    )

    val spokeCount = when (rimStyle) {
        RimStyle.STOCK -> 5
        RimStyle.SPORT_FIVE -> 5
        RimStyle.TRACK_MULTI -> 9
        RimStyle.DEEP_DISH -> 6
        RimStyle.AERO_BLADE -> 4
    }
    val innerR = radius * 0.17f
    val outerR = radius * 0.64f
    for (i in 0 until spokeCount) {
        val angle = (2.0 * PI * i / spokeCount)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color = rimColor,
            start = Offset(center.x + dx * innerR, center.y + dy * innerR),
            end = Offset(center.x + dx * outerR, center.y + dy * outerR),
            strokeWidth = if (rimStyle == RimStyle.AERO_BLADE) 3.8f else 2.5f
        )
    }

    // Outer alloy lip & center-lock hub
    drawCircle(
        color = rimColor.copy(alpha = if (rimStyle == RimStyle.DEEP_DISH) 0.95f else 0.55f),
        radius = radius * 0.65f,
        center = center,
        style = Stroke(width = if (rimStyle == RimStyle.DEEP_DISH) 3.4f else 1.8f)
    )
    drawCircle(color = Color(0xFFCBD5E1), radius = radius * 0.18f, center = center)
    drawCircle(color = caliperColor, radius = radius * 0.08f, center = center)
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
                    if (map.isNight || showNight) {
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
        val dashColor = if (map.isNight || showNight) TelemetryCyan.copy(alpha = 0.85f) else PureWhite.copy(alpha = 0.80f)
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
        val centerDividerColor = if (map.isNight || showNight) Color(0xFFF59E0B) else Color(0xFFFACC15)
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
                    color = if (map.isNight || showNight) TelemetryCyan else CoinGold,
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
                colors = listOf(Color.Transparent, CarbonPanel.copy(alpha = 0.88f)),
                startY = h * 0.65f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.65f),
            size = Size(w, h * 0.35f)
        )
    }
}
