package com.finis.zenith.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finis.zenith.ChatViewModel
import com.finis.zenith.net.UpdateChecker
import com.finis.zenith.net.UpdateInfo
import com.finis.zenith.ui.theme.AccentCyan
import com.finis.zenith.ui.theme.AccentIndigo
import com.finis.zenith.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.hypot

enum class ZenithTab(val title: String, val icon: ImageVector) {
    CHAT("Чат", Icons.Default.Home),
    PRO("Pro", Icons.Default.Star),
    PRODUCTS("Продукты", Icons.Default.Share),
    ABOUT("Система", Icons.Default.Info),
    SETTINGS("Настройки", Icons.Default.Settings)
}

@Composable
fun ZenithApp(vm: ChatViewModel = viewModel()) {
    var tab by remember { mutableStateOf(ZenithTab.CHAT) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }

    val waveProgress = remember { Animatable(0f) }
    var waveOrigin by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(Unit) { updateInfo = UpdateChecker.check() }

    fun triggerNewChatWave(origin: Offset) {
        scope.launch {
            waveOrigin = origin
            waveProgress.snapTo(0.01f)
            launch {
                waveProgress.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
                waveProgress.snapTo(0f)
            }
            kotlinx.coroutines.delay(220)
            vm.newChat()
            tab = ZenithTab.CHAT
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedObsidianBackground()

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = tab == ZenithTab.CHAT,
            drawerContent = {
                ChatDrawerContent(
                    chats = vm.chats,
                    currentId = vm.currentId,
                    onNewChat = {
                        scope.launch { drawerState.close() }
                        triggerNewChatWave(Offset(140f, 160f))
                    },
                    onSelectChat = { chat ->
                        vm.openChat(chat)
                        tab = ZenithTab.CHAT
                        scope.launch { drawerState.close() }
                    },
                    onDeleteChat = { vm.deleteChat(it) }
                )
            }
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = { GlassBottomBar(current = tab, onSelect = { tab = it }) }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    Crossfade(targetState = tab, label = "screen_crossfade") { screen ->
                        when (screen) {
                            ZenithTab.CHAT -> ChatScreen(
                                vm = vm,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onTriggerNewChat = { triggerNewChatWave(it) },
                                onOpenPro = { tab = ZenithTab.PRO }
                            )
                            ZenithTab.PRO -> ProScreen(vm = vm)
                            ZenithTab.PRODUCTS -> ProductsScreen()
                            ZenithTab.ABOUT -> AboutScreen(vm = vm)
                            ZenithTab.SETTINGS -> SettingsScreen(vm = vm)
                        }
                    }
                }
            }
        }

        val p = waveProgress.value
        if (p > 0f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = if (waveOrigin == Offset.Zero) Offset(size.width * 0.88f, 120f) else waveOrigin
                val maxR = hypot(size.width, size.height) * 1.15f
                val radius = maxR * p
                val alpha = (1f - p).coerceIn(0f, 1f) * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AccentCyan.copy(alpha = alpha), AccentIndigo.copy(alpha = alpha * 0.65f), Color.Transparent),
                        center = center,
                        radius = radius.coerceAtLeast(1f)
                    ),
                    center = center,
                    radius = radius
                )
            }
        }

        updateInfo?.let { UpdateOverlayDialog(info = it, onDismiss = { updateInfo = null }) }
    }
}

@Composable
private fun GlassBottomBar(current: ZenithTab, onSelect: (ZenithTab) -> Unit) {
    GlassSurface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            ZenithTab.values().forEach { item ->
                val selected = item == current
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 0.96f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "tab_${item.name}"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0x286366F1) else Color.Transparent)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(item) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(item.icon, contentDescription = item.title, tint = if (selected) AccentCyan else TextSecondary, modifier = Modifier.size(20.dp))
                    Text(item.title, color = if (selected) Color.White else TextSecondary, fontSize = 10.5.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}
