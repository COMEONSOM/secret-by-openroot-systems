package com.openroot.travelmanager.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openroot.travelmanager.R
import com.openroot.travelmanager.data.ExpenseRepository
import com.openroot.travelmanager.model.AppLanguage
import com.openroot.travelmanager.model.AppSnapshot
import com.openroot.travelmanager.model.DistributionMode
import com.openroot.travelmanager.model.ExpenseCalculator
import com.openroot.travelmanager.model.ExpenseRecord
import com.openroot.travelmanager.model.MAX_AMOUNT
import com.openroot.travelmanager.model.MAX_EXPENSES
import com.openroot.travelmanager.model.MAX_MEMBERS
import com.openroot.travelmanager.model.PaymentType
import com.openroot.travelmanager.model.TripSummary
import com.openroot.travelmanager.util.PdfExporter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

private val OpenrootBlue = Color(0xFF4169E1)
private val OpenrootLime = Color(0xFFC7FF2E)
private val Ink = Color(0xFF101319)
private val Muted = Color(0xFF687080)
private val SoftLine = Color(0xFFE3E6EB)
private val PageWhite = Color.White
private val SoftSurface = Color(0xFFF7F8FA)

val OpenrootColorScheme = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFF4169E1),
    onPrimary = Color.White,
    secondary = Color(0xFFC7FF2E),
    onSecondary = Color(0xFF101319),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF101319),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101319),
    error = Color(0xFFB42318)
)

@Composable
fun OpenrootTravelExpenseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = OpenrootColorScheme, content = content)
}

enum class MainTab { ADD, SUMMARY, MEMBERS }

private val stringMapSaver = listSaver<Map<String, String>, String>(
    save = { map -> map.flatMap { listOf(it.key, it.value) } },
    restore = { flat -> flat.chunked(2).mapNotNull { pair ->
        if (pair.size == 2) pair[0] to pair[1] else null
    }.toMap() }
)

