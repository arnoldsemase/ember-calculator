package dev.arnoldsemase.calculator.ui.ember

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.arnoldsemase.calculator.R
import dev.arnoldsemase.calculator.engine.*
import dev.arnoldsemase.calculator.ui.theme.Arnold
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun EmberPage(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = Arnold.colors
    Scaffold(containerColor = c.background, contentWindowInsets = WindowInsets.systemBars) { p ->
        Column(Modifier.fillMaxSize().padding(p).imePadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = c.text) }
                Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = c.text)
            }
            Text(subtitle, color = c.textSecondary, fontSize = 15.sp)
            content()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    val c = Arnold.colors
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.surface).border(1.dp, c.outline, RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Composable
private fun Primary(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val c = Arnold.colors
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = Color.White)) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun Field(value: String, label: String, onChange: (String) -> Unit, single: Boolean = true) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = single, minLines = if (single) 1 else 3, shape = RoundedCornerShape(13.dp))
}

@Composable
fun EmberHome(onOpen: (String) -> Unit) {
    val c = Arnold.colors
    val modules = listOf(Triple("Calculator", "calculator", "01"), Triple("Studio", "studio", "02"), Triple("Lens", "lens", "03"), Triple("Workspace", "tools/smartpad", "04"), Triple("Intelligence", "intelligence", "05"), Triple("Marketplace", "marketplace", "06"))
    Scaffold(containerColor = c.background, contentWindowInsets = WindowInsets.systemBars) { p ->
        Column(Modifier.fillMaxSize().padding(p).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.arnold_logo), contentDescription = null, modifier = Modifier.size(48.dp))
                Spacer(Modifier.width(12.dp)); Text("Ember", fontSize = 29.sp, color = c.text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { onOpen("settings") }) { Icon(Icons.Filled.Settings, "Settings", tint = c.textSecondary) }
            }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Brush.verticalGradient(listOf(c.surface, c.background))).border(1.dp, c.outline, RoundedCornerShape(25.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                Text("Beyond numbers.\nBeyond calculators.", color = c.text, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
                Text("Calculate. Create. Discover. Share.", color = c.textSecondary, fontSize = 15.sp)
                HorizontalDivider(color = c.outline)
                BoxWithConstraints {
                    val columns = if (maxWidth < 260.dp) 2 else 3
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        modules.chunked(columns).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { (label, route, number) ->
                                    Column(Modifier.weight(1f).heightIn(min = 106.dp).clip(RoundedCornerShape(15.dp)).background(c.surfaceHigh).clickable(role = Role.Button) { onOpen(route) }.padding(horizontal = 3.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                        ModuleIcon(number, c.accentText)
                                        Spacer(Modifier.height(9.dp))
                                        Text(label, color = c.text, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
            Panel {
                Text("Make it yours", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = c.text)
                Text("Build a calculator for school, work or everyday life. Save it and share it with anyone.", color = c.textSecondary)
                Primary("Create a calculator") { onOpen("studio") }
            }
            OutlinedButton(onClick = { onOpen("tools") }, modifier = Modifier.fillMaxWidth()) { Text("Explore all classic tools") }
        }
    }
}

@Composable
private fun ResultView(result: EvalResult?) {
    val c = Arnold.colors
    val clipboard = LocalClipboardManager.current
    if (result == null) return
    Panel {
        Text("RESULT", fontSize = 12.sp, color = c.textSecondary, fontWeight = FontWeight.Medium)
        when (result) {
            is EvalResult.Success -> {
                val text = NumberFormatter.toPlain(result.value)
                Text(text, fontSize = 34.sp, color = c.accentText, fontWeight = FontWeight.Bold)
                TextButton(onClick = { clipboard.setText(AnnotatedString(text)) }) { Text("Copy result") }
            }
            is EvalResult.Failure -> Text(result.error.message, color = c.accentText)
        }
    }
}

@Composable
fun StudioScreen(templates: List<StudioTemplate>, selected: StudioTemplate?, onSelect: (StudioTemplate?) -> Unit, onSave: (StudioTemplate, StudioTemplate?) -> Unit, onDelete: (StudioTemplate) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by rememberSaveable(selected) { mutableStateOf(selected?.title ?: "") }
    var fields by rememberSaveable(selected) { mutableStateOf(selected?.fields?.joinToString(", ") ?: "") }
    var formula by rememberSaveable(selected) { mutableStateOf(selected?.formula ?: "") }
    var status by remember { mutableStateOf("") }
    val t = StudioTemplate(title.trim(), fields.split(',').map { it.trim() }.filter { it.isNotEmpty() }, formula.trim())
    val problem = StudioEngine.validate(t)
    val inputs = remember(t.fields) { mutableStateMapOf<String, String>() }
    val result = if (problem == null && t.fields.all { !inputs[it].isNullOrBlank() }) StudioEngine.evaluate(t, inputs) else null
    var pendingExport by rememberSaveable { mutableStateOf<String?>(null) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val raw = pendingExport; pendingExport = null
        if (uri != null && raw != null) scope.launch {
            status = runCatching { withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.use { it.write(raw.toByteArray(Charsets.UTF_8)) } ?: error("Cannot open file") } }.fold({ "Template exported. Share the file using any app." }, { "Export failed: ${it.message}" })
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            runCatching { withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    val buf = CharArray(16385); var count = 0
                    while (count < buf.size) { val n = reader.read(buf, count, buf.size - count); if (n <= 0) break; count += n }
                    TemplateStore.decode(String(buf, 0, count))
                } ?: error("Cannot open file")
            } }.onSuccess { imported -> onSelect(imported); title = imported.title; fields = imported.fields.joinToString(", "); formula = imported.formula; inputs.clear(); status = "Imported. Review the formula, then save." }.onFailure { status = "Import failed: ${it.message}" }
        }
    }
    EmberPage("Studio", "Build a reusable calculator with named inputs and a formula.", onBack) {
        if (templates.isNotEmpty()) Panel {
            Text("Your calculators", fontWeight = FontWeight.Bold)
            templates.forEach { item -> Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onSelect(item); title = item.title; fields = item.fields.joinToString(", "); formula = item.formula; inputs.clear() }, modifier = Modifier.weight(1f)) { Text(item.title) }
                TextButton(onClick = { onDelete(item); if (selected == item) { onSelect(null); title = ""; fields = ""; formula = "" }; status = "Deleted ${item.title}" }) { Text("Delete") }
            } }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onSelect(null); title = ""; fields = ""; formula = ""; inputs.clear(); status = "" }, modifier = Modifier.weight(1f)) { Text("New") }
            OutlinedButton(onClick = { import.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }, modifier = Modifier.weight(1f)) { Text("Import") }
        }
        Panel {
            Text("Calculator builder", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Field(title, "Name", { title = it.take(80) })
            Field(fields, "Input names, separated by commas", { fields = it.take(220) })
            Field(formula, "Formula", { formula = it.take(300) }, false)
            Text("Example: cost, price, quantity → (price-cost)*quantity", color = Arnold.colors.textSecondary, fontSize = 13.sp)
            if (problem != null && (title.isNotBlank() || formula.isNotBlank())) Text(problem, color = Arnold.colors.accentText, fontSize = 13.sp)
            Primary("Save calculator", problem == null) { if (templates.size >= 100 && selected !in templates && t !in templates) status = "Library is full (100 calculators)." else { onSave(t, selected); status = "Saved to your library." } }
            OutlinedButton(onClick = { pendingExport = TemplateStore.encode(t); export.launch("ember-template.json") }, enabled = problem == null, modifier = Modifier.fillMaxWidth()) { Text("Export shareable template") }
            OutlinedButton(onClick = {
                scope.launch {
                    runCatching {
                        val uri = withContext(Dispatchers.IO) {
                            val dir = java.io.File(context.cacheDir, "ember_share").apply { mkdirs() }
                            val file = java.io.File.createTempFile("ember-template-", ".json", dir)
                            file.writeText(TemplateStore.encode(t))
                            androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".templates", file)
                        }
                        val intent = Intent(Intent.ACTION_SEND).setType("application/json")
                            .putExtra(Intent.EXTRA_STREAM, uri)
                            .putExtra(Intent.EXTRA_TEXT, "${t.title} — created with Ember Studio. Import this file in Ember to use the calculator.")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        intent.clipData = android.content.ClipData.newRawUri("Ember template", uri)
                        context.startActivity(Intent.createChooser(intent, "Share calculator"))
                    }.onFailure { status = "Sharing failed: ${it.message}" }
                }
            }, enabled = problem == null, modifier = Modifier.fillMaxWidth()) { Text("Share calculator file") }
            if (status.isNotEmpty()) Text(status, color = Arnold.colors.textSecondary)
        }
        if (problem == null) {
            Panel {
                Text("Live calculator", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                t.fields.forEach { field -> Field(inputs[field] ?: "", field.replace('_', ' '), { inputs[field] = it.take(40) }) }
            }
            ResultView(result)
        }
    }
}

