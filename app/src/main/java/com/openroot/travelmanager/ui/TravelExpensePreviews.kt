package com.openroot.travelmanager.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import com.openroot.travelmanager.model.AppLanguage
import com.openroot.travelmanager.model.AppSnapshot
import com.openroot.travelmanager.model.ExpenseCalculator
import com.openroot.travelmanager.model.ExpenseRecord
import com.openroot.travelmanager.model.PaymentType

/**
 * Sample datasets for Compose Previews.
 * These mock snapshots ensure previews render realistic UI states without reading from or
 * writing to device SharedPreferences.
 */
object SamplePreviewData {
    val emptySnapshotEnglish = AppSnapshot(
        tripName = "",
        tripLocked = false,
        members = emptyList(),
        expenses = emptyList(),
        language = AppLanguage.ENGLISH
    )

    val emptySnapshotBengali = AppSnapshot(
        tripName = "",
        tripLocked = false,
        members = emptyList(),
        expenses = emptyList(),
        language = AppLanguage.BENGALI
    )

    val tripWithMembersSnapshot = AppSnapshot(
        tripName = "Manali Adventure 2026",
        tripLocked = true,
        members = listOf("Rahul Sharma", "Priya Verma", "Amit Patel", "Sneha Roy"),
        expenses = emptyList(),
        language = AppLanguage.ENGLISH
    )

    val tripWithExpensesEnglish = AppSnapshot(
        tripName = "Darjeeling Trip 2026",
        tripLocked = true,
        members = listOf("Rahul", "Priya", "Amit", "Sneha"),
        expenses = listOf(
            ExpenseRecord(
                id = "exp-1",
                title = "Hotel Booking",
                details = "3 Nights stay at Mayfair Resort",
                amount = 16000.0,
                paymentType = PaymentType.SINGLE,
                paidBy = mapOf("Rahul" to 16000.0),
                distribution = mapOf("Rahul" to 4000.0, "Priya" to 4000.0, "Amit" to 4000.0, "Sneha" to 4000.0),
                dateMillis = System.currentTimeMillis()
            ),
            ExpenseRecord(
                id = "exp-2",
                title = "Taxi to Tiger Hill",
                details = "Sunrise tour cab fare",
                amount = 3200.0,
                paymentType = PaymentType.SINGLE,
                paidBy = mapOf("Priya" to 3200.0),
                distribution = mapOf("Rahul" to 800.0, "Priya" to 800.0, "Amit" to 800.0, "Sneha" to 800.0),
                dateMillis = System.currentTimeMillis()
            ),
            ExpenseRecord(
                id = "exp-3",
                title = "Glenary's Cafe Dinner",
                details = "Dinner & Bakery items",
                amount = 4800.0,
                paymentType = PaymentType.MULTIPLE,
                paidBy = mapOf("Rahul" to 2400.0, "Amit" to 2400.0),
                distribution = mapOf("Rahul" to 1200.0, "Priya" to 1200.0, "Amit" to 1200.0, "Sneha" to 1200.0),
                dateMillis = System.currentTimeMillis()
            )
        ),
        language = AppLanguage.ENGLISH
    )

    val tripWithExpensesHindi = tripWithExpensesEnglish.copy(
        tripName = "दार्जिलिंग यात्रा 2026",
        language = AppLanguage.HINDI
    )

    val tripWithExpensesBengali = tripWithExpensesEnglish.copy(
        tripName = "দার্জিলিং ট্রিপ ২০২৬",
        language = AppLanguage.BENGALI
    )
}

// -----------------------------------------------------------------------------
// MAIN APPLICATION SCREEN PREVIEWS
// -----------------------------------------------------------------------------

@Preview(
    name = "Main Screen - Empty State (English)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_EmptyState_English() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.emptySnapshotEnglish,
            initialTab = MainTab.ADD
        )
    }
}

@Preview(
    name = "Main Screen - Empty State (Bengali)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_EmptyState_Bengali() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.emptySnapshotBengali,
            initialTab = MainTab.ADD
        )
    }
}

@Preview(
    name = "Main Screen - Add Tab with Members (English)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_AddTab_WithMembers() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.tripWithMembersSnapshot,
            initialTab = MainTab.ADD
        )
    }
}

@Preview(
    name = "Main Screen - Summary Tab (English)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_SummaryTab_English() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.tripWithExpensesEnglish,
            initialTab = MainTab.SUMMARY
        )
    }
}

@Preview(
    name = "Main Screen - Summary Tab (Hindi)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_SummaryTab_Hindi() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.tripWithExpensesHindi,
            initialTab = MainTab.SUMMARY
        )
    }
}

