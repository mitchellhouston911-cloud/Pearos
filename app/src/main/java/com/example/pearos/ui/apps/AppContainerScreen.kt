package com.example.pearos.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pearos.PearUiState
import com.example.pearos.ui.components.PearStatusBar
import com.example.pearos.ui.components.pearTopInsetPadding
import com.example.ui.theme.PearLightBackground
import com.example.ui.theme.PearLightOnSurface

@Composable
fun PearAppScaffold(
    title: String,
    state: PearUiState,
    onClose: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenNotifications: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler { onClose() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(PearLightBackground)
            .pearTopInsetPadding()
            .navigationBarsPadding()
    ) {
        PearStatusBar(
            timeText = state.currentTimeText,
            batteryPercent = state.batteryPercent,
            isLightContent = false,
            isWifiConnected = state.isWifiConnected,
            flashlightOn = state.flashlightOn,
            notificationCount = state.persisted.notifications.size,
            onClockClick = onOpenNotifications,
            onIslandClick = onOpenControlCenter,
            onRightClusterClick = onOpenControlCenter
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Surface(
                onClick = onClose,
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFE5E5EA),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("app_back_home_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBackIos,
                        contentDescription = "Back to Home",
                        tint = PearLightOnSurface,
                        modifier = Modifier.height(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.labelLarge,
                        color = PearLightOnSurface
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PearLightOnSurface
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            content()
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(PearLightOnSurface.copy(alpha = 0.85f))
                )
            }
        }
    }
}