@Composable
fun OpenrootTravelExpenseApp(
    initialSnapshot: AppSnapshot? = null,
    initialTab: MainTab = MainTab.ADD
) {
    val context = LocalContext.current
    val repository = remember(context) { ExpenseRepository(context) }
    var snapshot by remember { mutableStateOf(initialSnapshot ?: repository.load()) }
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveableStateHolder = rememberSaveableStateHolder()

    var selectedTab by remember { mutableStateOf(initialTab) }
    var pendingPdf by remember { mutableStateOf<ByteArray?>(null) }
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bytes = pendingPdf
        if (uri != null && bytes != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: error("Could not open the selected file")
            }.onSuccess {
                scope.launch { snackbarHost.showSnackbar(textFor(snapshot.language, "pdf_saved")) }
            }.onFailure {
                scope.launch { snackbarHost.showSnackbar(textFor(snapshot.language, "pdf_failed")) }
            }
        }
        pendingPdf = null
    }

    LaunchedEffect(snapshot) {
        if (initialSnapshot == null) {
            repository.save(snapshot)
        }
    }

    val summary = remember(snapshot.expenses, snapshot.members, snapshot.tripName) {
        ExpenseCalculator.summarize(snapshot.expenses, snapshot.members, snapshot.tripName)
    }

    fun notify(message: String) {
        scope.launch { snackbarHost.showSnackbar(message, duration = SnackbarDuration.Short) }
    }

    fun exportReport() {
        if (summary.expenses.isEmpty()) return
        if (!snapshot.tripLocked || snapshot.tripName.isBlank()) {
            notify(textFor(snapshot.language, "error_trip"))
            return
        }
        runCatching { PdfExporter.buildPdf(context, summary) }
            .onSuccess { bytes ->
                pendingPdf = bytes
                val safeName = snapshot.tripName.trim()
                    .replace(Regex("[^A-Za-z0-9]+"), "-")
                    .trim('-')
                    .ifBlank { "Trip" }
                val date = SimpleDateFormat("dd-MM-yyyy", Locale.ROOT).format(Date())
                pdfLauncher.launch("$safeName-Expense-$date.pdf")
            }
            .onFailure { notify(textFor(snapshot.language, "pdf_failed")) }
    }

    Scaffold(
        containerColor = PageWhite,
        snackbarHost = { SnackbarHost(snackbarHost) },
        bottomBar = {
            PremiumNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                language = snapshot.language
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AppHeader(
                language = snapshot.language,
                onLanguageChange = { snapshot = snapshot.copy(language = it) }
            )
            when (selectedTab) {
                MainTab.ADD -> saveableStateHolder.SaveableStateProvider("add_expense_tab") {
                    AddExpenseTab(
                        snapshot = snapshot,
                        onSnapshotChange = { snapshot = it },
                        onNotify = ::notify
                    )
                }
                MainTab.SUMMARY -> saveableStateHolder.SaveableStateProvider("summary_tab") {
                    SummaryTab(
                    snapshot = snapshot,
                    summary = summary,
                    onExport = ::exportReport,
                    onSaveExpenseEdit = { id, title, details ->
                        val index = snapshot.expenses.indexOfFirst { it.id == id }
                        if (index >= 0) {
                            val current = snapshot.expenses[index]
                            val updated = snapshot.expenses.toMutableList()
                            updated[index] = current.copy(
                                title = title,
                                details = details,
                                editCount = current.editCount + 1,
                                lastEditedAt = System.currentTimeMillis()
                            )
                            snapshot = snapshot.copy(expenses = updated)
                            notify("✓ ${textFor(snapshot.language, "save_changes")}")
                        }
                    },
                    onDeleteSelected = { ids ->
                        val removed = snapshot.expenses.filter { it.id in ids }
                        val remaining = snapshot.expenses.filterNot { it.id in ids }
                        val previousMembers = snapshot.members
                        snapshot = snapshot.copy(
                            expenses = remaining,
                            members = if (remaining.isEmpty()) emptyList() else snapshot.members
                        )
                        scope.launch {
                            val result = snackbarHost.showSnackbar(
                                message = textFor(snapshot.language, "deleted"),
                                actionLabel = textFor(snapshot.language, "undo"),
                                withDismissAction = true,
                                duration = SnackbarDuration.Long
                            )
                            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                                snapshot = snapshot.copy(
                                    expenses = (snapshot.expenses + removed).take(MAX_EXPENSES),
                                    members = if (snapshot.members.isEmpty()) previousMembers else snapshot.members
                                )
                                snackbarHost.showSnackbar(textFor(snapshot.language, "restored"))
                            }
                        }
                    },
                    onDeleteAll = {
                        snapshot = AppSnapshot(language = snapshot.language)
                        repository.clear()
                        notify(textFor(snapshot.language, "deleted"))
                    },
                    onNotify = ::notify
                    )
                }
                MainTab.MEMBERS -> saveableStateHolder.SaveableStateProvider("members_tab") {
                    MembersTab(
                    snapshot = snapshot,
                    onSnapshotChange = { snapshot = it },
                    onNotify = ::notify
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppHeader(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    var languageMenu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Image(
                painter = painterResource(R.drawable.secret_logo_white),
                contentDescription = "Secret by Openroot Systems",
                modifier = Modifier.width(112.dp).height(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(Modifier.width(1.dp).height(28.dp).background(Color.DarkGray))
            Spacer(Modifier.width(10.dp))
            Text(
                text = textFor(language, "app_title"),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        Box {
            TextButton(onClick = { languageMenu = true }) {
                Text(language.displayName, color = OpenrootLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                AppLanguage.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = { onLanguageChange(option); languageMenu = false }
                    )
                }
            }
        }
    }
}

@Composable
internal fun AddExpenseTab(
    snapshot: AppSnapshot,
    onSnapshotChange: (AppSnapshot) -> Unit,
    onNotify: (String) -> Unit
) {
    val language = snapshot.language
    var expenseTitle by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var paymentTypeName by rememberSaveable { mutableStateOf("") }
    val paymentType = PaymentType.entries.firstOrNull { it.name == paymentTypeName }
    var singlePayer by rememberSaveable { mutableStateOf("") }
    var multiPayerAmounts by rememberSaveable(stateSaver = stringMapSaver) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var distributionModeName by rememberSaveable { mutableStateOf("") }
    val distributionMode = DistributionMode.entries.firstOrNull { it.name == distributionModeName }
    var distributionAmounts by rememberSaveable(stateSaver = stringMapSaver) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var payerMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(amountInput, snapshot.members, distributionModeName) {
        if (distributionMode == DistributionMode.AUTOMATIC) {
            val amount = amountInput.toDoubleOrNull()
            if (amount != null && amount > 0 && snapshot.members.isNotEmpty()) {
                val shares = ExpenseCalculator.splitAmountExactly(amount, snapshot.members.size)
                distributionAmounts = snapshot.members.mapIndexed { index, name ->
                    name to String.format(Locale.US, "%.2f", shares[index])
                }.toMap()
            }
        }
        if (amountInput.isBlank()) {
            distributionModeName = ""
            distributionAmounts = emptyMap()
        }
    }

    fun openDistribution(mode: DistributionMode) {
        if (distributionMode == mode) {
            distributionModeName = ""
            distributionAmounts = emptyMap()
            return
        }
        if (mode == DistributionMode.AUTOMATIC) {
            val amount = amountInput.toDoubleOrNull()
            if (amount == null || amount <= 0 || amount > MAX_AMOUNT) {
                onNotify(textFor(language, "error_amount")); return
            }
            if (snapshot.members.isEmpty()) {
                onNotify(textFor(language, "error_need_member")); return
            }
            if (paymentType == null) {
                onNotify(textFor(language, "error_payment_type")); return
            }
            if (paymentType == PaymentType.MULTIPLE) {
                val paid = multiPayerAmounts.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                if (multiPayerAmounts.values.none { (it.toDoubleOrNull() ?: 0.0) > 0 } || kotlin.math.abs(paid - amount) > 0.01) {
                    onNotify(textFor(language, "error_payer_sum")); return
                }
            }
            val shares = ExpenseCalculator.splitAmountExactly(amount, snapshot.members.size)
            distributionAmounts = snapshot.members.mapIndexed { index, name ->
                name to String.format(Locale.US, "%.2f", shares[index])
            }.toMap()
        } else {
            if (snapshot.members.isEmpty()) {
                onNotify(textFor(language, "error_need_member")); return
            }
            distributionAmounts = snapshot.members.associateWith { "" }
        }
        distributionModeName = mode.name
    }

    fun saveExpense() {
        if (!snapshot.tripLocked || snapshot.tripName.isBlank()) {
            onNotify(textFor(language, "error_trip")); return
        }
        val title = cleanText(expenseTitle, 80)
        val safeDetails = cleanText(details, 140).ifBlank { "NA" }
        val amount = amountInput.toDoubleOrNull()
        if (title.isBlank()) { onNotify(textFor(language, "error_expense_name")); return }
        if (amount == null || !amount.isFinite() || amount <= 0 || amount > MAX_AMOUNT) {
            onNotify(textFor(language, "error_amount")); return
        }
        if (paymentType == null) { onNotify(textFor(language, "error_payment_type")); return }
        if (snapshot.members.isEmpty()) { onNotify(textFor(language, "error_need_member")); return }
        if (snapshot.expenses.size >= MAX_EXPENSES) { onNotify(textFor(language, "error_expense_limit")); return }
        if (distributionMode == null) { onNotify(textFor(language, "error_dist_mode")); return }

        val paidBy = linkedMapOf<String, Double>()
        if (paymentType == PaymentType.SINGLE) {
            if (singlePayer !in snapshot.members) { onNotify(textFor(language, "error_payer")); return }
            paidBy[singlePayer] = amount
        } else {
            snapshot.members.forEach { member ->
                val paid = (multiPayerAmounts[member] ?: "").toDoubleOrNull() ?: 0.0
                if (!paid.isFinite() || paid < 0 || paid > MAX_AMOUNT) return@forEach
                if (paid > 0) paidBy[member] = paid
            }
            val totalPaid = paidBy.values.sum()
            if (paidBy.isEmpty() || kotlin.math.abs(totalPaid - amount) > 0.01) {
                onNotify(textFor(language, "error_payer_sum")); return
            }
        }

        val distribution = linkedMapOf<String, Double>()
        snapshot.members.forEach { member ->
            val owed = (distributionAmounts[member] ?: "0").toDoubleOrNull() ?: 0.0
            if (!owed.isFinite() || owed < 0 || owed > MAX_AMOUNT) {
                onNotify(textFor(language, "error_dist_sum")); return
            }
            distribution[member] = owed
        }
        if (kotlin.math.abs(distribution.values.sum() - amount) > 0.01) {
            onNotify(textFor(language, "error_dist_sum")); return
        }

        val record = ExpenseRecord(
            id = UUID.randomUUID().toString(),
            title = title,
            details = safeDetails,
            amount = ExpenseCalculator.roundMoney(amount),
            paymentType = paymentType!!,
            paidBy = paidBy,
            distribution = distribution,
            dateMillis = System.currentTimeMillis()
        )
        onSnapshotChange(snapshot.copy(expenses = snapshot.expenses + record))
        onNotify("✓ ${textFor(language, "save_expense")}")
        expenseTitle = ""
        details = ""
        amountInput = ""
        paymentTypeName = ""
        singlePayer = ""
        multiPayerAmounts = emptyMap()
        distributionModeName = ""
        distributionAmounts = emptyMap()
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard {
            SectionTitle(textFor(language, "trip"))
            FieldLabel(textFor(language, "trip_name"))
            OutlinedTextField(
                value = snapshot.tripName,
                onValueChange = { value ->
                    if (!snapshot.tripLocked) onSnapshotChange(snapshot.copy(tripName = value.take(100)))
                },
                enabled = !snapshot.tripLocked,
                placeholder = { Text(textFor(language, "trip_hint")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (snapshot.tripLocked) {
                Text(textFor(language, "trip_locked_note"), color = Muted, fontSize = 12.sp)
            } else {
                PrimaryButton(text = textFor(language, "save_trip"), modifier = Modifier.fillMaxWidth()) {
                    val safe = snapshot.tripName.trim().take(100)
                    if (safe.isBlank()) onNotify(textFor(language, "error_trip"))
                    else onSnapshotChange(snapshot.copy(tripName = safe, tripLocked = true))
                }
            }
        }



        SectionCard {
            SectionTitle(textFor(language, "add_expense"))
            InputField(
                label = textFor(language, "expense_name"),
                value = expenseTitle,
                onValueChange = { expenseTitle = cleanText(it, 80) }
            )
            InputField(
                label = textFor(language, "details"),
                value = details,
                onValueChange = { details = cleanText(it, 140) }
            )
            InputField(
                label = textFor(language, "amount"),
                value = amountInput,
                onValueChange = { amountInput = cleanMoney(it) },
                keyboardType = KeyboardType.Decimal
            )

            FieldLabel(textFor(language, "payment_details"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = paymentType == PaymentType.SINGLE,
                    onClick = { paymentTypeName = PaymentType.SINGLE.name; distributionModeName = ""; distributionAmounts = emptyMap() },
                    label = { Text(textFor(language, "single_payment"), fontSize = 11.sp) }
                )
                FilterChip(
                    selected = paymentType == PaymentType.MULTIPLE,
                    onClick = { paymentTypeName = PaymentType.MULTIPLE.name; distributionModeName = ""; distributionAmounts = emptyMap() },
                    label = { Text(textFor(language, "multiple_payment"), fontSize = 11.sp) }
                )
            }

            if (paymentType == PaymentType.SINGLE && snapshot.members.isNotEmpty()) {
                Box {
                    OutlinedButton(onClick = { payerMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), shape = RectangleShape) {
                        Text(if (singlePayer.isBlank()) textFor(language, "select_payer") else singlePayer, modifier = Modifier.weight(1f))
                        Text("⌄")
                    }
                    DropdownMenu(expanded = payerMenuExpanded, onDismissRequest = { payerMenuExpanded = false }) {
                        snapshot.members.forEach { member ->
                            DropdownMenuItem(text = { Text(member) }, onClick = { singlePayer = member; payerMenuExpanded = false })
                        }
                    }
                }
            }
            if (paymentType == PaymentType.MULTIPLE && snapshot.members.isNotEmpty()) {
                FieldLabel(textFor(language, "who_paid"))
                snapshot.members.forEach { member ->
                    MoneyRow(member, multiPayerAmounts[member] ?: "", textFor(language, "paid_amount")) { value ->
                        multiPayerAmounts = multiPayerAmounts + (member to cleanMoney(value))
                    }
                }
                val paidTotal = multiPayerAmounts.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                Text("${textFor(language, "paid")}: ${formatRupees(paidTotal)}", fontSize = 12.sp, color = Muted)
            }

            HorizontalDivider(color = SoftLine)
            FieldLabel(textFor(language, "split_expense"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DistributionButton(
                    selected = distributionMode == DistributionMode.AUTOMATIC,
                    text = textFor(language, "automatic"),
                    modifier = Modifier.weight(1f)
                ) { openDistribution(DistributionMode.AUTOMATIC) }
                DistributionButton(
                    selected = distributionMode == DistributionMode.MANUAL,
                    text = textFor(language, "manual"),
                    modifier = Modifier.weight(1f)
                ) { openDistribution(DistributionMode.MANUAL) }
            }

            if (distributionMode != null && snapshot.members.isNotEmpty()) {
                FieldLabel(textFor(language, "distribution"))
                snapshot.members.forEach { member ->
                    MoneyRow(
                        member,
                        distributionAmounts[member] ?: "",
                        textFor(language, "enter_amount"),
                        readOnly = distributionMode == DistributionMode.AUTOMATIC
                    ) { value -> distributionAmounts = distributionAmounts + (member to cleanMoney(value)) }
                }
                val distTotal = distributionAmounts.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                val target = amountInput.toDoubleOrNull() ?: 0.0
                if (kotlin.math.abs(distTotal - target) > 0.01) {
                    Text(textFor(language, "error_dist_sum"), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }

            PrimaryButton(text = textFor(language, "save_expense"), modifier = Modifier.fillMaxWidth()) { saveExpense() }
        }
        AppFooter()
    }
}

@Composable
internal fun MembersTab(snapshot: AppSnapshot, onSnapshotChange: (AppSnapshot) -> Unit, onNotify: (String) -> Unit) {
    val language = snapshot.language
    var name by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard {
            SectionTitle(textFor(language, "members"))
            Text(textFor(language, "member_count", "count" to snapshot.members.size.toString()), color = Muted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.filterNot(Char::isDigit).take(40) },
                    placeholder = { Text(textFor(language, "add_member_hint")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(text = textFor(language, "add")) {
                    val safe = name.trim()
                    when {
                        safe.isBlank() || safe.none(Char::isLetter) -> onNotify(textFor(language, "error_member"))
                        snapshot.members.any { it.equals(safe, true) } -> onNotify(textFor(language, "error_duplicate"))
                        snapshot.members.size >= MAX_MEMBERS -> onNotify(textFor(language, "error_member_limit"))
                        else -> { onSnapshotChange(snapshot.copy(members = snapshot.members + safe)); name = ""; onNotify("✓ $safe") }
                    }
                }
            }
        }
        SectionCard {
            SectionTitle(textFor(language, "members"))
            if (snapshot.members.isEmpty()) {
                Text(textFor(language, "error_need_member"), color = Muted)
            } else {
                snapshot.members.forEachIndexed { index, member ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}.", color = Muted, modifier = Modifier.width(32.dp))
                        Text(member, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                    if (index != snapshot.members.lastIndex) HorizontalDivider(color = SoftLine)
                }
            }
        }
        AppFooter()
    }
}

@Composable
internal fun SummaryTab(
    snapshot: AppSnapshot,
    summary: TripSummary,
    onExport: () -> Unit,
    onSaveExpenseEdit: (String, String, String) -> Unit,
    onDeleteSelected: (Set<String>) -> Unit,
    onDeleteAll: () -> Unit,
    onNotify: (String) -> Unit
) {
    val language = snapshot.language
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showFullDeleteDialog by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard {
            SectionTitle(textFor(language, "summary"))
            Text(textFor(language, "trip") + ": ${snapshot.tripName.ifBlank { textFor(language, "trip_not_saved") }}", color = Muted, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(textFor(language, "total_expense"), color = Muted, fontSize = 12.sp)
                    Text(formatRupees(summary.totalExpense), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                Text("${summary.expenses.size} ${textFor(language, "expense")}", color = Muted, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedButton(onClick = { showEditDialog = true }, enabled = summary.expenses.isNotEmpty(), shape = RectangleShape, modifier = Modifier.weight(1f)) {
                    Text(textFor(language, "edit_expenses"), fontSize = 11.sp)
                }
                OutlinedButton(onClick = { showDeleteDialog = true }, enabled = summary.expenses.isNotEmpty(), shape = RectangleShape, modifier = Modifier.weight(1f)) {
                    Text(textFor(language, "delete_history"), fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                }
            }
            PrimaryButton(text = textFor(language, "export_pdf"), modifier = Modifier.fillMaxWidth(), enabled = summary.expenses.isNotEmpty() && snapshot.tripLocked, onClick = onExport)
        }

        SectionCard {
            SectionTitle(textFor(language, "expense_history"))
            if (summary.expenses.isEmpty()) {
                Text(textFor(language, "no_expenses"), fontWeight = FontWeight.SemiBold)
                Text(textFor(language, "no_expenses_note"), color = Muted, fontSize = 12.sp)
            } else {
                summary.expenses.forEachIndexed { index, expense ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}. ${expense.title}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(formatRupees(expense.amount), fontWeight = FontWeight.Bold, color = OpenrootBlue)
                        }
                        Text(expense.details, color = Muted, fontSize = 12.sp)
                        val paid = expense.paidBy.entries.joinToString(", ") { "${it.key} ${formatRupees(it.value)}" }
                        Text("${textFor(language, "paid_by")}: $paid", fontSize = 11.sp)
                        val split = expense.distribution.entries.joinToString(", ") { "${it.key} ${formatRupees(it.value)}" }
                        Text("${textFor(language, "split_among")}: $split", fontSize = 11.sp, color = Muted)
                        if (expense.editCount > 0) Text("Edited ${expense.editCount} time(s)", fontSize = 10.sp, color = Muted)
                    }
                    if (index != summary.expenses.lastIndex) HorizontalDivider(color = SoftLine)
                }
            }
        }

        SectionCard {
            SectionTitle(textFor(language, "net_contributions"))
            if (summary.contributions.isEmpty()) Text(textFor(language, "no_expenses"), color = Muted)
            summary.contributions.forEach { person ->
                Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                    Text(person.person, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        TinyMetric(textFor(language, "paid"), formatRupees(person.paid), modifier = Modifier.weight(1f))
                        TinyMetric(textFor(language, "should_pay"), formatRupees(person.shouldPay), modifier = Modifier.weight(1f))
                        TinyMetric(textFor(language, "net_balance"), signedRupees(person.netBalance), valueColor = if (person.netBalance >= 0) Color(0xFF167D4A) else Color(0xFFB42318), modifier = Modifier.weight(1f))
                    }
                }
                if (person != summary.contributions.lastOrNull()) HorizontalDivider(color = SoftLine)
            }
        }

        SectionCard {
            SectionTitle(textFor(language, "settlements"))
            if (summary.settlements.isEmpty()) {
                Text(textFor(language, "all_settled"), color = Color(0xFF167D4A), fontWeight = FontWeight.SemiBold)
            } else {
                summary.settlements.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${textFor(language, "from")}: ${item.from}", fontSize = 12.sp)
                            Text("${textFor(language, "to")}: ${item.to}", fontSize = 12.sp, color = Muted)
                        }
                        Text(formatRupees(item.amount), fontWeight = FontWeight.Bold, color = OpenrootBlue)
                    }
                    if (item != summary.settlements.lastOrNull()) HorizontalDivider(color = SoftLine)
                }
            }
        }
        AppFooter()
    }

    if (showEditDialog) {
        EditExpensesDialog(
            language = language,
            expenses = snapshot.expenses,
            onDismiss = { showEditDialog = false },
            onSave = { id, title, details -> onSaveExpenseEdit(id, title, details) }
        )
    }
    if (showDeleteDialog) {
        DeleteExpensesDialog(
            language = language,
            expenses = snapshot.expenses,
            onDismiss = { showDeleteDialog = false },
            onDelete = { ids -> onDeleteSelected(ids); showDeleteDialog = false },
            onFullDelete = { showDeleteDialog = false; showFullDeleteDialog = true }
        )
    }
    if (showFullDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showFullDeleteDialog = false },
            title = { Text(textFor(language, "confirm_delete")) },
            text = { Text(textFor(language, "delete_warning")) },
            confirmButton = {
                TextButton(onClick = { showFullDeleteDialog = false; onDeleteAll() }) {
                    Text(textFor(language, "full_delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showFullDeleteDialog = false }) { Text(textFor(language, "cancel")) } }
        )
    }
}

@Composable
private fun EditExpensesDialog(
    language: AppLanguage,
    expenses: List<ExpenseRecord>,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var edited by remember(expenses) {
        mutableStateOf(expenses.associate { it.id to (it.title to it.details) })
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(textFor(language, "edit_expenses")) },
        text = {
            Column(Modifier.fillMaxWidth().height(460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                expenses.forEach { expense ->
                    val values = edited[expense.id] ?: (expense.title to expense.details)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(expense.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = values.first,
                            onValueChange = { edited = edited + (expense.id to (it.take(80) to values.second)) },
                            label = { Text(textFor(language, "expense_name")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = values.second,
                            onValueChange = { edited = edited + (expense.id to (values.first to it.take(140))) },
                            label = { Text(textFor(language, "details")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = {
                                val title = cleanText(values.first, 80)
                                val details = cleanText(values.second, 140)
                                if (title.isBlank() || details.isBlank()) return@OutlinedButton
                                onSave(expense.id, title, details)
                            },
                            modifier = Modifier.align(Alignment.End),
                            shape = RectangleShape
                        ) { Text(textFor(language, "save_changes")) }
                    }
                    HorizontalDivider(color = SoftLine)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(textFor(language, "close")) } }
    )
}

@Composable
private fun DeleteExpensesDialog(
    language: AppLanguage,
    expenses: List<ExpenseRecord>,
    onDismiss: () -> Unit,
    onDelete: (Set<String>) -> Unit,
    onFullDelete: () -> Unit
) {
    var selected by remember(expenses) { mutableStateOf(emptySet<String>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(textFor(language, "delete_history")) },
        text = {
            Column(Modifier.fillMaxWidth().height(430.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { selected = expenses.map { it.id }.toSet() }) { Text(textFor(language, "select_all")) }
                    TextButton(onClick = { selected = emptySet() }) { Text(textFor(language, "clear_selection")) }
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    expenses.forEach { expense ->
                        Row(Modifier.fillMaxWidth().clickable {
                            selected = if (expense.id in selected) selected - expense.id else selected + expense.id
                        }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = expense.id in selected, onCheckedChange = { checked ->
                                selected = if (checked) selected + expense.id else selected - expense.id
                            })
                            Column(Modifier.weight(1f)) {
                                Text(expense.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("${expense.details} · ${formatRupees(expense.amount)}", color = Muted, fontSize = 11.sp)
                            }
                        }
                        HorizontalDivider(color = SoftLine)
                    }
                }
                TextButton(onClick = onFullDelete) { Text(textFor(language, "full_delete"), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (selected.isNotEmpty()) onDelete(selected) }) {
                Text("${textFor(language, "delete_selected")} (${selected.size})", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(textFor(language, "cancel")) } }
    )
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(1.dp, SoftLine),
        colors = CardDefaults.cardColors(containerColor = PageWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
}

@Composable
private fun FieldLabel(label: String) {
    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Muted)
}

@Composable
private fun InputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun MoneyRow(
    name: String,
    value: String,
    placeholder: String,
    readOnly: Boolean = false,
    onChange: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder, fontSize = 10.sp) },
            readOnly = readOnly,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(155.dp)
        )
    }
}

@Composable
private fun DistributionButton(selected: Boolean, text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier.height(48.dp), shape = RectangleShape, colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)) {
            Text(text, fontSize = 11.sp)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier.height(48.dp), shape = RectangleShape) {
            Text(text, fontSize = 11.sp, color = Ink)
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.buttonColors(containerColor = OpenrootBlue, contentColor = Color.White)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}

@Composable
private fun TinyMetric(label: String, value: String, valueColor: Color = Ink, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, fontSize = 9.sp, color = Muted)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

private fun cleanText(value: String, limit: Int): String = value
    .filterNot { it.isDigit() || it == '\n' || it == '\r' || it == '\t' }
    .take(limit)

private fun cleanMoney(value: String): String {
    val cleaned = value.filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot < 0) cleaned else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
}

private fun formatRupees(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "₹${formatter.format(amount)}"
}

private fun signedRupees(amount: Double): String = (if (amount < 0) "−" else "+") + formatRupees(kotlin.math.abs(amount))

@Composable
private fun PremiumNavigationBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    language: AppLanguage
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(color = Color(0xFFE3E6EB), thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(62.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MainTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val animatedColor by animateColorAsState(
                    targetValue = if (selected) Color(0xFF4169E1) else Color(0xFF687080),
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    label = "NavColorAnimation"
                )
                val animatedScale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1.0f,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    label = "NavScaleAnimation"
                )
                val animatedIndicatorAlpha by animateFloatAsState(
                    targetValue = if (selected) 1.0f else 0.0f,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    label = "NavIndicatorAlpha"
                )

                val labelKey = when (tab) {
                    MainTab.ADD -> "add_tab"
                    MainTab.SUMMARY -> "summary_tab"
                    MainTab.MEMBERS -> "members_tab"
                }
                val iconText = when (tab) {
                    MainTab.ADD -> "＋"
                    MainTab.SUMMARY -> "▤"
                    MainTab.MEMBERS -> "♙"
                }
                val iconSize = when (tab) {
                    MainTab.ADD -> 22.sp
                    MainTab.SUMMARY -> 18.sp
                    MainTab.MEMBERS -> 20.sp
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    if (animatedIndicatorAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 2.dp, horizontal = 8.dp)
                                .graphicsLayer { alpha = animatedIndicatorAlpha }
                                .background(Color(0xFFEDF2FF), shape = RoundedCornerShape(12.dp))
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                        }
                    ) {
                        Text(
                            text = iconText,
                            fontSize = iconSize,
                            color = animatedColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = textFor(language, labelKey),
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = animatedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-3).dp)
    ) {
        Text(
            text = "© 2026 Secret by Openroot Systems",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Ink,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Text(
            text = "Smart Travel Expense Management System",
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = Muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
