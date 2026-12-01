package com.example.pearos.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pearos.model.LauncherItem
import com.example.pearos.model.PearWallpapers

fun Modifier.pearTopInsetPadding(): Modifier = this
    .displayCutoutPadding()
    .padding(top = 4.dp)

@Composable
fun PearLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    bodyColor: Color = Color.White,
    leafColor: Color = Color(0xFF6EE7B7)
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Pear silhouette
        val pearPath = Path().apply {
            moveTo(w * 0.50f, h * 0.25f)
            cubicTo(w * 0.36f, h * 0.25f, w * 0.30f, h * 0.36f, w * 0.30f, h * 0.46f)
            cubicTo(w * 0.30f, h * 0.55f, w * 0.22f, h * 0.62f, w * 0.20f, h * 0.72f)
            cubicTo(w * 0.17f, h * 0.85f, w * 0.27f, h * 0.96f, w * 0.42f, h * 0.96f)
            cubicTo(w * 0.46f, h * 0.96f, w * 0.48f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.52f, h * 0.94f, w * 0.54f, h * 0.96f, w * 0.58f, h * 0.96f)
            cubicTo(w * 0.73f, h * 0.96f, w * 0.83f, h * 0.85f, w * 0.80f, h * 0.72f)
            cubicTo(w * 0.78f, h * 0.62f, w * 0.70f, h * 0.55f, w * 0.70f, h * 0.46f)
            cubicTo(w * 0.70f, h * 0.36f, w * 0.64f, h * 0.25f, w * 0.50f, h * 0.25f)
            close()
        }
        drawPath(pearPath, color = bodyColor)

        // Stem
        val stemPath = Path().apply {
            moveTo(w * 0.48f, h * 0.26f)
            lineTo(w * 0.48f, h * 0.14f)
            cubicTo(w * 0.48f, h * 0.11f, w * 0.52f, h * 0.11f, w * 0.52f, h * 0.14f)
            lineTo(w * 0.52f, h * 0.26f)
            close()
        }
        drawPath(stemPath, color = bodyColor)

        // Leaf
        val leafPath = Path().apply {
            moveTo(w * 0.53f, h * 0.19f)
            cubicTo(w * 0.56f, h * 0.09f, w * 0.68f, h * 0.06f, w * 0.74f, h * 0.09f)
            cubicTo(w * 0.72f, h * 0.18f, w * 0.62f, h * 0.21f, w * 0.53f, h * 0.19f)
            close()
        }
        drawPath(leafPath, color = leafColor)
    }
}

@Composable
fun PearWallpaperBackground(
    wallpaperIndex: Int,
    modifier: Modifier = Modifier
) {
    val preset = PearWallpapers.getOrElse(wallpaperIndex) { PearWallpapers.first() }
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = preset.colors)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(size.width * 0.2f, size.height * 0.18f),
                radius = size.width * 0.75f
            ),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.2f, size.height * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.34f),
                radius = size.width * 0.8f
            ),
            radius = size.width * 0.8f,
            center = Offset(size.width * 0.85f, size.height * 0.34f)
        )
    }
}

@Composable
fun PearStatusBar(
    timeText: String,
    batteryPercent: Int,
    isLightContent: Boolean,
    isWifiConnected: Boolean,
    flashlightOn: Boolean,
    notificationCount: Int,
    onClockClick: (() -> Unit)? = null,
    onIslandClick: (() -> Unit)? = null,
    onRightClusterClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isLightContent) Color.White else Color(0xFF1D1D1F)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .height(38.dp)
    ) {
        // Left: Clock (tap for Notifications)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (onClockClick != null) {
                        Modifier
                            .clickable(onClick = onClockClick)
                            .testTag("status_clock_button")
                    } else Modifier
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = contentColor
            )
            if (notificationCount > 0 && onClockClick != null) {
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(Color(0xFF0A84FF), CircleShape)
                )
            }
        }

        // Center: Dynamic Island Pill
        if (onIslandClick != null) {
            Surface(
                onClick = onIslandClick,
                shape = RoundedCornerShape(20.dp),
                color = Color.Black,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(32.dp)
                    .animateContentSize()
                    .testTag("dynamic_island_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    PearLogoEmblem(size = 14.dp)
                    if (flashlightOn) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.FlashlightOn,
                            contentDescription = "Flashlight active",
                            tint = Color(0xFFFFD60A),
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "PearOS",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Right: Signal + Wi-Fi + Battery (tap for Control Center)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (onRightClusterClick != null) {
                        Modifier
                            .clickable(onClick = onRightClusterClick)
                            .testTag("control_center_status_button")
                    } else Modifier
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (isWifiConnected) "Wi-Fi" else "5G",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor
            )
            // Signal bars
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(1.5.dp)
            ) {
                listOf(4.dp, 6.dp, 8.dp, 10.dp).forEachIndexed { idx, barH ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(barH)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                if (idx < 3 || isWifiConnected) contentColor
                                else contentColor.copy(alpha = 0.35f)
                            )
                    )
                }
            }
            // Battery pill
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(12.dp)
                    .border(1.2.dp, contentColor.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                    .padding(2.dp)
            ) {
                val fraction = (batteryPercent / 100f).coerceIn(0.15f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(8.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (batteryPercent <= 20) Color(0xFFFF3B30) else contentColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppSquircleIcon(
    item: LauncherItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 58.dp,
    showLabel: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iconScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("app_icon_${item.key}")
    ) {
        val squircleShape = RoundedCornerShape(16.dp)
        when (item) {
            is LauncherItem.BuiltIn -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(iconSize)
                        .shadow(6.dp, squircleShape, ambientColor = Color.Black.copy(alpha = 0.35f))
                        .clip(squircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    item.app.containerColor,
                                    item.app.containerColor.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(
                            0.8.dp,
                            Color.White.copy(alpha = 0.25f),
                            squircleShape
                        )
                ) {
                    Icon(
                        imageVector = item.app.icon,
                        contentDescription = item.label,
                        tint = item.app.iconTint,
                        modifier = Modifier.size(iconSize * 0.54f)
                    )
                }
            }
            is LauncherItem.AndroidApp -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(iconSize)
                        .shadow(6.dp, squircleShape, ambientColor = Color.Black.copy(alpha = 0.35f))
                        .clip(squircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), squircleShape)
                ) {
                    if (item.app.icon != null) {
                        Image(
                            bitmap = item.app.icon,
                            contentDescription = item.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = item.label.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.20f),
    borderColor: Color = Color.White.copy(alpha = 0.28f),
    cornerRadius: Dp = 22.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}
