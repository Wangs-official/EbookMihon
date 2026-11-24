package eu.kanade.presentation.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.StatusIndicatorStyle
import eu.kanade.presentation.util.rememberIs24HourSystem
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.eink.EinkDropdownMenu
import tachiyomi.presentation.core.components.eink.EinkMenuDivider
import tachiyomi.presentation.core.components.eink.EinkMenuItem
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Time, Wi-Fi and battery for the title row, since the app hides the system status bar.
 *
 * Only recomposes when the minute, the Wi-Fi state or the battery percentage changes, as every redraw is a
 * visible refresh on e-ink.
 */
@Composable
fun StatusIndicator(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val time = rememberMinuteTime()
    val wifi = rememberWifiConnected()
    val battery = rememberBatteryPercent()

    val timeText = time.format(TimeFormatter)
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val showPercentage by uiPreferences.showBatteryPercentage.collectAsState()
    val showWifi by uiPreferences.statusShowWifi.collectAsState()
    val showBattery by uiPreferences.statusShowBattery.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val description = stringResource(
        MR.strings.status_indicator_description,
        timeText,
        stringResource(if (wifi) MR.strings.status_wifi_connected else MR.strings.status_wifi_disconnected),
        battery,
    )
    val style by uiPreferences.statusIndicatorStyle.collectAsState()
    val semantics = Modifier
        .clickable(role = Role.Button) { menuExpanded = true }
        .clearAndSetSemantics { contentDescription = description }
    Box(modifier = modifier) {
        StatusContent(
            style = style,
            timeText = timeText,
            wifi = wifi.takeIf { showWifi },
            battery = battery.takeIf { showBattery },
            showPercentage = showPercentage,
            modifier = semantics,
        )
        StatusMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            uiPreferences = uiPreferences,
        )
    }
}

/**
 * [wifi] or [battery] is null when hidden.
 */
@Composable
private fun StatusContent(
    style: StatusIndicatorStyle,
    timeText: String,
    wifi: Boolean?,
    battery: Int?,
    showPercentage: Boolean,
    modifier: Modifier,
) {
    val semantics = modifier
    when (style) {
        StatusIndicatorStyle.SINGLE_ROW -> Row(
            modifier = semantics,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TimeText(timeText, 16.sp)
            wifi?.let { WifiGlyph(it) }
            battery?.let { BatteryGlyph(it, showPercentage) }
        }
        StatusIndicatorStyle.TWO_ROWS -> Column(
            modifier = semantics.height(44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            TimeText(timeText, 20.sp)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                wifi?.let { WifiGlyph(it, scale = 0.75f) }
                battery?.let { BatteryGlyph(it, showPercentage, scale = 0.75f) }
            }
        }
        StatusIndicatorStyle.RING -> {
            val color = LocalContentColor.current
            Box(
                modifier = semantics.size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                // The ring fills clockwise from the top with the battery level
                Canvas(Modifier.fillMaxSize()) {
                    val ring = 3.dp.toPx()
                    val inset = ring / 2
                    drawCircle(color, radius = size.minDimension / 2 - inset, style = Stroke(1.dp.toPx()))
                    if (battery != null) {
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = 360f * battery.coerceIn(0, 100) / 100f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - ring, size.height - ring),
                            style = Stroke(ring),
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    TimeText(timeText, 11.sp, FontWeight.Bold)
                    wifi?.let { WifiGlyph(it, scale = 0.45f) }
                }
            }
        }
    }
}

@Composable
private fun StatusMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    uiPreferences: UiPreferences,
) {
    val activity = LocalActivity.current
    val showBattery by uiPreferences.statusShowBattery.collectAsState()
    val showWifi by uiPreferences.statusShowWifi.collectAsState()
    val showPercentage by uiPreferences.showBatteryPercentage.collectAsState()
    EinkDropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest) {
        EinkMenuItem(
            text = stringResource(MR.strings.status_menu_battery),
            checked = showBattery,
            onClick = { uiPreferences.statusShowBattery.set(!showBattery) },
        )
        EinkMenuItem(
            text = stringResource(MR.strings.pref_show_battery_percentage),
            checked = showPercentage,
            enabled = showBattery,
            onClick = { uiPreferences.showBatteryPercentage.set(!showPercentage) },
        )
        EinkMenuItem(
            text = stringResource(MR.strings.status_menu_wifi),
            checked = showWifi,
            onClick = { uiPreferences.statusShowWifi.set(!showWifi) },
        )
        EinkMenuDivider()
        EinkMenuItem(
            text = stringResource(MR.strings.status_menu_exit),
            onClick = {
                onDismissRequest()
                activity?.finishAffinity()
            },
        )
    }
}

