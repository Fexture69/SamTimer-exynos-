package com.roottimer.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.roottimer.app.R

private val PanelShape = RoundedCornerShape(20.dp)
private val PanelBorder = BorderStroke(1.dp, Outline)
private val Gutter = 16.dp

@Composable
fun RootScreen(
    rootLabel: String,
    rootDetail: String,
    rootDot: Color,
    shizukuLabel: String,
    shizukuDot: Color,
    statusText: String,
    statusColor: Color,
    settleProgress: Float?,
    runLabel: String,
    runEnabled: Boolean,
    isRunning: Boolean,
    autoRoot: Boolean,
    logs: List<String>,
    onRun: () -> Unit,
    onAutoToggle: (Boolean) -> Unit,
    safeMode: Boolean,
    onSafeToggle: (Boolean) -> Unit,
    softRebooting: Boolean,
    onSoftRestartToggle: (Boolean) -> Unit,
) {
    val rooted = rootDot == Accent
    Box(
        Modifier.fillMaxSize().background(Bg).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxSize()
                .verticalScroll(rememberScrollState()).padding(Gutter),
            verticalArrangement = Arrangement.spacedBy(Gutter)
        ) {
            BrandBar()
            Surface(shape = PanelShape, color = Surface1, border = PanelBorder) {
                Column(
                    Modifier.fillMaxWidth().background(
                        Brush.linearGradient(listOf(rootDot.copy(alpha = 0.09f), Color.Transparent))
                    ).padding(Gutter),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RootStatus(rootLabel, rootDetail, rootDot)
                    HorizontalDivider(color = Outline)
                    ConnectionStatus(shizukuLabel, shizukuDot)
                    RunButton(runLabel, runEnabled, isRunning, rooted, onRun)
                    if (statusText.isNotBlank()) {
                        StatusMessage(statusText, statusColor, settleProgress)
                    }
                }
            }
            Surface(shape = PanelShape, color = Surface1, border = PanelBorder) {
                Column(Modifier.fillMaxWidth().padding(horizontal = Gutter)) {
                    ControlRow(
                        group = stringResource(R.string.automation),
                        title = stringResource(R.string.auto_title),
                        description = stringResource(R.string.auto_desc),
                        checked = autoRoot,
                        onChange = onAutoToggle
                    )
                    HorizontalDivider(color = Outline)
                    ControlRow(
                        group = stringResource(R.string.safety),
                        title = stringResource(R.string.safe_title),
                        description = stringResource(R.string.safe_desc),
                        checked = safeMode,
                        onChange = onSafeToggle,
                        activeColor = Warn
                    )
                    HorizontalDivider(color = Outline)
                    ControlRow(
                        group = stringResource(R.string.actions),
                        title = stringResource(R.string.soft_title),
                        description = stringResource(R.string.soft_desc),
                        checked = softRebooting,
                        onChange = onSoftRestartToggle,
                        enabled = rooted && !isRunning && !softRebooting
                    )
                }
            }
            LogPanel(logs)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrandBar() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically) {
                // Remove the launcher's mask padding for the inline mark.
                Icon(
                    painterResource(R.drawable.ic_launcher_foreground), null,
                    Modifier.size(36.dp).scale(1.6f), tint = Accent
                )
                Text(
                    stringResource(R.string.app_title),
                    Modifier.padding(horizontal = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge, color = TextPrimary
                )
            }
            Text(
                stringResource(R.string.app_version),
                Modifier.align(Alignment.CenterVertically).background(Surface2, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium, color = TextSecondary
            )
        }
        Text(
            stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.bodySmall, color = TextSecondary
        )
    }
}

