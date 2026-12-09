package com.finis.zenith.ui

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finis.zenith.AppConfig
import com.finis.zenith.BuildConfig
import com.finis.zenith.ChatViewModel
import com.finis.zenith.data.AssistantMode
import com.finis.zenith.net.UpdateInfo
import com.finis.zenith.pro.PromoResult
import com.finis.zenith.ui.theme.AccentCyan
import com.finis.zenith.ui.theme.AccentIndigo
import com.finis.zenith.ui.theme.CardBorder
import com.finis.zenith.ui.theme.ErrorRed
import com.finis.zenith.ui.theme.SuccessGreen
import com.finis.zenith.ui.theme.TextPrimary
import com.finis.zenith.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ProScreen(vm: ChatViewModel) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var promoInput by remember { mutableStateOf("") }
    var promoResult by remember { mutableStateOf<PromoResult?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Zenith Pro", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        GlassCard(delayMs = 30) {
            Text("Текущий статус", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text(vm.proStatus, color = if (vm.isPro) SuccessGreen else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            if (!vm.isPro) {
                Spacer(Modifier.height(4.dp))
                Text("Бесплатных сообщений сегодня: ${vm.remaining} / ${AppConfig.FREE_DAILY_LIMIT}", color = TextSecondary, fontSize = 13.sp)
            }
        }

        GlassCard(
            delayMs = 70,
            onClick = {
                clipboard.setText(AnnotatedString(vm.pro.userId))
                Toast.makeText(context, "ID скопирован: ${vm.pro.userId}", Toast.LENGTH_SHORT).show()
            }
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Ваш ID устройства (нажмите, чтобы скопировать)", color = TextSecondary, fontSize = 11.5.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(vm.pro.userId, color = AccentCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Text("Копировать", color = AccentIndigo, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassCard(delayMs = 110, modifier = Modifier.weight(1f)) {
                Text("Месяц", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Text(AppConfig.PRICE_MONTH, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("Безлимит на 30 дней", color = TextSecondary, fontSize = 11.5.sp)
            }
            GlassCard(delayMs = 140, modifier = Modifier.weight(1f)) {
                Text("Навсегда ✦", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(AppConfig.PRICE_FOREVER, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("Разовый платёж", color = TextSecondary, fontSize = 11.5.sp)
            }
        }

        GradientButton(
            text = "Оформить Pro в Telegram (@${AppConfig.TELEGRAM_USERNAME})",
            onClick = { openExternalUrl(context, AppConfig.proRequestUrl(vm.pro.userId)) },
            modifier = Modifier.fillMaxWidth()
        )

        GlassCard(delayMs = 170) {
            Text("Активация промокода", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = promoInput,
                onValueChange = { promoInput = it },
                singleLine = true,
                placeholder = { Text("ZNPRO-YYYYMMDD-XXXXXXXXXX", color = TextSecondary, fontSize = 12.5.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = CardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            GradientButton(
                text = "Активировать ключ",
                onClick = { promoResult = vm.activatePromo(promoInput) },
                modifier = Modifier.fillMaxWidth()
            )
            promoResult?.let { res ->
                Spacer(Modifier.height(8.dp))
                Text(res.message, color = if (res.success) SuccessGreen else ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun ProductsScreen() {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Наши продукты", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Экосистема сервисов Finis", color = TextSecondary, fontSize = 13.5.sp)

        AppConfig.PRODUCTS.forEachIndexed { index, product ->
            GlassCard(delayMs = index * 55, onClick = { openExternalUrl(context, product.url) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("${product.emoji} ${product.name}", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Открыть →", color = AccentCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
                Text(product.tagline, color = AccentIndigo, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Text(product.description, color = TextPrimary, fontSize = 13.5.sp, lineHeight = 19.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    product.tags.forEach { tag ->
                        Text(
                            text = tag,
                            color = AccentCyan,
                            fontSize = 11.sp,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0x2222D3EE)).padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(vm: ChatViewModel) {
    val context = LocalContext.current
    var cacheBytes by remember { mutableStateOf(0L) }
    var refreshTick by remember { mutableStateOf(0) }

    LaunchedEffect(refreshTick) {
        cacheBytes = withContext(Dispatchers.IO) { dirSize(context.cacheDir) + dirSize(context.codeCacheDir) }
    }

    val memInfo = remember {
        ActivityManager.MemoryInfo().also { info ->
            (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.getMemoryInfo(info)
        }
    }
    val freeStorage = remember { StatFs(Environment.getDataDirectory().path).availableBytes }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("О системе", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        GlassCard(delayMs = 40) {
            InfoRow("Приложение", "Zenith AI ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            InfoRow("Устройство", "${Build.MANUFACTURER} ${Build.MODEL}")
            InfoRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            InfoRow("Архитектура", Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a")
            InfoRow("Оперативная память", "${Formatter.formatShortFileSize(context, memInfo.availMem)} / ${Formatter.formatShortFileSize(context, memInfo.totalMem)}")
            InfoRow("Свободно в памяти", Formatter.formatShortFileSize(context, freeStorage))
            InfoRow("Кэш приложения", Formatter.formatShortFileSize(context, cacheBytes))
            InfoRow("Ваш ID", vm.pro.userId)
        }

        GradientButton(
            text = "Очистить кэш приложения",
            onClick = {
                context.cacheDir.deleteRecursively()
                context.codeCacheDir.deleteRecursively()
                refreshTick++
                Toast.makeText(context, "Кэш очищен", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.width(12.dp))
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
}

private fun dirSize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var sum = 0L
    dir.walkTopDown().forEach { if (it.isFile) sum += it.length() }
    return sum
}

@Composable
fun SettingsScreen(vm: ChatViewModel) {
    val context = LocalContext.current
    var baseUrl by remember { mutableStateOf(vm.prefs.baseUrl) }
    var model by remember { mutableStateOf(vm.prefs.model) }
    var apiKey by remember { mutableStateOf(vm.prefs.apiKey) }
    var showKey by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Настройки API", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        GlassCard(delayMs = 40) {
            Text("Base URL (OpenAI-совместимый)", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = TextPrimary, focusedBorderColor = AccentCyan, unfocusedBorderColor = CardBorder),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Text("Модель", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = TextPrimary, focusedBorderColor = AccentCyan, unfocusedBorderColor = CardBorder),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("API-ключ", color = TextSecondary, fontSize = 12.sp)
                Text(if (showKey) "Скрыть" else "Показать", color = AccentCyan, fontSize = 12.sp, modifier = Modifier.clickable { showKey = !showKey })
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = TextPrimary, focusedBorderColor = AccentCyan, unfocusedBorderColor = CardBorder),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Text("Режим по умолчанию", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AssistantMode.values().forEach { item ->
                    val active = vm.mode == item
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (active) Color(0x336366F1) else Color(0x14FFFFFF))
                            .border(1.dp, if (active) AccentIndigo else CardBorder, shape)
                            .clickable { vm.changeMode(item) }
                            .padding(vertical = 9.dp, horizontal = 4.dp)
                    ) {
                        Text("${item.emoji} ${item.title}", color = if (active) Color.White else TextSecondary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        GradientButton(
            text = "Сохранить настройки",
            onClick = {
                vm.saveSettings(baseUrl, model, apiKey)
                Toast.makeText(context, "Настройки сохранены", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        )

        GlassCard(onClick = {
            baseUrl = AppConfig.DEFAULT_BASE_URL
            model = AppConfig.DEFAULT_MODEL
            vm.saveSettings(baseUrl, model, apiKey)
            Toast.makeText(context, "URL и модель сброшены", Toast.LENGTH_SHORT).show()
        }) {
            Text("Сбросить URL и модель по умолчанию", color = TextSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
fun UpdateOverlayDialog(info: UpdateInfo, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(Color(0xD905070C)).padding(22.dp)) {
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("Доступно обновление ✦", color = AccentCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Zenith AI v${info.versionName}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text(info.changelog, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(18.dp))
                GradientButton(text = "Скачать обновление", onClick = { openExternalUrl(context, info.downloadUrl) }, modifier = Modifier.fillMaxWidth())
                if (!info.forceUpdate) {
                    Spacer(Modifier.height(10.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().clickable { onDismiss() }.padding(vertical = 8.dp)) {
                        Text("Позже", color = TextSecondary, fontSize = 13.5.sp)
                    }
                }
            }
        }
    }
}