@Composable
fun MarketplaceScreen(onUse: (StudioTemplate) -> Unit, onBack: () -> Unit) {
    EmberPage("Marketplace", "Explore the offline template collection. Open any template to customize it in Studio.", onBack) {
        StudioEngine.catalog.forEach { item ->
            Panel {
                Text(item.title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(item.formula, color = Arnold.colors.textSecondary)
                Primary("Use template") { onUse(item) }
            }
        }
        Text("Community publishing and online discovery are not available in this version.", color = Arnold.colors.textSecondary)
    }
}

@Composable
fun IntelligenceScreen(onBack: () -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf("") }
    val answer = remember(submitted) { EmberGuide.solve(submitted) }
    EmberPage("Intelligence", "Offline math guide • supported English question patterns and expressions, not a generative AI chatbot.", onBack) {
        Panel {
            Field(q, "Ask a math question", { q = it.take(300) }, false)
            Primary("Solve", q.isNotBlank()) { submitted = q }
        }
        if (submitted.isNotBlank()) {
            if (answer == null || answer.result is EvalResult.Failure) Text("Couldn't solve this question. Try a numeric expression or one of the examples below.", color = Arnold.colors.accentText)
            else { Panel { Text(answer.expression, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(answer.explanation, color = Arnold.colors.textSecondary) }; ResultView(answer.result) }
        }
        Panel { Text("Try an example", fontWeight = FontWeight.Bold); listOf("15 percent of 2500", "20% off 499", "square root of 144", "12 times 8", "2*(3^2+5)/4").forEach { example -> TextButton(onClick = { q = example; submitted = example }) { Text(example) } } }
    }
}

@Composable
fun LensScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by rememberSaveable { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf("") }
    val result = remember(submitted) { EmberGuide.solve(submitted)?.result }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    DisposableEffect(recognizer) { onDispose { recognizer.close() } }
    fun recognize(image: InputImage) {
        recognizer.process(image).addOnSuccessListener { found -> text = found.text.take(4000); submitted = ""; status = if (text.isBlank()) "No text found. Try a sharper image." else "Text detected. Edit it to a single calculation." }.addOnFailureListener { status = "Couldn't recognize text: ${it.message}" }.addOnCompleteListener { busy = false }
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { busy = true; status = "Reading image…"; scope.launch { runCatching { withContext(Dispatchers.IO) { InputImage.fromFilePath(context, uri) } }.onSuccess { recognize(it) }.onFailure { busy = false; status = "Couldn't open image." } } }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) { busy = true; status = "Reading photo…"; recognize(InputImage.fromBitmap(bitmap, 0)) }
    }
    EmberPage("Lens", "Extract printed text from an image on your device, review it, then calculate.", onBack) {
        Panel {
            Primary("Choose image", !busy) { gallery.launch("image/*") }
            OutlinedButton(onClick = { runCatching { camera.launch(null) }.onFailure { status = "No camera app available." } }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Take photo") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (status.isNotBlank()) Text(status, color = Arnold.colors.textSecondary)
        }
        Panel {
            Field(text, "Recognized text / expression", { text = it.take(4000) }, false)
            Primary("Calculate reviewed text", !busy && text.isNotBlank()) { submitted = text.trim().replace("²", "^2").replace("³", "^3") }
        }
        if (submitted.isNotBlank() && result == null) Text("Use a single supported expression (up to 300 characters). Receipt totals and complex handwritten notation are not automatically interpreted.", color = Arnold.colors.accentText)
        ResultView(result)
    }
}
