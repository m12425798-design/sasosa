package com.aurora.tv.ui

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurora.tv.data.AppInfo
import com.aurora.tv.data.HomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class HeroInfo(
    val title: String,
    val subtitle: String,
    val hint: String?,
    val accent: Color,
    val icon: ImageBitmap? = null,
    val banner: ImageBitmap? = null,
    val glyph: String? = null,
)

private val WelcomeHero = HeroInfo(
    title = "AURORA TV",
    subtitle = "Оберіть програму та натисніть OK",
    hint = null,
    accent = Color(0xFF1E7F8C),
    glyph = "✦",
)

private data class SettingItem(
    val title: String,
    val subtitle: String,
    val glyph: String,
    val color: Color,
    val action: String,
)

private val SettingItems = listOf(
    SettingItem("Мережа", "Wi-Fi та Ethernet", "📶", Color(0xFF1F6FEB), Settings.ACTION_WIFI_SETTINGS),
    SettingItem("Bluetooth", "Пульт, навушники, геймпади", "🔵", Color(0xFF3B5BDB), Settings.ACTION_BLUETOOTH_SETTINGS),
    SettingItem("Дисплей", "Роздільність і зображення", "🖥", Color(0xFF7B4DFF), Settings.ACTION_DISPLAY_SETTINGS),
    SettingItem("Звук", "Вихід і гучність", "🔊", Color(0xFFD6336C), Settings.ACTION_SOUND_SETTINGS),
    SettingItem("Головний екран", "Вибір лаунчера за замовчуванням", "🏠", Color(0xFF12A594), Settings.ACTION_HOME_SETTINGS),
    SettingItem("Система", "Усі налаштування Android", "⚙", Color(0xFF495057), Settings.ACTION_SETTINGS),
)

private val RowPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp)

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    homeSignal: Int,
    onLaunch: (AppInfo) -> Unit,
    onSystem: (String) -> Unit,
) {
    val apps by vm.apps.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val wallpaperIndex by vm.wallpaperIndex.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()
    val appsRowState = rememberLazyListState()
    val appFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    var hero by remember { mutableStateOf(WelcomeHero) }
    val hasApps = apps.isNotEmpty()

    suspend fun focusHome() {
        listState.scrollToItem(0)
        appsRowState.scrollToItem(0)
        delay(120)
        runCatching { (if (hasApps) appFocus else settingsFocus).requestFocus() }
    }

    // Стартовий фокус і повернення на початок за натискання Home.
    LaunchedEffect(homeSignal, hasApps) { focusHome() }

    // Лаунчер не закривається кнопкою Back: вона повертає на початок.
    BackHandler { scope.launch { focusHome() } }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Crossfade(
            targetState = Wallpapers.all[wallpaperIndex],
            animationSpec = tween(700),
            label = "wallpaper",
        ) { WallpaperBackground(it, Modifier.fillMaxSize()) }

        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x88000000))))
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 92.dp, bottom = 56.dp),
        ) {
            item { HeroBanner(hero) }

            item {
                Section("Мої програми") {
                    if (!hasApps) {
                        AText(
                            if (loaded) "Застосунків не знайдено" else "Завантаження…",
                            18.sp,
                            Modifier.padding(horizontal = 48.dp, vertical = 40.dp),
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    } else {
                        LazyRow(
                            state = appsRowState,
                            contentPadding = RowPadding,
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
                                FocusCard(
                                    title = app.label,
                                    focusRequester = if (index == 0) appFocus else null,
                                    onFocused = {
                                        hero = HeroInfo(
                                            title = app.label,
                                            subtitle = app.packageName,
                                            hint = "Натисніть OK, щоб відкрити",
                                            accent = app.accent,
                                            icon = app.icon,
                                            banner = app.banner,
                                        )
                                    },
                                    onClick = { onLaunch(app) },
                                ) { AppCardContent(app) }
                            }
                        }
                    }
                }
            }

            item {
                Section("Налаштування") {
                    LazyRow(
                        contentPadding = RowPadding,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        itemsIndexed(SettingItems) { index, item ->
                            FocusCard(
                                title = item.title,
                                focusRequester = if (index == 0) settingsFocus else null,
                                onFocused = {
                                    hero = HeroInfo(
                                        title = item.title,
                                        subtitle = item.subtitle,
                                        hint = "Натисніть OK, щоб відкрити",
                                        accent = item.color,
                                        glyph = item.glyph,
                                    )
                                },
                                onClick = { onSystem(item.action) },
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(item.color, Color(0xFF10131A))))
                                )
                                AText(item.glyph, 44.sp, Modifier.align(Alignment.Center))
                            }
                        }
                    }

                    AText(
                        "Шпалери",
                        18.sp,
                        Modifier.padding(start = 48.dp, top = 8.dp),
                        weight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                    LazyRow(
                        contentPadding = RowPadding,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        itemsIndexed(Wallpapers.all) { index, wp ->
                            FocusCard(
                                title = wp.name,
                                onFocused = {
                                    hero = HeroInfo(
                                        title = "Шпалери: ${wp.name}",
                                        subtitle = if (index == wallpaperIndex) "Зараз встановлено" else "Попередній вибір ще не застосовано",
                                        hint = "Натисніть OK, щоб встановити",
                                        accent = wp.glowA.copy(alpha = 1f),
                                        glyph = "🖼",
                                    )
                                },
                                onClick = { vm.setWallpaper(index) },
                            ) {
                                WallpaperBackground(wp, Modifier.fillMaxSize())
                                if (index == wallpaperIndex) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    ) {
                                        AText("✓", 16.sp, Modifier.align(Alignment.Center), FontWeight.Bold, Color.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TopBar(Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        AText(
            title,
            24.sp,
            Modifier.padding(start = 48.dp),
            weight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun AppCardContent(app: AppInfo) {
    Box(Modifier.fillMaxSize()) {
        if (app.banner != null) {
            Image(
                bitmap = app.banner,
                contentDescription = app.label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(app.accent, Color(0xFF10131A))))
            )
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.align(Alignment.Center).size(72.dp),
            )
        }
    }
}

@Composable
private fun HeroBanner(info: HeroInfo) {
    val accent by animateColorAsState(info.accent, tween(500), label = "heroAccent")
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 48.dp)
            .height(220.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.75f), Color(0xCC0B0D12))))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
    ) {
        Crossfade(targetState = info, animationSpec = tween(300), label = "heroContent") { h ->
            Row(
                Modifier.fillMaxSize().padding(horizontal = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    AText(h.title, 40.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AText(h.subtitle, 18.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 2)
                    if (h.hint != null) {
                        Spacer(Modifier.height(18.dp))
                        Pill(h.hint)
                    }
                }
                Spacer(Modifier.width(24.dp))
                when {
                    h.banner != null -> Image(
                        bitmap = h.banner,
                        contentDescription = null,
                        modifier = Modifier
                            .height(150.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    h.icon != null -> Image(
                        bitmap = h.icon,
                        contentDescription = null,
                        modifier = Modifier.size(112.dp),
                    )
                    h.glyph != null -> AText(h.glyph, 72.sp, align = TextAlign.Center)
                }
            }
        }
    }
}
