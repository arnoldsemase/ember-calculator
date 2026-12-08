package dev.arnoldsemase.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.arnoldsemase.calculator.ui.components.*
import dev.arnoldsemase.calculator.ui.theme.Arnold
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onOpenHome: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val c = Arnold.colors
    val display by viewModel.display.collectAsStateWithLifecycle()
    val hapticsOn by viewModel.hapticsEnabled.collectAsStateWithLifecycle()
    val haptics = rememberHaptics(hapticsOn)
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(display.errorTick) { if (display.errorTick > 0) haptics.reject() }
    val copy: () -> Unit = {
        display.copyValue?.let { value ->
            clipboard.setText(AnnotatedString(value))
            haptics.confirm()
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar("Copied to clipboard")
            }
        }
        Unit
    }
    Scaffold(
        containerColor = c.background,
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = { SnackbarHost(snackbar) { ArnoldSnackbar(it) } },
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val landscape = maxWidth >= 600.dp && maxWidth > maxHeight
            val narrow = maxWidth < 350.dp
            val outer = if (narrow) 8.dp else 14.dp
            val available = maxHeight - 68.dp - 10.dp
            val compactHeight = available < 690.dp
            val gap = if (narrow || compactHeight) 6.dp else 8.dp
            val sciH = if (compactHeight) 172.dp else 208.dp
            val memH = if (compactHeight) 34.dp else 40.dp
            val modeH = 44.dp
            val minDisplay = if (compactHeight) 110.dp else 132.dp
            val remaining = available - modeH - memH - minDisplay - gap * (if (display.scientific) 4 else 3) - (if (display.scientific) sciH else 0.dp)
            val keyH = ((remaining - gap * 4) / 5).coerceIn(if (compactHeight) 46.dp else 48.dp, 76.dp)
            val padH = keyH * 5 + gap * 4
            val displayH = (available - modeH - memH - padH - gap * (if (display.scientific) 4 else 3) - (if (display.scientific) sciH else 0.dp)).coerceAtLeast(minDisplay)
            Column(
                Modifier.align(Alignment.TopCenter).widthIn(max = if (landscape) 1000.dp else 560.dp)
                    .fillMaxSize().padding(horizontal = outer),
            ) {
                Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                    ArnoldLogo(if (narrow) 32.dp else 40.dp, Modifier.clickable(role = Role.Button, onClick = onOpenHome).semantics { contentDescription = "Ember home" })
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("Ember", color = c.text, fontSize = if (narrow) 17.sp else 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("Calculator", color = c.text, fontSize = if (narrow) 13.sp else 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    HeaderAction("Tools", onOpenTools) { ToolsGlyph(c.text, Modifier.size(19.dp)) }
                    HeaderAction("History", onOpenHistory) { HistoryGlyph(c.text, Modifier.size(20.dp)) }
                    HeaderAction("Settings", onOpenSettings) { Icon(Icons.Rounded.Settings, null, tint = c.text, modifier = Modifier.size(20.dp)) }
                }
                if (landscape) {
                    Row(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(gap)) {
                            CalculatorModeBar(display, viewModel::toggleScientific)
                            DisplayPanel(display, copy, Modifier.fillMaxWidth().height(128.dp), compact = true)
                            if (display.scientific) ScienceCard(viewModel, haptics, display, Modifier.fillMaxWidth().height(184.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(gap)) {
                            MemoryPad(viewModel, haptics, display.memory != null, Modifier.fillMaxWidth().height(memH), gap)
                            val landKey = ((available - memH - gap * 5) / 5).coerceIn(46.dp, 68.dp)
                            StandardPad(viewModel, haptics, display.decimalMark, Modifier.fillMaxWidth().height(landKey * 5 + gap * 4), gap)
                        }
                    }
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(gap)) {
                        CalculatorModeBar(display, viewModel::toggleScientific)
                        DisplayPanel(display, copy, Modifier.fillMaxWidth().height(displayH), compact = displayH < 150.dp)
                        MemoryPad(viewModel, haptics, display.memory != null, Modifier.fillMaxWidth().height(memH), gap)
                        if (display.scientific) ScienceCard(viewModel, haptics, display, Modifier.fillMaxWidth().height(sciH))
                        StandardPad(viewModel, haptics, display.decimalMark, Modifier.fillMaxWidth().height(padH), gap)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderAction(label: String, onClick: () -> Unit, glyph: @Composable () -> Unit) {
    val c = Arnold.colors
    val shape = RoundedCornerShape(15.dp)
    Column(
        Modifier.width(52.dp).height(60.dp).clip(shape).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(34.dp).clip(shape).background(c.surfaceHigh).border(1.dp, c.outline, shape), contentAlignment = Alignment.Center) { glyph() }
        Spacer(Modifier.height(3.dp))
        Text(label, modifier = Modifier.clearAndSetSemantics { }, color = c.textSecondary, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun ScienceCard(viewModel: CalculatorViewModel, haptics: Haptics, display: DisplayState, modifier: Modifier) {
    val c = Arnold.colors
    val shape = RoundedCornerShape(20.dp)
    CompositionLocalProvider(LocalKeyScale provides 0.96f) {
        SciencePad(viewModel, haptics, display.angle,
            modifier.clip(shape).background(Brush.verticalGradient(listOf(c.surface, c.background)))
                .border(1.dp, c.outline, shape).padding(7.dp), gap = 6.dp)
    }
}