@Preview(
    name = "Main Screen - Summary Tab (Bengali)",
    group = "Main Application",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MainApp_SummaryTab_Bengali() {
    OpenrootTravelExpenseTheme {
        OpenrootTravelExpenseApp(
            initialSnapshot = SamplePreviewData.tripWithExpensesBengali,
            initialTab = MainTab.SUMMARY
        )
    }
}

// -----------------------------------------------------------------------------
// TAB & COMPONENT PREVIEWS
// -----------------------------------------------------------------------------

@Preview(
    name = "Add Expense Tab - Empty State",
    group = "Expense Entry",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_AddExpenseTab_EmptyState() {
    OpenrootTravelExpenseTheme {
        AddExpenseTab(
            snapshot = SamplePreviewData.emptySnapshotEnglish,
            onSnapshotChange = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Add Expense Tab - Locked with Members",
    group = "Expense Entry",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_AddExpenseTab_LockedWithMembers() {
    OpenrootTravelExpenseTheme {
        AddExpenseTab(
            snapshot = SamplePreviewData.tripWithMembersSnapshot,
            onSnapshotChange = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Members Tab - Empty",
    group = "Members",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MembersTab_Empty() {
    OpenrootTravelExpenseTheme {
        MembersTab(
            snapshot = SamplePreviewData.emptySnapshotEnglish,
            onSnapshotChange = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Members Tab - Multiple Members",
    group = "Members",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_MembersTab_MultipleMembers() {
    OpenrootTravelExpenseTheme {
        MembersTab(
            snapshot = SamplePreviewData.tripWithMembersSnapshot,
            onSnapshotChange = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Summary Tab - Empty History",
    group = "Summary & Settlements",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_SummaryTab_EmptyHistory() {
    val snapshot = SamplePreviewData.emptySnapshotEnglish
    val summary = ExpenseCalculator.summarize(snapshot.expenses, snapshot.members, snapshot.tripName)
    OpenrootTravelExpenseTheme {
        SummaryTab(
            snapshot = snapshot,
            summary = summary,
            onExport = {},
            onSaveExpenseEdit = { _, _, _ -> },
            onDeleteSelected = {},
            onDeleteAll = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Summary Tab - Expenses & Settlements (English)",
    group = "Summary & Settlements",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_SummaryTab_WithSettlements_English() {
    val snapshot = SamplePreviewData.tripWithExpensesEnglish
    val summary = ExpenseCalculator.summarize(snapshot.expenses, snapshot.members, snapshot.tripName)
    OpenrootTravelExpenseTheme {
        SummaryTab(
            snapshot = snapshot,
            summary = summary,
            onExport = {},
            onSaveExpenseEdit = { _, _, _ -> },
            onDeleteSelected = {},
            onDeleteAll = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Summary Tab - Expenses & Settlements (Hindi)",
    group = "Summary & Settlements",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_SummaryTab_WithSettlements_Hindi() {
    val snapshot = SamplePreviewData.tripWithExpensesHindi
    val summary = ExpenseCalculator.summarize(snapshot.expenses, snapshot.members, snapshot.tripName)
    OpenrootTravelExpenseTheme {
        SummaryTab(
            snapshot = snapshot,
            summary = summary,
            onExport = {},
            onSaveExpenseEdit = { _, _, _ -> },
            onDeleteSelected = {},
            onDeleteAll = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "Summary Tab - Expenses & Settlements (Bengali)",
    group = "Summary & Settlements",
    showBackground = true,
    device = Devices.PHONE
)
@Composable
fun Preview_SummaryTab_WithSettlements_Bengali() {
    val snapshot = SamplePreviewData.tripWithExpensesBengali
    val summary = ExpenseCalculator.summarize(snapshot.expenses, snapshot.members, snapshot.tripName)
    OpenrootTravelExpenseTheme {
        SummaryTab(
            snapshot = snapshot,
            summary = summary,
            onExport = {},
            onSaveExpenseEdit = { _, _, _ -> },
            onDeleteSelected = {},
            onDeleteAll = {},
            onNotify = {}
        )
    }
}

@Preview(
    name = "App Header - English",
    group = "Components",
    showBackground = true
)
@Composable
fun Preview_AppHeader_English() {
    OpenrootTravelExpenseTheme {
        AppHeader(
            language = AppLanguage.ENGLISH,
            onLanguageChange = {}
        )
    }
}

@Preview(
    name = "App Header - Hindi",
    group = "Components",
    showBackground = true
)
@Composable
fun Preview_AppHeader_Hindi() {
    OpenrootTravelExpenseTheme {
        AppHeader(
            language = AppLanguage.HINDI,
            onLanguageChange = {}
        )
    }
}
