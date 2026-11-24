package eu.kanade.presentation.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.util.rememberIs24HourSystem
import mihon.app.di.appGraph
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import java.time.LocalTime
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
    val locale = LocalLocale.current
    val time = rememberMinuteTime()
    val wifi = rememberWifiConnected()
    val battery = rememberBatteryPercent()

    val is24HourSystem = rememberIs24HourSystem()
    val timeFormat by remember { context.appGraph.uiPreferences.timeFormat }.collectAsState()
    val formatter = remember(timeFormat, locale, is24HourSystem) {
        UiPreferences.timeFormat(timeFormat, locale.platformLocale, is24HourSystem)
    }
    val timeText = time.format(formatter)
    val showPercentage by remember { context.appGraph.uiPreferences.showBatteryPercentage }.collectAsState()

    val description = stringResource(
        MR.strings.status_indicator_description,
        timeText,
        stringResource(if (wifi) MR.strings.status_wifi_connected else MR.strings.status_wifi_disconnected),
        battery,
    )
    val color = LocalContentColor.current
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        Canvas(Modifier.size(width = 23.dp, height = 17.dp)) { drawWifi(color, wifi) }
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(width = 28.dp, height = 16.dp)) {
                drawBattery(color, battery, filled = !showPercentage)
            }
            if (showPercentage) {
                Text(
                    text = battery.toString(),
                    fontSize = 9.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Bold,
                    // Centred in the body, left of the terminal
                    modifier = Modifier.padding(end = 3.dp),
                )
            }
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
