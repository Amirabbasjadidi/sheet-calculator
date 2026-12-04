package com.daryapolymer.sc

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = MaterialStore(this)
        setContent { AppTheme { App(store) } }
    }
}

@Composable
fun App(store: MaterialStore) {
    var materials by remember { mutableStateOf(store.load()) }
    var selectedId by remember { mutableLongStateOf(store.selectedId) }
    var showManager by rememberSaveable { mutableStateOf(false) }
    val selected = materials.find { it.id == selectedId } ?: materials.first()
    val save = { list: List<Material> -> materials = list; store.save(list) }
    val select = { m: Material -> selectedId = m.id; store.selectedId = m.id }

    if (showManager) {
        BackHandler { showManager = false }
        MaterialsScreen(materials, onChange = save, onBack = { showManager = false })
    } else {
        CalculatorScreen(
            materials, selected, onSelect = select,
            onAdd = { save(materials + it); select(it) },
            onManage = { showManager = true },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    materials: List<Material>, selected: Material,
    onSelect: (Material) -> Unit, onAdd: (Material) -> Unit, onManage: () -> Unit,
) {
    var thickness by rememberSaveable { mutableStateOf("") }
    var length by rememberSaveable { mutableStateOf("") }
    var width by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    var tUnit by rememberSaveable { mutableStateOf(ThicknessUnit.MM) }
    var sUnit by rememberSaveable { mutableStateOf(SizeUnit.CM) }
    var adding by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val result = calculate(
        selected.density,
        parseNumber(thickness) ?: 0.0, tUnit,
        parseNumber(length) ?: 0.0, parseNumber(width) ?: 0.0, sUnit,
        parseNumber(quantity),
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("محاسبه وزن پلاستیک", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { thickness = ""; length = ""; width = ""; quantity = "" }) {
                        Icon(Icons.Default.Refresh, contentDescription = "پاک کردن فیلدها")
                    }
                    IconButton(onClick = onManage) { Icon(Icons.Default.Settings, contentDescription = "مدیریت مواد و چگالی") }
                },
            )
        },
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Section("جنس ورق") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        materials.forEach { m ->
                            FilterChip(
                                selected = m.id == selected.id, onClick = { onSelect(m) },
                                label = { Text("${m.name}  ·  ${fmt(m.density, 3)}") },
                                leadingIcon = if (m.id == selected.id) {
                                    { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }
                                } else null,
                            )
                        }
                        AssistChip(
                            onClick = { adding = true }, label = { Text("چگالی جدید") },
                            leadingIcon = { Icon(Icons.Default.Add, null, Modifier.size(18.dp)) },
                        )
                    }
                }
                Section("ضخامت") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberField(thickness, { thickness = it }, "ضخامت", Modifier.weight(1f))
                        UnitToggle(ThicknessUnit.entries, tUnit, { tUnit = it }, { it.label }, Modifier.width(140.dp))
                    }
                }
                Section("ابعاد ورق") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberField(length, { length = it }, "طول", Modifier.weight(1f))
                        NumberField(width, { width = it }, "عرض", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    UnitToggle(SizeUnit.entries, sUnit, { sUnit = it }, { it.label }, Modifier.fillMaxWidth())
                }
                Section("تعداد ورق (اختیاری)") {
                    NumberField(quantity, { quantity = it }, "برای محاسبه وزن کل", Modifier.fillMaxWidth(), ImeAction.Done)
                }
                ResultCard(result, onShare = {
                    val r = result ?: return@ResultCard
                    val text = buildString {
                        appendLine("${selected.name} — چگالی ${fmt(selected.density, 3)} g/cm³")
                        appendLine("ضخامت: $thickness ${tUnit.label} | ابعاد: $length × $width ${sUnit.label}")
                        appendLine("وزن هر ورق: ${fmt(r.sheetGrams, 3)} گرم")
                        appendLine("تعداد در کیلو: ${fmt(r.sheetsPerKg, 1)} عدد")
                        append("گرماژ: ${fmt(r.gsm)} g/m²")
                        r.totalKg?.let { append("\nوزن کل $quantity ورق: ${fmt(it, 3)} کیلوگرم") }
                    }
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                    context.startActivity(Intent.createChooser(send, null))
                })
            }
        }
    }

    if (adding) MaterialDialog(null, onDismiss = { adding = false }, onSave = { onAdd(it); adding = false })
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun NumberField(
    value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    ime: ImeAction = ImeAction.Next, suffix: String? = null,
) {
    val invalid = value.isNotBlank() && parseNumber(value) == null
    OutlinedTextField(
        value, onChange, modifier,
        label = { Text(label) },
        suffix = suffix?.let { { Text(it) } },
        singleLine = true,
        isError = invalid,
        supportingText = if (invalid) { { Text("عدد معتبر نیست") } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ime),
        shape = RoundedCornerShape(12.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> UnitToggle(options: List<T>, value: T, onChange: (T) -> Unit, label: (T) -> String, modifier: Modifier) {
    SingleChoiceSegmentedButtonRow(modifier) {
        options.forEachIndexed { i, o ->
            SegmentedButton(
                selected = o == value, onClick = { onChange(o) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
            ) { Text(label(o)) }
        }
    }
}

@Composable
private fun ResultCard(r: SheetResult?, onShare: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
            if (r == null) {
                Text("ضخامت، طول و عرض را وارد کنید تا نتیجه نمایش داده شود.", style = MaterialTheme.typography.bodyMedium)
                return@Column
            }
            Text("وزن هر ورق", style = MaterialTheme.typography.labelLarge)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(fmt(r.sheetGrams, 3), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("  گرم", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 6.dp))
            }
            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = cs.onPrimaryContainer.copy(alpha = .15f))
            Row {
                Stat("تعداد در کیلو", "${fmt(r.sheetsPerKg, 1)} عدد", Modifier.weight(1f))
                Stat("گرماژ", "${fmt(r.gsm)} g/m²", Modifier.weight(1f))
            }
            r.totalKg?.let {
                Spacer(Modifier.height(12.dp))
                Stat("وزن کل", "${fmt(it, 3)} کیلوگرم", Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = onShare, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Default.Share, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("اشتراک‌گذاری نتیجه")
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialsScreen(materials: List<Material>, onChange: (List<Material>) -> Unit, onBack: () -> Unit) {
    var editing by remember { mutableStateOf<Material?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Material?>(null) }
    var resetting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مواد و چگالی", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت") }
                },
                actions = { TextButton(onClick = { resetting = true }) { Text("بازگردانی پیش‌فرض") } },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("چگالی جدید") },
            )
        },
    ) { pad ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                Modifier.widthIn(max = 560.dp).fillMaxSize(),
                contentPadding = PaddingValues(16.dp, pad.calculateTopPadding() + 8.dp, 16.dp, pad.calculateBottomPadding() + 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Text(
                        "چگالی‌ها بر حسب گرم بر سانتی‌متر مکعب (g/cm³) هستند.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(materials, key = { it.id }) { m ->
                    OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                        ListItem(
                            headlineContent = { Text(m.name) },
                            supportingContent = { Text("${fmt(m.density, 4)} g/cm³") },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { editing = m }) { Icon(Icons.Default.Edit, "ویرایش ${m.name}") }
                                    IconButton(onClick = { deleting = m }, enabled = materials.size > 1) {
                                        Icon(Icons.Default.Delete, "حذف ${m.name}")
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (adding) MaterialDialog(null, { adding = false }) { onChange(materials + it); adding = false }
    editing?.let { e ->
        MaterialDialog(e, { editing = null }) { m -> onChange(materials.map { if (it.id == m.id) m else it }); editing = null }
    }
    deleting?.let { d ->
        ConfirmDialog("«${d.name}» حذف شود؟", "حذف", { deleting = null }) {
            onChange(materials.filter { it.id != d.id }); deleting = null
        }
    }
    if (resetting) ConfirmDialog("فهرست مواد به حالت پیش‌فرض برگردد؟ چگالی‌های سفارشی حذف می‌شوند.", "بازگردانی", { resetting = false }) {
        onChange(DEFAULT_MATERIALS); resetting = false
    }
}

@Composable
private fun ConfirmDialog(text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text(confirm)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
fun MaterialDialog(initial: Material?, onDismiss: () -> Unit, onSave: (Material) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var density by rememberSaveable { mutableStateOf(initial?.density?.let { fmt(it, 4) } ?: "") }
    val d = parseNumber(density)
    val valid = name.isNotBlank() && d != null && d > 0 && d < 25

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "چگالی جدید" else "ویرایش ماده") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    name, { name = it }, Modifier.fillMaxWidth(),
                    label = { Text("نام ماده") }, singleLine = true, shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                NumberField(density, { density = it }, "چگالی (مثلاً 0.95)", Modifier.fillMaxWidth(), ImeAction.Done, "g/cm³")
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(Material(initial?.id ?: System.currentTimeMillis(), name.trim(), d!!))
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
