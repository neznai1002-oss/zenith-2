package com.finis.zenith.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finis.zenith.AppConfig
import com.finis.zenith.BuildConfig
import com.finis.zenith.ChatViewModel
import com.finis.zenith.data.AssistantMode
import com.finis.zenith.data.Chat
import com.finis.zenith.data.Message
import com.finis.zenith.ui.theme.AccentCyan
import com.finis.zenith.ui.theme.AccentGradient
import com.finis.zenith.ui.theme.AccentIndigo
import com.finis.zenith.ui.theme.CardBorder
import com.finis.zenith.ui.theme.CardSurface
import com.finis.zenith.ui.theme.ErrorRed
import com.finis.zenith.ui.theme.TextPrimary
import com.finis.zenith.ui.theme.TextSecondary
import com.finis.zenith.ui.theme.UserBubbleGradient

@Composable
fun ChatDrawerContent(
    chats: List<Chat>,
    currentId: String?,
    onNewChat: () -> Unit,
    onSelectChat: (Chat) -> Unit,
    onDeleteChat: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(chats, search) {
        if (search.isBlank()) chats
        else chats.filter { it.title.contains(search, ignoreCase = true) }
    }

    GlassSurface(
        shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Zenith AI", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("v${BuildConfig.VERSION_NAME}", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(14.dp))
            GradientButton(text = "+ Новый чат", onClick = onNewChat, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A0E17))
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (search.isEmpty()) Text("Поиск чатов...", color = TextSecondary, fontSize = 13.sp)
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(AccentCyan),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(
                        text = if (chats.isEmpty()) "История чатов пуста" else "Ничего не найдено",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.id }) { chat ->
                        val active = chat.id == currentId
                        val shape = RoundedCornerShape(13.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(if (active) Color(0x336366F1) else Color(0x14FFFFFF))
                                .border(1.dp, if (active) AccentIndigo else Color.Transparent, shape)
                                .clickable { onSelectChat(chat) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(chat.mode.emoji, fontSize = 15.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = chat.title,
                                color = if (active) Color.White else TextPrimary,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDeleteChat(chat.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    vm: ChatViewModel,
    onOpenDrawer: () -> Unit,
    onTriggerNewChat: (Offset) -> Unit,
    onOpenPro: () -> Unit
) {
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var modeMenuOpen by remember { mutableStateOf(false) }
    var newChatCenter by remember { mutableStateOf(Offset.Zero) }

    val lastContentLen = vm.messages.lastOrNull()?.content?.length ?: 0
    LaunchedEffect(vm.messages.size, lastContentLen) {
        if (vm.messages.isNotEmpty()) listState.scrollToItem(vm.messages.size)
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Меню", tint = TextPrimary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text("Zenith AI", color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x1AFFFFFF))
                            .clickable { modeMenuOpen = true }
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text("${vm.mode.emoji} ${vm.mode.title}", color = TextSecondary, fontSize = 12.sp)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = modeMenuOpen,
                        onDismissRequest = { modeMenuOpen = false },
                        modifier = Modifier.background(Color(0xFF141A29))
                    ) {
                        AssistantMode.values().forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.emoji} ${item.title}", color = if (item == vm.mode) AccentCyan else TextPrimary) },
                                onClick = {
                                    vm.changeMode(item)
                                    modeMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = { onTriggerNewChat(newChatCenter) },
                modifier = Modifier.onGloballyPositioned { newChatCenter = it.boundsInRoot().center }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Новый чат", tint = AccentCyan)
            }
        }

        if (vm.messages.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✦", color = AccentCyan, fontSize = 38.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Чем помочь сегодня?", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (vm.isPro) "Статус: ${vm.proStatus}"
                        else "Осталось бесплатных запросов сегодня: ${vm.remaining} из ${AppConfig.FREE_DAILY_LIMIT}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(vm.messages, key = { it.id }) { msg -> MessageBubble(message = msg) }
                item(key = "bottom_anchor") { Spacer(Modifier.height(4.dp)) }
            }
        }

        vm.error?.let { errText ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x33EF4444))
                    .border(1.dp, ErrorRed.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text(errText, color = Color(0xFFFECACA), fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                if (vm.limitReached) {
                    Spacer(Modifier.width(8.dp))
                    Text("Pro →", color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.clickable { onOpenPro() })
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CardSurface.copy(alpha = 0.92f))
                .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                if (input.isEmpty()) Text("Напишите запрос...", color = TextSecondary, fontSize = 14.5.sp)
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(color = TextPrimary, fontSize = 14.5.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(AccentCyan),
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .springPress {
                        if (vm.isGenerating) vm.stop()
                        else if (vm.send(input)) input = ""
                    }
                    .clip(CircleShape)
                    .then(if (vm.isGenerating) Modifier.background(ErrorRed) else Modifier.background(AccentGradient))
            ) {
                Icon(
                    imageVector = if (vm.isGenerating) Icons.Default.Close else Icons.AutoMirrored.Filled.Send,
                    contentDescription = if (vm.isGenerating) "Стоп" else "Отправить",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val enter = remember(message.id) { Animatable(0f) }
    LaunchedEffect(message.id) {
        enter.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    val isUser = message.role == "user"
    Row(
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val v = enter.value.coerceIn(0f, 1.04f)
                alpha = v.coerceIn(0f, 1f)
                translationY = (1f - v) * 18f
            }
    ) {
        if (isUser) {
            val shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
            Box(modifier = Modifier.widthIn(max = 310.dp).clip(shape).background(UserBubbleGradient).padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(message.content, color = Color.White, fontSize = 14.5.sp, lineHeight = 20.sp)
            }
        } else {
            val shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CardSurface.copy(alpha = 0.88f))
                    .border(1.dp, CardBorder, shape)
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                if (message.content.isEmpty()) TypingDots() else MarkdownText(markdown = message.content)
            }
        }
    }
}
