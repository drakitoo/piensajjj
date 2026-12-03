package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalVitalColors

object AppRoutes {
    const val INICIO = "inicio"
    const val PRUEBA = "prueba"
    const val PROGRESO = "progreso"
}

@Composable
fun BrandHeartPulseLogo(modifier: Modifier = Modifier) {
    val vital = LocalVitalColors.current
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(vital.heroStart, vital.heroEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val w = size.width
            val h = size.height
            val heartPath = Path().apply {
                moveTo(w * 0.50f, h * 0.84f)
                lineTo(w * 0.18f, h * 0.53f)
                cubicTo(w * 0.05f, h * 0.40f, w * 0.10f, h * 0.17f, w * 0.30f, h * 0.17f)
                cubicTo(w * 0.40f, h * 0.17f, w * 0.47f, h * 0.23f, w * 0.50f, h * 0.29f)
                cubicTo(w * 0.53f, h * 0.23f, w * 0.60f, h * 0.17f, w * 0.70f, h * 0.17f)
                cubicTo(w * 0.90f, h * 0.17f, w * 0.95f, h * 0.40f, w * 0.82f, h * 0.53f)
                close()
            }
            drawPath(
                path = heartPath,
                color = Color.White,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val pulsePath = Path().apply {
                moveTo(w * 0.26f, h * 0.50f)
                lineTo(w * 0.36f, h * 0.50f)
                lineTo(w * 0.43f, h * 0.37f)
                lineTo(w * 0.53f, h * 0.63f)
                lineTo(w * 0.61f, h * 0.50f)
                lineTo(w * 0.74f, h * 0.50f)
            }
            drawPath(
                path = pulsePath,
                color = Color.White,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun EspStatusPill(
    connected: Boolean,
    compact: Boolean = false,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val vital = LocalVitalColors.current
    val dotColor by animateColorAsState(
        targetValue = if (connected) vital.emeraldAccent else MaterialTheme.colorScheme.error,
        label = "espDotColor"
    )
    val labelText = when {
        compact && connected -> stringResource(R.string.esp_connected_short)
        compact && !connected -> stringResource(R.string.esp_disconnected_short)
        connected -> stringResource(R.string.esp_connected_full)
        else -> stringResource(R.string.esp_disconnected_full)
    }
    val cdText = stringResource(R.string.esp_toggle_cd)

    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = vital.cardElevated,
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .testTag("esp_status_toggle")
            .semantics { contentDescription = cdText }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HeroReactionIllustration(modifier: Modifier = Modifier) {
    val vital = LocalVitalColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "heroPulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroRingScale"
    )

    Canvas(modifier = modifier.size(96.dp)) {
        val sx = size.width / 110f
        val sy = size.height / 110f

        // Soft backdrop circle
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = 50f * sx,
            center = Offset(55f * sx, 55f * sy)
        )

        // Luminous green target button + pulsing halo
        drawCircle(
            color = vital.emeraldAccent.copy(alpha = 0.45f),
            radius = 14f * sx * ringScale,
            center = Offset(88f * sx, 28f * sy),
            style = Stroke(width = 2f * sx)
        )
        drawCircle(
            color = vital.emeraldAccent.copy(alpha = 0.95f),
            radius = 10f * sx,
            center = Offset(88f * sx, 28f * sy)
        )

        // Accent secondary dot
        drawCircle(
            color = vital.heroSubtitle.copy(alpha = 0.85f),
            radius = 7f * sx,
            center = Offset(24f * sx, 40f * sy)
        )

        // Head
        drawCircle(
            color = Color(0xFFF8FAFC),
            radius = 14f * sx,
            center = Offset(52f * sx, 37f * sy)
        )

        // Silver hair crown
        val hairPath = Path().apply {
            moveTo(38f * sx, 35f * sy)
            cubicTo(40f * sx, 26f * sy, 50f * sx, 22f * sy, 59f * sx, 25f * sy)
            cubicTo(64f * sx, 27f * sy, 67f * sx, 31f * sy, 66f * sx, 36f * sy)
            cubicTo(62f * sx, 33f * sy, 56f * sx, 32f * sy, 51f * sx, 33f * sy)
            cubicTo(46f * sx, 34f * sy, 42f * sx, 35f * sy, 38f * sx, 35f * sy)
            close()
        }
        drawPath(hairPath, color = Color(0xFFCBD5E1))

        // Shoulders
        val torsoPath = Path().apply {
            moveTo(31f * sx, 84f * sy)
            cubicTo(31f * sx, 70f * sy, 40f * sx, 60f * sy, 52f * sx, 60f * sy)
            lineTo(58f * sx, 60f * sy)
            cubicTo(70f * sx, 60f * sy, 78f * sx, 68f * sy, 82f * sx, 78f * sy)
            lineTo(31f * sx, 84f * sy)
            close()
        }
        drawPath(torsoPath, color = Color(0xFFE2E8F0))

        // Reaching arm & hand
        drawLine(
            color = Color(0xFFF8FAFC),
            start = Offset(58f * sx, 63f * sy),
            end = Offset(80f * sx, 39f * sy),
            strokeWidth = 7f * sx,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFF8FAFC),
            radius = 4.5f * sx,
            center = Offset(82f * sx, 37f * sy)
        )
    }
}

@Composable
fun Esp32ModuleIllustration(
    connected: Boolean,
    modifier: Modifier = Modifier
) {
    val vital = LocalVitalColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "espLeds")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ledGlow"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(width = 92.dp, height = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(width = 80.dp, height = 64.dp)) {
            val sx = size.width / 96f
            val sy = size.height / 76f

            // Board body
            drawRoundRect(
                color = vital.deepNavy,
                topLeft = Offset(8f * sx, 10f * sy),
                size = Size(80f * sx, 56f * sy),
                cornerRadius = CornerRadius(12f * sx, 12f * sy)
            )
            // Microcontroller chip
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(16f * sx, 18f * sy),
                size = Size(22f * sx, 14f * sy),
                cornerRadius = CornerRadius(3f * sx, 3f * sy)
            )
            // 4 LED tactile buttons
            val alpha = if (connected) glowAlpha else 0.35f
            drawCircle(
                color = vital.emeraldAccent.copy(alpha = alpha),
                radius = 8f * sx,
                center = Offset(58f * sx, 28f * sy)
            )
            drawCircle(
                color = primaryColor.copy(alpha = alpha),
                radius = 8f * sx,
                center = Offset(76f * sx, 28f * sy)
            )
            drawCircle(
                color = vital.amberLed.copy(alpha = alpha),
                radius = 8f * sx,
                center = Offset(58f * sx, 48f * sy)
            )
            drawCircle(
                color = vital.coralLed.copy(alpha = alpha),
                radius = 8f * sx,
                center = Offset(76f * sx, 48f * sy)
            )
        }
    }
}

