package com.example.pearos.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.pearos.PearUiState
import com.example.pearos.model.LauncherItem
import com.example.pearos.model.PearBuiltInApp
import com.example.pearos.ui.components.AppSquircleIcon
import com.example.pearos.ui.components.GlassCard
import com.example.pearos.ui.components.PearStatusBar
import com.example.pearos.ui.components.PearWallpaperBackground
import com.example.pearos.ui.components.pearTopInsetPadding
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.launch

@Composable
fun HomeLauncherScreen(
    state: PearUiState,
    onSpotlightChange: (String) -> Unit,
    onOpenItem: (LauncherItem) -> Unit,
    onLongPressItem: (LauncherItem) -> Unit,
    onOpenClockWidget: () -> Unit,
    onOpenWeatherWidget: () -> Unit,
    onToggleControlCenter: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleAppSwitcher: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onDismissBanner: () -> Unit
) {
    val builtInItems = remember(state.homeBuiltInApps) {
        state.homeBuiltInApps.map { LauncherItem.BuiltIn(it) }
    }
    val androidItems = remember(state.visibleInstalledApps) {
        state.visibleInstalledApps.map { LauncherItem.AndroidApp(it) }
    }

    val androidChunks = remember(androidItems) {
        if (androidItems.isEmpty()) emptyList() else androidItems.chunked(16)
    }
    val builtInChunks = remember(builtInItems) {
        if (builtInItems.size <= 12) listOf(builtInItems)
        else listOf(builtInItems.take(12)) + builtInItems.drop(12).chunked(16)
    }
    // Pages: [BuiltIn page(s)] + [Android app pages] + [App Library page]
    val totalPages = builtInChunks.size + androidChunks.size + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.homePageResetTrigger) {
        if (state.homePageResetTrigger > 0 && pagerState.currentPage != 0) {
            pagerState.animateScrollToPage(0)
        }
    }

    // As a home launcher, back press closes search or navigates back to page 0 instead of exiting
    BackHandler(enabled = true) {
        when {
            state.spotlightQuery.isNotEmpty() -> onSpotlightChange("")
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val searchResults = remember(state.spotlightQuery, state.allSearchableItems) {
        val q = state.spotlightQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else state.allSearchableItems.filter { it.label.lowercase().contains(q) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PearWallpaperBackground(wallpaperIndex = state.persisted.wallpaperIndex)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .pearTopInsetPadding()
                .navigationBarsPadding()
        ) {
            PearStatusBar(
                timeText = state.currentTimeText,
                batteryPercent = state.batteryPercent,
                isLightContent = true,
                isWifiConnected = state.isWifiConnected,
                flashlightOn = state.flashlightOn,
                notificationCount = state.persisted.notifications.size,
                onClockClick = onToggleNotifications,
                onIslandClick = onToggleControlCenter,
                onRightClusterClick = onToggleControlCenter
            )

            Text(
                text = state.currentDateText.ifEmpty { "PearOS Launcher" },
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.92f)
            )

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
            ) {
                // Default Home Launcher Banner (shown until set as default or dismissed)
                if (!state.isDefaultHome && !state.persisted.bannerDismissed && state.spotlightQuery.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.34f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(onClick = onOpenDefaultHomeSettings)
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.set_default_launcher),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissBanner,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss default home prompt",
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                // Spotlight Search Bar
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.86f),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(44.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF515154),
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.spotlightQuery.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.search_apps_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF6E6E73)
                                )
                            }
                            BasicTextField(
                                value = state.spotlightQuery,
                                onValueChange = onSpotlightChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1D1D1F)),
                                cursorBrush = SolidColor(Color(0xFF0071E3)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spotlight_search_input")
                            )
                        }
                        if (state.spotlightQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSpotlightChange("") },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = Color(0xFF515154),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (state.spotlightQuery.isNotBlank()) {
                    // Live Spotlight Search Results
                    Spacer(Modifier.height(10.dp))
                    if (searchResults.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            GlassCard(containerColor = Color.Black.copy(alpha = 0.35f)) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "No apps matching \"${state.spotlightQuery}\"",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(searchResults, key = { "search_${it.key}" }) { item ->
                                AppSquircleIcon(
                                    item = item,
                                    onClick = { onOpenItem(item) },
                                    onLongClick = { onLongPressItem(item) }
                                )
                            }
                        }
                    }
                } else {
                    // Widgets Row (shown on Page 0)
                    if (pagerState.currentPage == 0) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            GlassCard(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(onClick = onOpenClockWidget)
                                    .testTag("widget_clock")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Clock",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = state.currentTimeText,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = state.persisted.selectedRegion,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF0A84FF), Color(0xFF30B0FF))
                                        )
                                    )
                                    .clickable(onClick = onOpenWeatherWidget)
                                    .testTag("widget_weather")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Weather",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.WbSunny,
                                            contentDescription = "Sunny",
                                            tint = Color(0xFFFFD60A),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "72°",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Sunny • H:75° L:62°",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }

                    // Horizontal Paged Home Grid + Installed Apps + App Library
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { page ->
                        when {
                            page < builtInChunks.size -> {
                                val pageItems = builtInChunks[page]
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(pageItems, key = { it.key }) { item ->
                                        AppSquircleIcon(
                                            item = item,
                                            onClick = { onOpenItem(item) },
                                            onLongClick = { onLongPressItem(item) }
                                        )
                                    }
                                }
                            }
                            page < builtInChunks.size + androidChunks.size -> {
                                val androidPageIdx = page - builtInChunks.size
                                val pageItems = androidChunks[androidPageIdx]
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = "Android Apps",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.88f),
                                        modifier = Modifier.padding(start = 18.dp, top = 10.dp, bottom = 2.dp)
                                    )
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(4),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(pageItems, key = { it.key }) { item ->
                                            AppSquircleIcon(
                                                item = item,
                                                onClick = { onOpenItem(item) },
                                                onLongClick = { onLongPressItem(item) }
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                AppLibraryPage(
                                    builtInItems = builtInItems,
                                    androidItems = androidItems,
                                    onOpenItem = onOpenItem,
                                    onLongPressItem = onLongPressItem
                                )
                            }
                        }
                    }
                }

                // Page Indicator Dots
                if (state.spotlightQuery.isEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        repeat(totalPages) { idx ->
                            val selected = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (selected) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Color.White else Color.White.copy(alpha = 0.40f)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                    }
                            )
                        }
                    }
                }

                // Glass Dock
                GlassCard(
                    containerColor = Color.White.copy(alpha = 0.28f),
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        state.dockItems.forEach { item ->
                            AppSquircleIcon(
                                item = item,
                                onClick = { onOpenItem(item) },
                                onLongClick = { onLongPressItem(item) },
                                iconSize = 54.dp,
                                showLabel = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Home Bar + Switcher trigger
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 6.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = { onToggleAppSwitcher() },
                                    onTap = {
                                        if (pagerState.currentPage != 0) {
                                            scope.launch { pagerState.animateScrollToPage(0) }
                                        }
                                    }
                                )
                            }
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                            .testTag("home_bar_pill")
                    ) {
                        Box(
                            modifier = Modifier
                                .width(134.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.White.copy(alpha = 0.92f))
                        )
                    }
                    Surface(
                        onClick = onToggleAppSwitcher,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("app_switcher_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = "Open App Switcher",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLibraryPage(
    builtInItems: List<LauncherItem.BuiltIn>,
    androidItems: List<LauncherItem.AndroidApp>,
    onOpenItem: (LauncherItem) -> Unit,
    onLongPressItem: (LauncherItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "App Library",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
        }

        if (androidItems.isNotEmpty()) {
            item {
                Text(
                    text = "Installed Android Apps (${androidItems.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(androidItems, key = { "lib_${it.key}" }) { item ->
                GlassCard(
                    containerColor = Color.Black.copy(alpha = 0.28f),
                    cornerRadius = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenItem(item) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        if (item.app.icon != null) {
                            Image(
                                bitmap = item.app.icon,
                                contentDescription = item.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(item.label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Options",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF64D2FF),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onLongPressItem(item) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "PearOS Built-in Apps (${builtInItems.size})",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        items(builtInItems, key = { "lib_${it.key}" }) { item ->
            GlassCard(
                containerColor = Color.Black.copy(alpha = 0.28f),
                cornerRadius = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenItem(item) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(item.app.containerColor)
                    ) {
                        Icon(
                            imageVector = item.app.icon,
                            contentDescription = item.label,
                            tint = item.app.iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Pin",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF64D2FF),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLongPressItem(item) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
