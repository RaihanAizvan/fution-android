package com.example.fution.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fution.ui.theme.FutionTheme
import kotlin.math.roundToInt

@Composable
fun FutionPrimaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FutionTheme.colors.appText)
            .clickable { onClick() }
            .padding(horizontal = 32.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            color = FutionTheme.colors.appBg,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        if (icon != null) {
            Spacer(modifier = Modifier.width(12.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = FutionTheme.colors.appBg,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun FutionSecondaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FutionTheme.colors.panelBg.copy(alpha = 0.6f))
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 32.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = FutionTheme.colors.appMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = text,
            color = FutionTheme.colors.appText,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
fun PulseDot(
    modifier: Modifier = Modifier,
    color: Color = FutionTheme.colors.ctaBg
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .size(8.dp)
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun GlowBackground(
    modifier: Modifier = Modifier
) {
    val colors = FutionTheme.colors
    Box(
        modifier = modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.heroGlow, Color.Transparent),
                    radius = size.width / 1.5f
                ),
                radius = size.width / 1.5f,
                center = androidx.compose.ui.geometry.Offset(0f, 0f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.heroGlowSecondary, Color.Transparent),
                    radius = size.width / 1.8f
                ),
                radius = size.width / 1.8f,
                center = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f)
            )
        }
    )
}

@Composable
fun FutionPullRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val thresholdPx = with(density) { 82.dp.toPx() }
    val maxPullPx = with(density) { 128.dp.toPx() }
    val restingRefreshOffset = with(density) { 54.dp.toPx() }
    var pullPx by remember { mutableFloatStateOf(0f) }
    var refreshArmed by remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshing) {
        if (!isRefreshing) {
            pullPx = 0f
            refreshArmed = false
        }
    }

    val contentOffset by animateFloatAsState(
        targetValue = if (isRefreshing) restingRefreshOffset else pullPx,
        animationSpec = tween(
            durationMillis = 210,
            easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
        ),
        label = "pull_refresh_offset"
    )

    val nestedScrollConnection = remember(enabled, isRefreshing, thresholdPx, maxPullPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (
                    !enabled ||
                    source != NestedScrollSource.UserInput ||
                    available.y >= 0f ||
                    pullPx <= 0f
                ) {
                    return Offset.Zero
                }

                val nextPull = (pullPx + available.y).coerceAtLeast(0f)
                val consumed = pullPx - nextPull
                pullPx = nextPull
                return Offset(0f, -consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (
                    !enabled ||
                    isRefreshing ||
                    source != NestedScrollSource.UserInput ||
                    available.y <= 0f
                ) {
                    return Offset.Zero
                }

                pullPx = (pullPx + available.y * 0.52f).coerceAtMost(maxPullPx)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!enabled || isRefreshing) {
                    return Velocity.Zero
                }

                if (pullPx >= thresholdPx && !refreshArmed) {
                    refreshArmed = true
                    onRefresh()
                } else {
                    pullPx = 0f
                }

                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier.nestedScroll(nestedScrollConnection)
    ) {
        if (contentOffset > 1f || isRefreshing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FutionTheme.colors.panelBg)
                    .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = FutionTheme.colors.ctaBg,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Box(
            modifier = Modifier.offset {
                IntOffset(0, contentOffset.roundToInt())
            }
        ) {
            content()
        }
    }
}