@Composable
private fun RootStatus(label: String, detail: String, color: Color) {
    Column(Modifier.semantics(mergeDescendants = true) { heading() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    stringResource(R.string.root_status),
                    style = MaterialTheme.typography.labelMedium, color = TextSecondary
                )
                Text(
                    label, style = MaterialTheme.typography.headlineLarge,
                    color = if (color == TextSecondary) TextPrimary else color
                )
            }
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(color.copy(alpha = 0.10f), radius = size.width * 0.35f)
                    repeat(24) { index ->
                        rotate(index * 15f) {
                            val major = index % 3 == 0
                            drawLine(
                                color.copy(alpha = if (major) 1f else 0.45f),
                                Offset(center.x, 1.dp.toPx()),
                                Offset(center.x, (if (major) 6.dp else 3.dp).toPx()),
                                strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
                            )
                        }
                    }
                }
                Icon(
                    if (color == Accent) Icons.Filled.Check else Icons.Filled.Info,
                    contentDescription = null, tint = color
                )
            }
        }
        if (detail.isNotBlank()) {
            Text(
                detail, Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConnectionStatus(label: String, color: Color) {
    FlowRow(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            stringResource(R.string.shizuku_name),
            Modifier.align(Alignment.CenterVertically).padding(end = 8.dp),
            style = MaterialTheme.typography.bodyMedium, color = TextPrimary
        )
        Row(
            Modifier.background(color.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.size(7.dp).background(color, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}

@Composable
private fun RunButton(
    label: String, enabled: Boolean, running: Boolean, rooted: Boolean, onRun: () -> Unit
) {
    Button(
        onClick = onRun,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        contentPadding = PaddingValues(horizontal = Gutter, vertical = 12.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Accent, contentColor = OnAccent,
            disabledContainerColor = Surface2,
            disabledContentColor = if (running) TextPrimary else TextSecondary
        )
    ) {
        if (running) {
            CircularProgressIndicator(
                Modifier.size(20.dp), color = if (enabled) OnAccent else Accent, strokeWidth = 2.dp
            )
        } else {
            Icon(
                if (rooted) Icons.Filled.RestartAlt else Icons.Filled.Bolt,
                contentDescription = null, modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StatusMessage(text: String, color: Color, settleProgress: Float?) {
    Column(
        Modifier.fillMaxWidth().background(color.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = color)
        if (settleProgress != null) {
            LinearProgressIndicator(
                progress = { settleProgress }, modifier = Modifier.fillMaxWidth(),
                color = Warn, trackColor = Warn.copy(alpha = 0.18f)
            )
        }
    }
}

@Composable
private fun ControlRow(
    group: String,
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    activeColor: Color = Accent,
    enabled: Boolean = true
) {
    Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    group, style = MaterialTheme.typography.labelMedium,
                    color = if (checked) activeColor else TextSecondary
                )
                Text(
                    title, style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) TextPrimary else TextSecondary
                )
            }
            Switch(
                checked = checked, onCheckedChange = onChange, enabled = enabled,
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = title },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnAccent, checkedTrackColor = activeColor,
                    uncheckedThumbColor = TextSecondary, uncheckedTrackColor = Surface2,
                    uncheckedBorderColor = ControlOutline
                )
            )
        }
        Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun LogPanel(logs: List<String>) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val entryCount = logs.size
    // Reopening an unchanged log should keep the reader's position.
    var followTail by remember(entryCount) { mutableStateOf(true) }
    val action = stringResource(if (expanded) R.string.collapse_log else R.string.expand_log)
    Surface(shape = PanelShape, color = Term, border = PanelBorder) {
        Column {
            Row(
                Modifier.fillMaxWidth().background(Surface1)
                    .clickable(role = Role.Button, onClickLabel = action) { expanded = !expanded }
                    .heightIn(min = 52.dp).padding(horizontal = Gutter, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Terminal, null, Modifier.size(20.dp), tint = Accent)
                Text(
                    stringResource(R.string.log_label), Modifier.weight(1f).padding(horizontal = 10.dp),
                    style = MaterialTheme.typography.labelMedium, color = TextPrimary
                )
                Icon(
                    if (expanded) Icons.Filled.ExpandMore else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null, tint = TextSecondary
                )
            }
            if (expanded) {
                HorizontalDivider(color = Outline)
                if (entryCount == 0) {
                    Text(
                        stringResource(R.string.empty_log), Modifier.padding(Gutter),
                        style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace,
                        color = TextSecondary
                    )
                } else {
                    LaunchedEffect(entryCount) {
                        if (followTail) {
                            listState.animateScrollToItem(entryCount - 1)
                            followTail = false
                        }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 288.dp),
                        contentPadding = PaddingValues(Gutter),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(logs) { line ->
                            Text(
                                line, style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace, color = logColor(line)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun logColor(line: String) = when {
    line.contains("ROOT OK") || line.contains("KSU_LOADED") ||
        line.contains("성공") || line.contains("verified") -> Accent
    line.contains("실패") || line.contains("error") || line.contains("[-]") -> Danger
    line.contains("[!]") || line.contains("warn") -> Warn
    else -> Color(0xFFB7C2CE)
}