@Composable
fun SparklineChart(
    values: List<Int>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val emerald = LocalVitalColors.current.emeraldAccent
    val cardColor = LocalVitalColors.current.cardElevated

    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = (values.minOrNull() ?: 500) - 30
        val maxVal = (values.maxOrNull() ?: 900) + 30
        val range = (maxVal - minVal).coerceAtLeast(1)

        val padX = 6.dp.toPx()
        val padY = 8.dp.toPx()
        val usableW = size.width - padX * 2f
        val usableH = size.height - padY * 2f

        // Lower reaction ms = better performance -> plotted downward like Stitch sparkline or visually trending cleanly
        // In Stitch Inicio.html, sparkline drops from top-left to bottom-right showing ms reduction!
        val points = values.mapIndexed { index, v ->
            val x = padX + (usableW * index / (values.size - 1).toFloat())
            val norm = (v - minVal).toFloat() / range.toFloat() // higher ms -> higher y (top) or inverted?
            // High ms (850) near top (small y), low ms (600) near bottom (large y), matching Stitch!
            val y = padY + (1f - norm) * usableH
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primary.copy(alpha = 0.22f), primary.copy(alpha = 0f))
            )
        )
        drawPath(
            path = strokePath,
            color = primary,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val endPt = points.last()
        drawCircle(color = cardColor, radius = 6.dp.toPx(), center = endPt)
        drawCircle(color = emerald, radius = 4.dp.toPx(), center = endPt)
    }
}

@Composable
fun CircularAccuracyRing(
    percentage: Int,
    ringSize: Dp,
    strokeWidth: Dp,
    centerContent: @Composable () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val vital = LocalVitalColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = (percentage.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "accuracyRing"
    )

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = vital.trackGray,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = vital.emeraldAccent,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        centerContent()
    }
}

@Composable
fun FloatingBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val vital = LocalVitalColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = vital.cardElevated.copy(alpha = 0.96f),
            shadowElevation = 10.dp,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = stringResource(R.string.nav_home),
                    selected = currentRoute == AppRoutes.INICIO,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onNavigate(AppRoutes.INICIO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_inicio")
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_test),
                    selected = currentRoute == AppRoutes.PRUEBA,
                    selectedIcon = Icons.Rounded.Bolt,
                    unselectedIcon = Icons.Outlined.Bolt,
                    onClick = { onNavigate(AppRoutes.PRUEBA) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_prueba")
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_progress),
                    selected = currentRoute == AppRoutes.PROGRESO,
                    selectedIcon = Icons.Rounded.BarChart,
                    unselectedIcon = Icons.Outlined.BarChart,
                    onClick = { onNavigate(AppRoutes.PROGRESO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_progreso")
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "navBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "navFg"
    )

    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AdaptiveNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = LocalVitalColors.current.cardElevated
    ) {
        NavigationRailItem(
            selected = currentRoute == AppRoutes.INICIO,
            onClick = { onNavigate(AppRoutes.INICIO) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == AppRoutes.INICIO) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_home)
                )
            },
            label = { Text(stringResource(R.string.nav_home)) }
        )
        NavigationRailItem(
            selected = currentRoute == AppRoutes.PRUEBA,
            onClick = { onNavigate(AppRoutes.PRUEBA) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == AppRoutes.PRUEBA) Icons.Rounded.Bolt else Icons.Outlined.Bolt,
                    contentDescription = stringResource(R.string.nav_test)
                )
            },
            label = { Text(stringResource(R.string.nav_test)) }
        )
        NavigationRailItem(
            selected = currentRoute == AppRoutes.PROGRESO,
            onClick = { onNavigate(AppRoutes.PROGRESO) },
            icon = {
                Icon(
                    imageVector = if (currentRoute == AppRoutes.PROGRESO) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                    contentDescription = stringResource(R.string.nav_progress)
                )
            },
            label = { Text(stringResource(R.string.nav_progress)) }
        )
    }
}
