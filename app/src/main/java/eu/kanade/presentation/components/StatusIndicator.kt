package eu.kanade.presentation.components

import android.Manifest
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Paint
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import eu.kanade.domain.ui.model.StatusIndicatorStyle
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
import android.graphics.Rect as AndroidRect

/**
 * Time, Wi-Fi and battery for the title row, since the app hides the system status bar. Tapping it opens a menu
 * with the battery level, the Wi-Fi name and an exit item.
 *
 * Only recomposes when the minute, the Wi-Fi state or the battery percentage changes, as every redraw is a
 * visible refresh on e-ink. Its size never changes, so the buttons next to it stay put. A [style] overrides the
 * one set in the appearance settings.
 */
@Composable
fun StatusIndicator(
    modifier: Modifier = Modifier,
    style: StatusIndicatorStyle? = null,
) {
    val context = LocalContext.current
    val status = rememberDeviceStatus()
    val time = status.time
    val wifi = status.wifi
    val battery = status.battery

    val timeText = time.format(TimeFormatter)
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val showPercentage by uiPreferences.showBatteryPercentage.collectAsState()
    val preferredStyle by uiPreferences.statusIndicatorStyle.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val description = stringResource(
        MR.strings.status_indicator_description,
        timeText,
        stringResource(if (wifi) MR.strings.status_wifi_connected else MR.strings.status_wifi_disconnected),
        battery.percent,
    )
    val semantics = Modifier
        .clickable(role = Role.Button) { menuExpanded = true }
        .clearAndSetSemantics { contentDescription = description }
    Box(modifier = modifier) {
        StatusContent(
            style = style ?: preferredStyle,
            timeText = timeText,
            wifi = wifi,
            battery = battery.percent,
            showPercentage = showPercentage,
            modifier = semantics,
        )
        StatusMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            battery = battery,
            wifi = wifi,
        )
    }
}

@Composable
private fun StatusContent(
    style: StatusIndicatorStyle,
    timeText: String,
    wifi: Boolean,
    battery: Int,
    showPercentage: Boolean,
    modifier: Modifier,
) {
    when (style) {
        StatusIndicatorStyle.SINGLE_ROW -> Row(
            modifier = modifier.height(RingSize),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TimeText(timeText, 16.sp, FontWeight.Medium)
            WifiGlyph(wifi)
            BatteryGlyph(battery, showPercentage)
        }
        StatusIndicatorStyle.TWO_ROWS -> Column(
            modifier = modifier.height(RingSize),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            TimeText(timeText, 18.sp, FontWeight.Medium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WifiGlyph(wifi, scale = 0.75f)
                BatteryGlyph(battery, showPercentage, scale = 0.75f)
            }
        }
        StatusIndicatorStyle.RING -> {
            val color = LocalContentColor.current
            Box(modifier = modifier.size(RingSize)) {
                // The ring fills clockwise from the top with the battery level
                Canvas(Modifier.fillMaxSize()) {
                    val ring = 3.dp.toPx()
                    val inset = ring / 2
                    drawCircle(color, radius = size.minDimension / 2 - inset, style = Stroke(1.dp.toPx()))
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
                TimeText(timeText, 12.sp, FontWeight.Bold, Modifier.align(Alignment.Center))
                WifiGlyph(
                    connected = wifi,
                    scale = 0.4f,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 7.dp),
                )
            }
        }
    }
}