@Composable
private fun TimeText(text: String, size: TextUnit, weight: FontWeight = FontWeight.Medium) {
    Text(
        text = text,
        style = centeredTextStyle(size).copy(fontFamily = FontFamily.SansSerif, fontWeight = weight),
        maxLines = 1,
    )
}

@Composable
private fun WifiGlyph(connected: Boolean, scale: Float = 1f) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(width = 23.dp * scale, height = 17.dp * scale)) { drawWifi(color, connected) }
}

@Composable
private fun BatteryGlyph(percent: Int, showPercentage: Boolean, scale: Float = 1f) {
    val color = LocalContentColor.current
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(width = 28.dp * scale, height = 16.dp * scale)) {
            drawBattery(color, percent, filled = !showPercentage)
        }
        if (showPercentage) {
            Text(
                text = percent.toString(),
                fontSize = 9.sp * scale,
                lineHeight = 9.sp * scale,
                fontWeight = FontWeight.Bold,
                // Centred in the body, left of the terminal
                modifier = Modifier.padding(end = 3.dp * scale),
            )
        }
    }
}

@Composable
private fun rememberMinuteTime(): LocalTime {
    val context = LocalContext.current
    var time by remember { mutableStateOf(LocalTime.now().truncatedTo(ChronoUnit.MINUTES)) }
    DisposableEffect(context) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val receiver = context.registerReceiverCompat(filter) {
            time = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)
        }
        time = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return time
}

@Composable
private fun rememberWifiConnected(): Boolean {
    val context = LocalContext.current
    var connected by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val manager = context.getSystemService<ConnectivityManager>()!!
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                connected = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            }

            override fun onLost(network: Network) {
                connected = false
            }
        }
        manager.registerDefaultNetworkCallback(callback)
        onDispose { manager.unregisterNetworkCallback(callback) }
    }
    return connected
}

@Composable
private fun rememberBatteryPercent(): Int {
    val context = LocalContext.current
    var percent by remember { mutableIntStateOf(100) }
    DisposableEffect(context) {
        fun update(intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) percent = level * 100 / scale
        }
        val receiver = context.registerReceiverCompat(IntentFilter(Intent.ACTION_BATTERY_CHANGED)) { update(it) }
        onDispose { context.unregisterReceiver(receiver) }
    }
    return percent
}

/**
 * The returned sticky intent, if any, is delivered to [onReceive] right away.
 */
private fun Context.registerReceiverCompat(filter: IntentFilter, onReceive: (Intent?) -> Unit): BroadcastReceiver {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = onReceive(intent)
    }
    val sticky = ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    if (sticky != null) onReceive(sticky)
    return receiver
}

// Pie slices from the design's 26 × 19 Wi-Fi glyph, all centred at (13, 20) in a view box starting at y = 2
private fun DrawScope.drawWifi(color: Color, connected: Boolean) {
    val scale = size.width / 26f
    val center = Offset(13f * scale, 18f * scale)
    fun band(outer: Float, inner: Float) = Path().apply {
        arcTo(Rect(center, outer * scale), 225f, 90f, forceMoveTo = true)
        if (inner > 0f) {
            arcTo(Rect(center, inner * scale), 315f, -90f, forceMoveTo = false)
        } else {
            lineTo(center.x, center.y)
        }
        close()
    }
    val shapes = listOf(band(5.5f, 0f), band(11f, 7f), band(16.5f, 12.5f))
    val style = if (connected) Fill else Stroke(width = 1.5.dp.toPx())
    shapes.forEach { drawPath(it, color, style = style) }
}

// Proportions from the design's 28 × 16 battery glyph
private fun DrawScope.drawBattery(color: Color, percent: Int, filled: Boolean) {
    val scale = size.width / 28f
    drawRoundRect(
        color = color,
        topLeft = Offset(1f * scale, 1f * scale),
        size = Size(23f * scale, 14f * scale),
        cornerRadius = CornerRadius(3f * scale),
        style = Stroke(width = 2f * scale),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(25f * scale, 5f * scale),
        size = Size(2.5f * scale, 6f * scale),
        cornerRadius = CornerRadius(1f * scale),
    )
    val fillWidth = 17f * scale * percent.coerceIn(0, 100) / 100f
    if (filled && fillWidth > 0f) {
        drawRoundRect(
            color = color,
            topLeft = Offset(4f * scale, 4f * scale),
            size = Size(fillWidth, 8f * scale),
            cornerRadius = CornerRadius(1.5f * scale),
        )
    }
}

// Always 24-hour, like e-reader status bars, and short enough not to shift the title
private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