@Composable
private fun StatusMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    battery: BatteryState,
    wifi: Boolean,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var locationGranted by remember(expanded) { mutableStateOf(context.hasLocationPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        locationGranted = it
    }
    // Read when the menu opens, as Android has no callback for a change of network name alone
    val ssid = remember(expanded, wifi, locationGranted) { if (wifi) context.wifiName() else null }
    EinkDropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest) {
        InfoRow(
            label = stringResource(MR.strings.status_menu_battery),
            value = if (battery.charging) {
                stringResource(MR.strings.status_battery_charging, battery.percent)
            } else {
                "${battery.percent}%"
            },
        )
        InfoRow(
            label = stringResource(MR.strings.status_menu_wifi),
            value = when {
                !wifi -> stringResource(MR.strings.status_wifi_off)
                ssid != null -> ssid
                else -> stringResource(MR.strings.status_wifi_name_unknown)
            },
            onClick = if (wifi && ssid == null && !locationGranted) {
                { permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            } else {
                null
            },
        )
        EinkMenuDivider()
        // Screen pinning is the one way to stop the system's swipe up from leaving the app
        val pinned = remember(expanded) {
            context.getSystemService<ActivityManager>()?.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        }
        EinkMenuItem(
            text = stringResource(if (pinned) MR.strings.status_menu_unpin else MR.strings.status_menu_pin),
            onClick = {
                onDismissRequest()
                if (pinned) activity?.stopLockTask() else activity?.startLockTask()
            },
        )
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
private fun InfoRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * Drawn sized for the widest time and centred on its glyphs rather than on the font's line box, since e-reader
 * system fonts often have line metrics that would push digits off centre.
 */
@Composable
private fun TimeText(text: String, size: TextUnit, weight: FontWeight, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    val density = LocalDensity.current
    val paint = remember(size, weight, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = with(density) { size.toPx() }
            typeface = Typeface.create(
                if (weight == FontWeight.Medium) "sans-serif-medium" else "sans-serif",
                if (weight >= FontWeight.Bold) Typeface.BOLD else Typeface.NORMAL,
            )
            fontFeatureSettings = "tnum"
        }
    }
    val bounds = remember(paint) {
        val widest = "00:00"
        val rect = AndroidRect().also { paint.getTextBounds(widest, 0, widest.length, it) }
        Size(paint.measureText(widest), rect.height().toFloat())
    }
    val canvasSize = with(density) { Modifier.size(bounds.width.toDp(), bounds.height.toDp()) }
    Canvas(modifier.then(canvasSize)) {
        paint.color = color.toArgb()
        val ink = AndroidRect().also { paint.getTextBounds(text, 0, text.length, it) }
        drawContext.canvas.nativeCanvas.drawText(
            text,
            (this.size.width - ink.width()) / 2f - ink.left,
            (this.size.height - ink.height()) / 2f - ink.top,
            paint,
        )
    }
}

@Composable
private fun WifiGlyph(connected: Boolean, scale: Float = 1f, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier.size(width = 23.dp * scale, height = 17.dp * scale)) { drawWifi(color, connected) }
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

@Immutable
private data class BatteryState(val percent: Int, val charging: Boolean)

/**
 * One set of listeners for every indicator, holding on to the last values between pages. A page's own listeners
 * would start from defaults and correct them a frame later, refreshing the status twice on every page open.
 */
private object DeviceStatus {
    var time by mutableStateOf(LocalTime.MIN)
    var wifi by mutableStateOf(false)
    var battery by mutableStateOf(BatteryState(percent = 100, charging = false))

    private var users = 0
    private var stop: (() -> Unit)? = null

    /** Brings the values up to date, for the first indicator to compose with while nothing listens. */
    fun refresh(context: Context) {
        if (users > 0) return
        time = currentMinute()
        wifi = context.getSystemService<ConnectivityManager>()?.let { manager ->
            manager.getNetworkCapabilities(manager.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        } ?: false
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let(::updateBattery)
    }

    fun acquire(context: Context) {
        if (users++ == 0) stop = listen(context.applicationContext)
    }

    fun release() {
        if (--users == 0) {
            stop?.invoke()
            stop = null
        }
    }

    private fun listen(context: Context): () -> Unit {
        val timeFilter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val timeReceiver = context.registerReceiverCompat(timeFilter) { time = currentMinute() }
        time = currentMinute()

        val batteryReceiver = context.registerReceiverCompat(IntentFilter(Intent.ACTION_BATTERY_CHANGED)) {
            it?.let(::updateBattery)
        }

        val manager = context.getSystemService<ConnectivityManager>()!!
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                wifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            }

            override fun onLost(network: Network) {
                wifi = false
            }
        }
        manager.registerDefaultNetworkCallback(callback)

        return {
            context.unregisterReceiver(timeReceiver)
            context.unregisterReceiver(batteryReceiver)
            manager.unregisterNetworkCallback(callback)
        }
    }

    private fun updateBattery(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        battery = BatteryState(
            percent = if (level >= 0 && scale > 0) level * 100 / scale else battery.percent,
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL,
        )
    }

    private fun currentMinute() = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)
}

@Composable
private fun rememberDeviceStatus(): DeviceStatus {
    val context = LocalContext.current
    remember { DeviceStatus.refresh(context) }
    DisposableEffect(Unit) {
        DeviceStatus.acquire(context)
        onDispose { DeviceStatus.release() }
    }
    return DeviceStatus
}

private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Null when Android hides the name, which it does without location access or with location turned off.
 */
private fun Context.wifiName(): String? {
    val manager = applicationContext.getSystemService<WifiManager>() ?: return null

    @Suppress("DEPRECATION")
    val ssid = manager.connectionInfo?.ssid ?: return null
    return ssid.removeSurrounding("\"").takeUnless { it.isBlank() || it == UNKNOWN_SSID }
}

private const val UNKNOWN_SSID = "<unknown ssid>"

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

private val RingSize = 44.dp

// Always 24-hour, like e-reader status bars
private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
