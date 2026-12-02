package com.jfinance.manager

import com.jfinance.manager.backup.BackupValidator

import android.net.Uri
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.asImageBitmap
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.jfinance.manager.backup.TransactionReceiptImageGenerator
import java.io.File
import android.widget.Toast
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.ui.theme.FintechAmberAccent
import com.example.ui.theme.FintechBlueAccent
import com.example.ui.theme.FintechCrimsonAccent
import com.example.ui.theme.FintechEmeraldAccent
import com.example.ui.theme.MyApplicationTheme
import com.jfinance.manager.backup.BackupManager
import com.jfinance.manager.backup.ExcelBackupManager
import com.jfinance.manager.backup.BackupPayload
import com.jfinance.manager.backup.BackupSummary
import com.jfinance.manager.backup.ValidationResult
import com.jfinance.manager.catalogue.FinancialInstitution
import com.jfinance.manager.catalogue.InstitutionCatalogue
import com.jfinance.manager.catalogue.InstitutionLogoBadge
import com.jfinance.manager.catalogue.InstitutionLogoKeyBadge
import com.jfinance.manager.catalogue.InstitutionSelectorDialog
import com.jfinance.manager.catalogue.InstitutionVerificationTag
import com.jfinance.manager.catalogue.LogoVerificationScreen
import com.jfinance.manager.data.AccountEntity
import com.jfinance.manager.data.BudgetEntity
import com.jfinance.manager.data.CategoryEntity
import com.jfinance.manager.data.FinanceDao
import com.jfinance.manager.data.FinanceDatabase
import com.jfinance.manager.data.SplitEntity
import com.jfinance.manager.data.TransactionEntity
import com.jfinance.manager.data.maskAccountNumber
import com.jfinance.manager.debt.DebtScreen
import com.jfinance.manager.recurring.RecurringScheduler
import com.jfinance.manager.recurring.RecurringWorkScheduler
import com.jfinance.manager.recurring.RecurringTransactionsScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val dao = FinanceDatabase.get(this).financeDao()
        RecurringWorkScheduler.ensureScheduled(this)
        setContent {
            val preferences = remember {
                getSharedPreferences("my_worth_preferences", MODE_PRIVATE)
            }
            val savedTheme = preferences.getString("theme_mode", "system") ?: "system"
            var isDarkThemeUserOverride by remember {
                mutableStateOf<Boolean?>(when (savedTheme) {
                    "dark" -> true
                    "light" -> false
                    else -> null
                })
            }
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = isDarkThemeUserOverride ?: systemDark

            MyApplicationTheme(darkTheme = effectiveDark) {
                FinanceApp(
                    dao = dao,
                    scope = lifecycleScope,
                    isDarkTheme = effectiveDark,
                    onToggleTheme = {
                        val next = !effectiveDark
                        isDarkThemeUserOverride = next
                        preferences.edit().putString("theme_mode", if (next) "dark" else "light").apply()
                    }
                )
            }
        }
    }
}

enum class Tab(val label: String) {
    Overview("Home"),
    Accounts("Accounts"),
    Transactions("Activity"),
    Reconcile("Reconcile"),
    Reports("Reports"),
    Settings("More")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp(
    dao: FinanceDao,
    scope: CoroutineScope,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {}
) {
    val appContext = LocalContext.current
    val appPreferences = remember(appContext) {
        appContext.getSharedPreferences("my_worth_preferences", android.content.Context.MODE_PRIVATE)
    }
    var tab by remember { mutableStateOf(Tab.Overview) }
    var hideBalances by remember { mutableStateOf(appPreferences.getBoolean("hide_balances", false)) }

    val accounts by dao.observeAccounts().collectAsStateWithLifecycle(emptyList())
    val categories by dao.observeCategories().collectAsStateWithLifecycle(emptyList())
    val txs by dao.observeTransactions().collectAsStateWithLifecycle(emptyList())
    val budgets by dao.observeBudgets().collectAsStateWithLifecycle(emptyList())
    val splits by dao.observeAllSplits().collectAsStateWithLifecycle(emptyList())

    var quickActionType by remember { mutableStateOf<String?>(null) }
    var showLogoVerificationScreen by remember { mutableStateOf(false) }
    var showRecurringScreen by remember { mutableStateOf(false) }
    var showDebtScreen by remember { mutableStateOf(false) }

    if (showLogoVerificationScreen) {
        BackHandler { showLogoVerificationScreen = false }
        LogoVerificationScreen(
            onBack = { showLogoVerificationScreen = false }
        )
    } else if (showRecurringScreen) {
        BackHandler { showRecurringScreen = false }
        RecurringTransactionsScreen(
            dao = dao,
            scope = scope,
            accounts = accounts,
            categories = categories,
            hideBalances = hideBalances,
            onBack = { showRecurringScreen = false }
        )
    } else if (showDebtScreen) {
        BackHandler { showDebtScreen = false }
        DebtScreen(
            dao = dao,
            scope = scope,
            accounts = accounts,
            hideBalances = hideBalances,
            onBack = { showDebtScreen = false }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "My Worth",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (tab) {
                                    Tab.Overview -> "Your financial overview"
                                    Tab.Accounts -> "Your accounts"
                                    Tab.Transactions -> "Your activity"
                                    Tab.Reconcile -> "Balance reconciliation"
                                    Tab.Reports -> "Reports & analytics"
                                    Tab.Settings -> "Settings & preferences"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                hideBalances = !hideBalances
                                appPreferences.edit().putBoolean("hide_balances", hideBalances).apply()
                            },
                            modifier = Modifier.testTag("privacy_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (hideBalances) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (hideBalances) "Show Balances" else "Hide Balances",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                val navigationTabs = listOf(
                    Tab.Overview,
                    Tab.Accounts,
                    Tab.Transactions,
                    Tab.Reconcile,
                    Tab.Settings
                )
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        modifier = Modifier.height(72.dp).clip(CircleShape).testTag("bottom_nav_bar")
                    ) {
                    navigationTabs.forEach { item ->
                        NavigationBarItem(
                            selected = tab == item || (item == Tab.Settings && tab == Tab.Reports),
                            onClick = { tab = item },
                            icon = {
                                when (item) {
                                    Tab.Overview -> Icon(Icons.Default.PieChart, contentDescription = "Home")
                                    Tab.Accounts -> Icon(Icons.Default.AccountBalance, contentDescription = "Accounts")
                                    Tab.Transactions -> Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Activity")
                                    Tab.Reconcile -> Icon(Icons.Default.SwapHoriz, contentDescription = "Reconcile")
                                    Tab.Settings -> Icon(Icons.Default.Settings, contentDescription = "More")
                                    else -> Unit
                                }
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (tab == item) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_${item.name.lowercase()}")
                        )
                    }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                when (tab) {
                    Tab.Overview -> OverviewScreen(
                        accounts = accounts,
                        txs = txs,
                        budgets = budgets,
                        splits = splits,
                        categories = categories,
                        hideBalances = hideBalances,
                        onNavigateToTab = { tab = it },
                        onTriggerQuickAction = { quickActionType = it },
                        onOpenRecurring = { showRecurringScreen = true },
                        onOpenDebt = { showDebtScreen = true }
                    )

                    Tab.Accounts -> AccountsScreen(
                        accounts = accounts,
                        txs = txs,
                        scope = scope,
                        dao = dao,
                        hideBalances = hideBalances
                    )

                    Tab.Transactions -> TransactionsScreen(
                        accounts = accounts,
                        cats = categories,
                        txs = txs,
                        splits = splits,
                        scope = scope,
                        dao = dao,
                        hideBalances = hideBalances,
                        isDarkTheme = isDarkTheme,
                        initialQuickAction = quickActionType,
                        onClearQuickAction = { quickActionType = null }
                    )

                    Tab.Reconcile -> ReconciliationScreen(
                        accounts = accounts,
                        txs = txs,
                        hideBalances = hideBalances
                    )

                    Tab.Reports -> ReportsScreen(
                        accounts = accounts,
                        cats = categories,
                        txs = txs,
                        budgets = budgets,
                        splits = splits,
                        scope = scope,
                        dao = dao,
                        hideBalances = hideBalances
                    )

                    Tab.Settings -> SettingsScreen(
                        dao = dao,
                        scope = scope,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        hideBalances = hideBalances,
                        onToggleHideBalances = {
                            hideBalances = !hideBalances
                            appPreferences.edit().putBoolean("hide_balances", hideBalances).apply()
                        },
                        accountsCount = accounts.size,
                        txsCount = txs.size,
                        categories = categories,
                        onOpenLogoVerification = { showLogoVerificationScreen = true },
                        onOpenRecurring = { showRecurringScreen = true },
                        onOpenDebt = { showDebtScreen = true },
                        onOpenReports = { tab = Tab.Reports }
                    )
                }
            }
        }
    }
}

@Composable
fun ReconciliationScreen(
    accounts: List<AccountEntity>,
    txs: List<TransactionEntity>,
    hideBalances: Boolean
) {
    var selectedAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Bank", "Wallet", "Cash", "Credit Card")
    val filteredAccounts = accounts.filter { account ->
        when (selectedFilter) {
            "Bank" -> account.type.contains("bank", ignoreCase = true) ||
                    account.type.contains("current", ignoreCase = true) ||
                    account.type.contains("savings", ignoreCase = true)
            "Wallet" -> account.type.contains("wallet", ignoreCase = true) ||
                    account.name.contains("JazzCash", ignoreCase = true) ||
                    account.name.contains("Easypaisa", ignoreCase = true)
            "Cash" -> account.type.contains("cash", ignoreCase = true)
            "Credit Card" -> account.type.equals("Credit Card", ignoreCase = true)
            else -> true
        }
    }
    val totalAccounts = accounts.size
    val totalAssets = accounts.filterNot { it.type.equals("Credit Card", true) }
        .sumOf { accountBalance(it, txs) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "Reconciliation",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Compare recorded balances with your latest bank, wallet or cash statement.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ACCOUNTS TO CHECK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                Text(totalAccounts.toString(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (hideBalances) "Balances are hidden" else "Tracked asset balances: ${"PKR %,.2f".format(totalAssets)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Choose an account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        if (filteredAccounts.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Text(
                    text = if (accounts.isEmpty()) "No accounts yet. Add an account before reconciling." else "No accounts match this filter.",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            filteredAccounts.forEach { account ->
                val balance = accountBalance(account, txs)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InstitutionLogoBadge(institution = InstitutionCatalogue.getByKey(account.logoKey), size = 42.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(account.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(account.type, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (hideBalances) "••••••" else "${account.currency} %,.2f".format(balance),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            maskAccountNumber(account.accountNumber)?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        OutlinedButton(onClick = { selectedAccount = account }, shape = CircleShape) {
                            Text("Compare")
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
        ) {
            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "This comparison does not change account balances or edit transaction history. Any difference must be investigated and corrected through the appropriate transaction entry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    selectedAccount?.let { account ->
        ReconcileDialog(
            account = account,
            appBalance = accountBalance(account, txs),
            close = { selectedAccount = null }
        )
    }
}

// -------------------------------------------------------------
// Helper Calculation Functions
// -------------------------------------------------------------
fun creditCardUsed(a: AccountEntity, txs: List<TransactionEntity>): Double {
    if (!a.type.equals("Credit Card", ignoreCase = true)) return 0.0
    var used = a.openingLimitUsed
    txs.forEach { t ->
        when (t.transactionType) {
            "Expense" -> if (t.accountId == a.id) used += t.amount
            "Income" -> if (t.accountId == a.id) used -= t.amount
            "Transfer" -> {
                if (t.accountId == a.id) used += t.amount
                if (t.destinationAccountId == a.id) used -= t.amount
            }
        }
    }
    return used.coerceAtLeast(0.0)
}

fun accountBalance(a: AccountEntity, txs: List<TransactionEntity>): Double {
    var b = a.openingBalance
    txs.forEach { t ->
        when (t.transactionType) {
            "Income" -> if (t.accountId == a.id) b += t.amount
            "Expense" -> if (t.accountId == a.id) b -= t.amount
            "Transfer" -> {
                if (t.accountId == a.id) b -= t.amount
                if (t.destinationAccountId == a.id) b += t.amount
            }
        }
    }
    return b
}

data class AccountLedgerEntry(
    val transaction: TransactionEntity,
    val signedAmount: Double,
    val runningBalance: Double
)

/** Builds an account-only ledger. Untracked transactions are intentionally excluded. */
fun buildAccountLedger(account: AccountEntity, transactions: List<TransactionEntity>): List<AccountLedgerEntry> {
    var running = account.openingBalance
    return transactions.asSequence()
        .filter { tx ->
            (tx.accountId == account.id && tx.transactionType in listOf("Income", "Expense", "Transfer")) ||
                (tx.transactionType == "Transfer" && tx.destinationAccountId == account.id)
        }
        .sortedBy { it.dateMillis }
        .map { tx ->
            val incoming = (tx.transactionType == "Income" && tx.accountId == account.id) ||
                (tx.transactionType == "Transfer" && tx.destinationAccountId == account.id)
            val outgoing = (tx.transactionType == "Expense" && tx.accountId == account.id) ||
                (tx.transactionType == "Transfer" && tx.accountId == account.id)
            val signed = when { incoming -> tx.amount; outgoing -> -tx.amount; else -> 0.0 }
            running += signed
            AccountLedgerEntry(tx, signed, running)
        }.toList()
}

fun formatAmount(amount: Double, currency: String = "PKR", hide: Boolean = false): String {
    if (hide) return "$currency ••••••"
    return "$currency %,.2f".format(amount)
}

@Deprecated("Legacy helper preserved for backward compatibility. UI uses verified official assets.")
fun brandIcon(key: String): String = when (key.lowercase()) {
    "meezan" -> "🟢"
    "hbl" -> "🔵"
    "ubl" -> "🔷"
    "jazzcash" -> "📱"
    "easypaisa" -> "🟩"
    "sadapay" -> "🟨"
    "nayapay" -> "🟣"
    else -> "🏦"
}

// -------------------------------------------------------------
// PART 2: DASHBOARD / OVERVIEW SCREEN
// -------------------------------------------------------------
@Composable
fun OverviewScreen(
    accounts: List<AccountEntity>,
    txs: List<TransactionEntity>,
    budgets: List<BudgetEntity>,
    splits: List<SplitEntity>,
    categories: List<CategoryEntity>,
    hideBalances: Boolean,
    onNavigateToTab: (Tab) -> Unit,
    onTriggerQuickAction: (String) -> Unit,
    onOpenRecurring: () -> Unit = {},
    onOpenDebt: () -> Unit = {}
) {
    val cashAccounts = accounts.filterNot { it.type.equals("Credit Card", ignoreCase = true) }
    val creditCards = accounts.filter { it.type.equals("Credit Card", ignoreCase = true) }
    val liquidBalance = cashAccounts.sumOf { accountBalance(it, txs) }
    val cardLiability = creditCards.sumOf { creditCardUsed(it, txs) }
    val netAccountBalance = liquidBalance - cardLiability

    val monthStart = YearMonth.now().atDay(1)
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val monthTxs = txs.filter { it.dateMillis >= monthStart }
    val monthIncome = monthTxs.filter { it.transactionType == "Income" }.sumOf { it.amount }
    val monthExpense = monthTxs.filter { it.transactionType == "Expense" }.sumOf { it.amount }
    val monthNet = monthIncome - monthExpense
    val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    val recentTransactions = txs.sortedByDescending { it.dateMillis }.take(5)
    val greeting = when (java.time.LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Welcome back"
    }

    // Daily cumulative income less expenses gives a real, transaction-derived cash-flow trend.
    val trendValues = run {
        val today = java.time.LocalDate.now()
        val firstDay = today.withDayOfMonth(1)
        val dailyNet = monthTxs.groupBy {
            Date(it.dateMillis).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        }.mapValues { (_, dayTransactions) ->
            dayTransactions.filter { it.transactionType == "Income" }.sumOf { it.amount } -
                dayTransactions.filter { it.transactionType == "Expense" }.sumOf { it.amount }
        }
        var running = 0.0
        (0 until today.dayOfMonth).map { offset ->
            val day = firstDay.plusDays(offset.toLong())
            running += dailyNet[day] ?: 0.0
            running
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Your financial overview · $monthLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Net account balance card. Credit-card utilization is treated as a liability,
        // not as available credit or an asset.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("NET ACCOUNT BALANCE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                        Text("PKR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "${accounts.size} active ${if (accounts.size == 1) "account" else "accounts"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatAmount(netAccountBalance, "PKR", hideBalances),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cash & bank ${formatAmount(liquidBalance, "PKR", hideBalances)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (creditCards.isNotEmpty()) {
                        Text("Card used ${formatAmount(cardLiability, "PKR", hideBalances)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Monthly cash-flow trend", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val trendLineColor = MaterialTheme.colorScheme.onSurface
                Canvas(Modifier.fillMaxWidth().height(76.dp)) {
                    if (trendValues.size >= 2) {
                        val minValue = trendValues.minOrNull() ?: 0.0
                        val maxValue = trendValues.maxOrNull() ?: 0.0
                        val range = (maxValue - minValue).takeIf { it > 0.0 } ?: 1.0
                        val points = trendValues.mapIndexed { index, value ->
                            Offset(
                                x = size.width * index / (trendValues.size - 1).toFloat(),
                                y = size.height - (((value - minValue) / range).toFloat() * (size.height - 10.dp.toPx())) - 5.dp.toPx()
                            )
                        }
                        points.zipWithNext().forEach { (a, b) ->
                            drawLine(trendLineColor, a, b, strokeWidth = 2.5.dp.toPx())
                        }
                        points.lastOrNull()?.let { point ->
                            drawCircle(trendLineColor, radius = 4.dp.toPx(), center = point)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1 ${SimpleDateFormat("MMM", Locale.getDefault()).format(Date())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.ArrowUpward, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Monthly income", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatAmount(monthIncome, "PKR", hideBalances), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(monthLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Card(
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.ArrowDownward, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Monthly expenses", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatAmount(monthExpense, "PKR", hideBalances), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("Net ${formatAmount(monthNet, "PKR", hideBalances)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Quick actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onTriggerQuickAction("Income"); onNavigateToTab(Tab.Transactions) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("quick_action_income"),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.Add, null, Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("Income", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onTriggerQuickAction("Expense"); onNavigateToTab(Tab.Transactions) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("quick_action_expense"),
                    shape = CircleShape, contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.ArrowDownward, null, Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("Expense", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { onTriggerQuickAction("Transfer"); onNavigateToTab(Tab.Transactions) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("quick_action_transfer"),
                    shape = CircleShape, contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.SwapHoriz, null, Modifier.size(17.dp)); Spacer(Modifier.width(4.dp)); Text("Transfer", fontWeight = FontWeight.SemiBold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenRecurring, modifier = Modifier.weight(1f), shape = CircleShape) {
                    Icon(Icons.Default.Repeat, null, Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("Recurring")
                }
                OutlinedButton(onClick = onOpenDebt, modifier = Modifier.weight(1f), shape = CircleShape) {
                    Icon(Icons.Default.Handshake, null, Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("Borrow & Lend")
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Accounts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onNavigateToTab(Tab.Accounts) }) {
                Text("View all (${accounts.size})")
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(15.dp))
            }
        }
        if (accounts.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AccountBalanceWallet, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("No accounts yet", fontWeight = FontWeight.SemiBold)
                    Text("Add a bank account, wallet or cash account to see your balances here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { onNavigateToTab(Tab.Accounts) }) { Text("Add account") }
                }
            }
        } else {
            accounts.take(4).forEach { account ->
                val institution = InstitutionCatalogue.getByKey(account.logoKey)
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateToTab(Tab.Accounts) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                            InstitutionLogoBadge(institution = institution, size = 42.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(account.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${institution.shortName} · ${account.type}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                maskAccountNumber(account.accountNumber)?.let { masked ->
                                    Text(masked, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(formatAmount(accountBalance(account, txs), account.currency, hideBalances), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Recent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { onNavigateToTab(Tab.Transactions) }) { Text("See all") }
        }
        if (recentTransactions.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Text("Your income, expenses and transfers will appear here.", Modifier.padding(18.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                    recentTransactions.forEachIndexed { index, transaction ->
                        val source = accounts.firstOrNull { it.id == transaction.accountId }
                        val destination = accounts.firstOrNull { it.id == transaction.destinationAccountId }
                        val prefix = when (transaction.transactionType) { "Income" -> "+"; "Expense" -> "−"; else -> "↔" }
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InstitutionLogoKeyBadge(source?.logoKey, size = 38.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(transaction.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (transaction.transactionType == "Transfer") "${source?.name ?: "Account"} → ${destination?.name ?: "Destination"}"
                                    else "${transaction.transactionType} · ${source?.name ?: "Cash"}",
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text("$prefix ${formatAmount(transaction.amount, "PKR", hideBalances)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        if (index != recentTransactions.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

// -------------------------------------------------------------
// RESTICKED / CANVAS FINANCIAL CHART
// -------------------------------------------------------------
@Composable
fun FintechCashflowChart(
    income: Float,
    expense: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxVal = maxOf(income, expense, 1f)
        val barWidth = size.width * 0.38f
        val maxBarHeight = size.height * 0.82f
        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

        // Background subtle grid baseline
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(0f, size.height - 4f),
            end = Offset(size.width, size.height - 4f),
            strokeWidth = 2f
        )

        // Income Bar
        val incHeight = (income / maxVal) * maxBarHeight
        val incX = size.width * 0.08f
        val incY = (size.height - 4f) - incHeight
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(FintechEmeraldAccent, Color(0xFF059669))
            ),
            topLeft = Offset(incX, incY),
            size = Size(barWidth, incHeight),
            cornerRadius = corner
        )

        // Expense Bar
        val expHeight = (expense / maxVal) * maxBarHeight
        val expX = size.width * 0.54f
        val expY = (size.height - 4f) - expHeight
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(FintechCrimsonAccent, Color(0xFFDC2626))
            ),
            topLeft = Offset(expX, expY),
            size = Size(barWidth, expHeight),
            cornerRadius = corner
        )
    }
}

// -------------------------------------------------------------
// PART 2: ACCOUNTS SCREEN
// -------------------------------------------------------------
@Composable
fun AccountsScreen(
    accounts: List<AccountEntity>,
    txs: List<TransactionEntity>,
    scope: CoroutineScope,
    dao: FinanceDao,
    hideBalances: Boolean
) {
    var showAccountDialog by remember { mutableStateOf(false) }
    var accountToEdit by remember { mutableStateOf<AccountEntity?>(null) }
    var accountToDelete by remember { mutableStateOf<AccountEntity?>(null) }
    var reconcileAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var accountForLedger by remember { mutableStateOf<AccountEntity?>(null) }
    var accountCategoryFilter by remember { mutableStateOf("All") }

    val cashAccounts = accounts.filterNot { it.type.equals("Credit Card", ignoreCase = true) }
    val totalBalance = cashAccounts.sumOf { accountBalance(it, txs) }
    val creditCards = accounts.filter { it.type.equals("Credit Card", ignoreCase = true) }
    val totalAvailableCredit = creditCards.sumOf { accountBalance(it, txs) }
    val totalUsedCredit = creditCards.sumOf { creditCardUsed(it, txs) }

    accountForLedger?.let { selected ->
        AccountLedgerScreen(
            account = accounts.firstOrNull { it.id == selected.id } ?: selected,
            transactions = txs,
            categories = emptyList(),
            hideBalances = hideBalances,
            onBack = { accountForLedger = null }
        )
        return
    }

    val filterOptions = listOf("All", "Current", "Savings", "Wallet", "Cash", "Credit Card")
    val accountGroupLabel: (AccountEntity) -> String = { account ->
        when {
            account.type.equals("Credit Card", ignoreCase = true) -> "Credit cards"
            account.type.contains("Wallet", ignoreCase = true) || account.type.contains("Mobile", ignoreCase = true) -> "Digital wallets"
            account.type.contains("Cash", ignoreCase = true) -> "Cash accounts"
            else -> "Bank accounts"
        }
    }
    val groupOrder = mapOf("Bank accounts" to 0, "Digital wallets" to 1, "Cash accounts" to 2, "Credit cards" to 3)
    val filteredAccounts = accounts.filter { acc ->
        when (accountCategoryFilter) {
            "Current" -> acc.type.contains("Current", ignoreCase = true)
            "Savings" -> acc.type.contains("Savings", ignoreCase = true)
            "Wallet" -> acc.type.contains("Wallet", ignoreCase = true) || acc.type.contains("Mobile", ignoreCase = true)
            "Cash" -> acc.type.contains("Cash", ignoreCase = true)
            "Credit Card" -> acc.type.equals("Credit Card", ignoreCase = true)
            else -> true
        }
    }.sortedBy { groupOrder[accountGroupLabel(it)] ?: 4 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Accounts",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your money, in one place",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        accountToEdit = null
                        showAccountDialog = true
                    },
                    modifier = Modifier.testTag("add_account_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add account", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Add")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "NET ACCOUNT POSITION",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                            )
                            Text(
                                formatAmount(totalBalance - totalUsedCredit, "PKR", hideBalances),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Box(
                            modifier = Modifier.size(46.dp).background(
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                                CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("ACCOUNTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.68f))
                            Text(accounts.size.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("AVAILABLE CREDIT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.68f))
                            Text(formatAmount(totalAvailableCredit, "PKR", hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    if (creditCards.isNotEmpty()) {
                        Text(
                            text = "Credit used: ${formatAmount(totalUsedCredit, "PKR", hideBalances)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Masking & safety", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Account numbers stay masked in this list. Your transaction and ledger history remains linked to each account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your accounts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${filteredAccounts.size} shown",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    filterOptions.forEach { option ->
                        FilterChip(
                            selected = accountCategoryFilter == option,
                            onClick = { accountCategoryFilter = option },
                            label = { Text(option) }
                        )
                    }
                }
            }
        }

        if (filteredAccounts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            modifier = Modifier.size(42.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            if (accounts.isEmpty()) "No accounts yet" else "No accounts in this category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            if (accounts.isEmpty()) "Add a bank account, mobile wallet or cash account to get started." else "Choose another account type or add a new account.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (accounts.isEmpty()) {
                            Button(onClick = {
                                accountToEdit = null
                                showAccountDialog = true
                            }) { Text("Add your first account") }
                        }
                    }
                }
            }
        } else {
            items(filteredAccounts, key = { it.id }) { acc ->
                val institution = InstitutionCatalogue.getByKey(acc.logoKey)
                val balance = accountBalance(acc, txs)
                val isCreditCard = acc.type.equals("Credit Card", ignoreCase = true)
                val maskedAccount = maskAccountNumber(acc.accountNumber)
                val groupLabel = accountGroupLabel(acc)
                val isFirstInGroup = filteredAccounts.firstOrNull { accountGroupLabel(it) == groupLabel }?.id == acc.id

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isFirstInGroup) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(groupLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                filteredAccounts.count { accountGroupLabel(it) == groupLabel }.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            InstitutionLogoBadge(institution = institution, size = 48.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    acc.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${institution.shortName}  •  ${acc.type}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (maskedAccount != null) {
                                    Text(
                                        maskedAccount,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    formatAmount(balance, acc.currency, hideBalances),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    if (isCreditCard) "Available" else "Current balance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isCreditCard) {
                            val used = creditCardUsed(acc, txs)
                            val totalLimit = acc.openingBalance + acc.openingLimitUsed
                            val usedFraction = if (totalLimit > 0.0) (used / totalLimit).toFloat().coerceIn(0f, 1f) else 0f
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Credit used", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatAmount(used, acc.currency, hideBalances), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                }
                                LinearProgressIndicator(
                                    progress = { usedFraction },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(20.dp)),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Outstanding", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatAmount(used, acc.currency, hideBalances), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Available credit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatAmount(balance, acc.currency, hideBalances), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        } else if (acc.type.contains("Cash", ignoreCase = true) && maskedAccount == null) {
                            Text(
                                "No institutional account number required",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (acc.note.isNotBlank()) {
                            Text(
                                acc.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { accountForLedger = acc }) {
                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Account ledger", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ledger")
                            }
                            TextButton(
                                onClick = { reconcileAccount = acc },
                                modifier = Modifier.testTag("reconcile_button_${acc.id}")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reconcile")
                            }
                            TextButton(
                                onClick = {
                                    accountToEdit = acc
                                    showAccountDialog = true
                                },
                                modifier = Modifier.testTag("edit_button_${acc.id}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit")
                            }
                            IconButton(
                                onClick = { accountToDelete = acc },
                                modifier = Modifier.testTag("delete_button_${acc.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                }
            }
        }
    }

    if (showAccountDialog) {
        AccountDialog(
            accounts = accounts,
            accountToEdit = accountToEdit,
            close = { showAccountDialog = false },
            save = { id, name, type, openingBal, openingUsed, currency, logoKey, note, accountNumber ->
                scope.launch {
                    if (id == 0L) {
                        dao.insertAccount(
                            AccountEntity(
                                name = name,
                                type = type,
                                openingBalance = openingBal,
                                openingLimitUsed = openingUsed,
                                currency = currency,
                                logoKey = logoKey,
                                note = note,
                                accountNumber = accountNumber
                            )
                        )
                    } else {
                        dao.updateAccount(
                            AccountEntity(
                                id = id,
                                name = name,
                                type = type,
                                openingBalance = openingBal,
                                openingLimitUsed = openingUsed,
                                currency = currency,
                                logoKey = logoKey,
                                note = note,
                                accountNumber = accountNumber
                            )
                        )
                    }
                }
                showAccountDialog = false
            }
        )
    }

    accountToDelete?.let { acc ->
        AlertDialog(
            onDismissRequest = { accountToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text("Delete ${acc.name}?")
                }
            },
            text = {
                Text("Are you sure you want to remove this account? All associated transaction and split history will be safely preserved in your ledger.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = acc.id
                        accountToDelete = null
                        scope.launch { dao.safeDeleteAccount(id) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) { Text("Confirm Delete") }
            },
            dismissButton = { TextButton(onClick = { accountToDelete = null }) { Text("Cancel") } }
        )
    }

    reconcileAccount?.let { acc ->
        ReconcileDialog(
            account = acc,
            appBalance = accountBalance(acc, txs),
            close = { reconcileAccount = null }
        )
    }
}

@Composable
fun AccountLedgerScreen(
    account: AccountEntity,
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    hideBalances: Boolean,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val entries = buildAccountLedger(account, transactions)
    val currentBalance = entries.lastOrNull()?.runningBalance ?: account.openingBalance
    val filtered = entries.filter { entry ->
        val tx = entry.transaction
        val signed = entry.signedAmount
        (filter == "All" || (filter == "Money In" && signed > 0) || (filter == "Money Out" && signed < 0)) &&
            (query.isBlank() || tx.title.contains(query, true) || tx.note.contains(query, true) || tx.amount.toString().contains(query))
    }.asReversed()
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Column(Modifier.weight(1f)) {
                Text("${account.name} Ledger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${account.type} • ${account.currency}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val maskedAcc = maskAccountNumber(account.accountNumber)
                if (maskedAcc != null) {
                    Text(
                        text = maskedAcc,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            InstitutionLogoKeyBadge(account.logoKey, size = 42.dp)
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Current balance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatAmount(currentBalance, account.currency, hideBalances), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Opening balance: ${formatAmount(account.openingBalance, account.currency, hideBalances)}", style = MaterialTheme.typography.bodySmall)
                val moneyIn = entries.filter { it.signedAmount > 0 }.sumOf { it.signedAmount }
                val moneyOut = -entries.filter { it.signedAmount < 0 }.sumOf { it.signedAmount }
                Text("Received ${formatAmount(moneyIn, account.currency, hideBalances)}  •  Spent ${formatAmount(moneyOut, account.currency, hideBalances)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search this account") }, singleLine = true,
                    shape = RoundedCornerShape(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All", "Money In", "Money Out").forEach { option ->
                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option) })
            }
        }
        Text("Opening balance  ${formatAmount(account.openingBalance, account.currency, hideBalances)}", style = MaterialTheme.typography.labelMedium)
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("No account activity found") }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filtered, key = { it.transaction.id }) { entry ->
                    val tx = entry.transaction
                    val signed = entry.signedAmount
                    val balance = entry.runningBalance
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(tx.title, fontWeight = FontWeight.SemiBold)
                                Text("${tx.transactionType} • ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(tx.dateMillis))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${if (signed > 0) "+" else "−"}${formatAmount(kotlin.math.abs(signed), account.currency, hideBalances)}", color = if (signed >= 0) FintechEmeraldAccent else FintechCrimsonAccent, fontWeight = FontWeight.Bold)
                                Text("Balance ${formatAmount(balance, account.currency, hideBalances)}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReconcileDialog(account: AccountEntity, appBalance: Double, close: () -> Unit) {
    var actual by remember { mutableStateOf("") }
    val real = actual.trim().replace(",", "").toDoubleOrNull()
    val valid = real != null && real.isFinite() && real >= 0.0
    val difference = if (valid) real!! - appBalance else null
    val balanced = difference != null && abs(difference) < 0.01

    AlertDialog(
        onDismissRequest = close,
        title = { Text("Compare ${account.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("APP BALANCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${account.currency} %,.2f".format(appBalance),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = actual,
                    onValueChange = { actual = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text("Statement balance (${account.currency})") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp)
                )
                if (actual.isNotBlank() && !valid) {
                    Text("Enter a valid non-negative amount.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (difference != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("DIFFERENCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${account.currency} %,.2f".format(abs(difference)),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            balanced -> "Balances match"
                            difference > 0 -> "Statement is higher than the app balance"
                            else -> "Statement is lower than the app balance"
                        },
                        color = if (balanced) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    "This is a comparison only. It will not adjust balances or mark transactions as reconciled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Close") } }
    )
}

@Composable
fun AccountDialog(
    accounts: List<AccountEntity>,
    accountToEdit: AccountEntity? = null,
    close: () -> Unit,
    save: (Long, String, String, Double, Double, String, String, String, String?) -> Unit
) {
    var selectedInstitution by remember {
        mutableStateOf(InstitutionCatalogue.getByKey(accountToEdit?.logoKey ?: "meezan"))
    }
    var nickname by remember {
        mutableStateOf(accountToEdit?.name ?: "${selectedInstitution.shortName} Account")
    }
    var type by remember {
        mutableStateOf(accountToEdit?.type ?: "Current Account")
    }
    var currency by remember {
        mutableStateOf(accountToEdit?.currency ?: "PKR")
    }
    var openingBal by remember {
        mutableStateOf(accountToEdit?.openingBalance?.toString() ?: "0")
    }
    var openingUsed by remember { mutableStateOf(accountToEdit?.openingLimitUsed?.toString() ?: "0") }
    var note by remember {
        mutableStateOf(accountToEdit?.note ?: "")
    }
    var accountNumber by remember { mutableStateOf(accountToEdit?.accountNumber ?: "") }
    var accountValidationError by remember { mutableStateOf<String?>(null) }

    var showInstitutionSelector by remember { mutableStateOf(false) }

    val accountTypes = listOf(
        "Current Account", "Savings Account", "Asaan Account", "Salary Account",
        "Business Account", "Mobile Wallet", "Fixed Deposit", "Credit Card", "Cash Reserve", "Other"
    )

    val currencies = listOf("PKR", "USD", "EUR", "GBP", "AED", "SAR")

    AlertDialog(
        onDismissRequest = close,
        title = {
            Text(if (accountToEdit == null) "Add Financial Account" else "Edit Account")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Institution Card Selector
                Text("Financial Institution", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showInstitutionSelector = true },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InstitutionLogoBadge(institution = selectedInstitution, size = 42.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(selectedInstitution.shortName, fontWeight = FontWeight.Bold)
                                InstitutionVerificationTag(isVerified = selectedInstitution.hasVerifiedLogo)
                            }
                            Text(
                                text = selectedInstitution.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = { showInstitutionSelector = true }) {
                            Text("Change")
                        }
                    }
                }

                // Nickname
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Account Nickname / Name") },
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("account_nickname_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp)
                )

                // Account Type
                Text("Account Type", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    accountTypes.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t) }
                        )
                    }
                }

                // Currency Selector
                Text("Currency", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    currencies.forEach { cur ->
                        FilterChip(
                            selected = currency == cur,
                            onClick = { currency = cur },
                            label = { Text(cur) }
                        )
                    }
                }

                // Credit cards track unused limit and outstanding debt separately.
                if (type == "Credit Card") {
                    OutlinedTextField(
                        value = openingBal,
                        onValueChange = { openingBal = it },
                        label = { Text("Available Limit ($currency)") },
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("account_available_limit_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp)
                    )
                    OutlinedTextField(
                        value = openingUsed,
                        onValueChange = { openingUsed = it },
                        label = { Text("Limit Used / Outstanding Debt ($currency)") },
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("account_limit_used_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp)
                    )
                    val available = openingBal.toDoubleOrNull() ?: 0.0
                    val used = openingUsed.toDoubleOrNull() ?: 0.0
                    Text("Total Credit Limit: ${formatAmount(available + used, currency)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                } else {
                    OutlinedTextField(
                        value = openingBal,
                        onValueChange = { openingBal = it },
                        label = { Text("Opening Balance ($currency)") },
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("account_opening_balance_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp)
                    )
                }

                // Optional account number (used for duplicate protection within an institution)
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { accountNumber = it; accountValidationError = null },
                    label = { Text("Account Number / IBAN (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("account_number_input"),
                    shape = RoundedCornerShape(28.dp)
                )
                if (accountValidationError != null) {
                    Text(accountValidationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                // Optional Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val balVal = openingBal.toDoubleOrNull()
                    val usedVal = if (type == "Credit Card") openingUsed.toDoubleOrNull() else 0.0
                    if (nickname.isNotBlank() && balVal != null && usedVal != null && balVal >= 0 && usedVal >= 0) {
                        val normalizedNumber = accountNumber.trim().replace(" ", "").uppercase(Locale.ROOT)
                        val duplicate = normalizedNumber.isNotBlank() && accounts.any { existing ->
                            existing.id != (accountToEdit?.id ?: 0L) &&
                                existing.logoKey == selectedInstitution.key &&
                                (existing.accountNumber ?: "").equals(normalizedNumber, ignoreCase = true)
                        }
                        if (duplicate) {
                            accountValidationError = "This account number already exists for ${selectedInstitution.shortName}. Use the existing account or enter a different number."
                        } else {
                            save(
                                accountToEdit?.id ?: 0L,
                                nickname.trim(),
                                type,
                                balVal,
                                usedVal,
                                currency,
                                selectedInstitution.key,
                                note.trim(),
                                normalizedNumber.ifBlank { null }
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("save_account_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = close) {
                Text("Cancel")
            }
        }
    )

    if (showInstitutionSelector) {
        InstitutionSelectorDialog(
            selectedKey = selectedInstitution.key,
            onSelect = { inst ->
                selectedInstitution = inst
                if (nickname.isBlank() || nickname.endsWith("Account")) {
                    nickname = "${inst.shortName} Account"
                }
            },
            onDismiss = { showInstitutionSelector = false }
        )
    }
}

// -------------------------------------------------------------
// PART 2: TRANSACTIONS SCREEN
// -------------------------------------------------------------
@Composable
fun TransactionsScreen(
    accounts: List<AccountEntity>,
    cats: List<CategoryEntity>,
    txs: List<TransactionEntity>,
    splits: List<SplitEntity>,
    scope: CoroutineScope,
    dao: FinanceDao,
    hideBalances: Boolean,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    initialQuickAction: String? = null,
    onClearQuickAction: () -> Unit = {}
) {
    var showAddDialog by remember { mutableStateOf(initialQuickAction != null) }
    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var presetType by remember { mutableStateOf(initialQuickAction ?: "Expense") }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("All") }
    var highlightedTransactionId by remember { mutableStateOf<Long?>(null) }
    var pendingQrTransactionId by remember { mutableStateOf<Long?>(null) }
    val activityListState = rememberLazyListState()
    val receiptContext = LocalContext.current
    var receiptBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var receiptBusy by remember { mutableStateOf(false) }

    fun labelsFor(selected: TransactionEntity): Pair<String, String> {
        val accountLabel = if (selected.transactionType.equals("Transfer", true)) {
            val from = accounts.firstOrNull { it.id == selected.accountId }?.name ?: "Source account"
            val to = accounts.firstOrNull { it.id == selected.destinationAccountId }?.name ?: "Destination account"
            "$from → $to"
        } else accounts.firstOrNull { it.id == selected.accountId }?.name ?: "Untracked"
        val categoryLabel = cats.firstOrNull { it.id == selected.categoryId }?.name ?: "Uncategorized"
        return accountLabel to categoryLabel
    }

    fun openReceipt(selected: TransactionEntity) {
        receiptBusy = true
        scope.launch {
            val (accountLabel, categoryLabel) = labelsFor(selected)
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    TransactionReceiptImageGenerator.create(selected, accountLabel, categoryLabel, isDarkTheme)
                }
            }
            receiptBusy = false
            result.onSuccess { receiptBitmap = it }
                .onFailure { Toast.makeText(receiptContext, "Receipt preview failed: ${it.localizedMessage}", Toast.LENGTH_LONG).show() }
        }
    }
    fun openTransactionFromQr(raw: String?) {
        if (raw.isNullOrBlank()) return

        val parts = raw.split('|')
        val id = parts.getOrNull(2)?.toLongOrNull()

        val found = if (parts.size == 3 && parts[0] == "MYWORTH" && id != null) {
            txs.firstOrNull { transaction ->
                val currentReference =
                    TransactionReceiptImageGenerator.referenceFor(transaction)

                val legacyReferencePattern =
                    Regex("TXN-PK-\\d{8}-${transaction.id.toString().padStart(6, '0')}")

                transaction.id == id &&
                        (
                                parts[1] == currentReference ||
                                        legacyReferencePattern.matches(parts[1])
                                )
            }
        } else null

        if (found != null) {
            searchQuery = ""
            typeFilter = "All"
            pendingQrTransactionId = found.id

            Toast.makeText(
                receiptContext,
                "Transaction found. Opening Activity...",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                receiptContext,
                "This QR code does not match a transaction in My Worth",
                Toast.LENGTH_LONG
            ).show()
        }
    }


    val qrScanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        openTransactionFromQr(result.contents)
    }

    val qrGalleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val decoded = withContext(Dispatchers.IO) {
                runCatching {
                    val bitmap = receiptContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        ?: error("Unable to read selected image")
                    val pixels = IntArray(bitmap.width * bitmap.height)
                    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                    val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
                    val hints = mapOf<DecodeHintType, Any>(
                        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                        DecodeHintType.TRY_HARDER to true
                    )
                    MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)), hints).text
                }
            }
            decoded.onSuccess { openTransactionFromQr(it) }
                .onFailure { Toast.makeText(receiptContext, "No readable My Worth QR code found in this image", Toast.LENGTH_LONG).show() }
        }
    }

    fun shareReceipt(bitmap: Bitmap) {
        runCatching {
            val folder = File(receiptContext.cacheDir, "receipts").apply { mkdirs() }
            val file = File(folder, "MyWorth_Transaction_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            val contentUri = FileProvider.getUriForFile(receiptContext, "${receiptContext.packageName}.fileprovider", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            receiptContext.startActivity(Intent.createChooser(send, "Share transaction receipt"))
        }.onFailure {
            Toast.makeText(receiptContext, "Unable to share receipt: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun saveReceipt(bitmap: Bitmap) {
        val name = "MyWorth_Transaction_${System.currentTimeMillis()}.jpg"
        val saved = MediaStore.Images.Media.insertImage(receiptContext.contentResolver, bitmap, name, "Raqamly transaction record")
        Toast.makeText(receiptContext, if (saved != null) "Receipt image saved to Gallery" else "Unable to save receipt image", Toast.LENGTH_LONG).show()
    }

    val filteredTxs = txs.filter { t ->
        val matchesType = when (typeFilter) {
            "All" -> true
            "Untracked" -> t.accountId == null
            else -> t.transactionType == typeFilter
        }
        val matchesSearch = searchQuery.isBlank() ||
            t.title.contains(searchQuery, ignoreCase = true) ||
            t.note.contains(searchQuery, ignoreCase = true) ||
            t.amount.toString().contains(searchQuery)
        matchesType && matchesSearch
    }
    val incomeTotal = filteredTxs.filter { it.transactionType == "Income" }.sumOf { it.amount }
    val expenseTotal = filteredTxs.filter { it.transactionType == "Expense" }.sumOf { it.amount }
    val groupedTransactions = filteredTxs.groupBy {
        SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date(it.dateMillis))
    }
    LaunchedEffect(pendingQrTransactionId, filteredTxs) {
        val targetId = pendingQrTransactionId
            ?: return@LaunchedEffect

        val target = filteredTxs.firstOrNull { it.id == targetId }
            ?: return@LaunchedEffect

        val targetDate = SimpleDateFormat(
            "EEEE, dd MMM yyyy",
            Locale.getDefault()
        ).format(Date(target.dateMillis))

        val groupsBefore = groupedTransactions.entries
            .takeWhile { it.key != targetDate }
            .sumOf { 1 + it.value.size }

        val rowIndex = groupedTransactions[targetDate]
            ?.indexOfFirst { it.id == targetId } ?: -1

        if (rowIndex >= 0) {
            val lazyListIndex = 2 + groupsBefore + rowIndex

            activityListState.animateScrollToItem(lazyListIndex)

            highlightedTransactionId = targetId
        }

        pendingQrTransactionId = null
    }

    LazyColumn(
        state = activityListState,
        modifier = Modifier.fillMaxSize().testTag("activity_screen"),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Activity", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${filteredTxs.size} ${if (filteredTxs.size == 1) "transaction" else "transactions"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            presetType = "Expense"
                            showAddDialog = true
                        },
                        modifier = Modifier.testTag("add_transaction_button"),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add")
                    }
                    OutlinedButton(
                        onClick = {
                            val options = ScanOptions()
                                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                .setPrompt("Scan a My Worth transaction QR code")
                                .setBeepEnabled(false)
                                .setOrientationLocked(true)
                                .setCaptureActivity(LandscapeCaptureActivity::class.java)

                            qrScanLauncher.launch(options)
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan transaction QR", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Scan")
                    }
                    IconButton(onClick = { qrGalleryLauncher.launch("image/*") }) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Choose a receipt image from Gallery",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().testTag("activity_search"),
                    placeholder = { Text("Search transactions") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Income", "Expense", "Transfer", "Untracked").forEach { kind ->
                        FilterChip(
                            selected = typeFilter == kind,
                            onClick = { typeFilter = kind },
                            label = { Text(kind) },
                            shape = CircleShape
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Income", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatAmount(incomeTotal, "PKR", hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Expenses", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatAmount(expenseTotal, "PKR", hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (filteredTxs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No activity found", fontWeight = FontWeight.Bold)
                        Text("Try another filter or add a transaction.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            groupedTransactions.forEach { (dateLabel, entries) ->
                item(key = "date_$dateLabel") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dateLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text("${entries.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(entries, key = { "transaction_${it.id}" }) { t ->
                    val srcAcc = accounts.firstOrNull { it.id == t.accountId }
                    val dstAcc = accounts.firstOrNull { it.id == t.destinationAccountId }
                    val category = cats.firstOrNull { it.id == t.categoryId }?.name ?: "General / Uncategorized"
                    val childSplits = splits.filter { it.transactionId == t.id }
                    val prefix = when (t.transactionType) {
                        "Income" -> "+"
                        "Expense" -> "−"
                        else -> "↔"
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (t.id == highlightedTransactionId) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (t.id == highlightedTransactionId) 2.dp else 1.dp,
                            color = if (t.id == highlightedTransactionId) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                            }
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (srcAcc != null) {
                                        InstitutionLogoKeyBadge(srcAcc.logoKey, size = 40.dp)
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(t.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            if (t.transactionType == "Transfer") "${srcAcc?.name ?: "Account"} → ${dstAcc?.name ?: "Destination"}"
                                            else "${t.transactionType} · ${srcAcc?.name ?: "No account (untracked)"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    "$prefix ${formatAmount(t.amount, "PKR", hideBalances)}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape) {
                                    Text(category, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    t.transactionType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            childSplits.forEach { split ->
                                val splitCategory = cats.firstOrNull { it.id == split.categoryId }?.name ?: "Split Category"
                                Text(
                                    "↳ $splitCategory — ${formatAmount(split.amount, "PKR", hideBalances)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (t.note.isNotBlank()) {
                                Text("Note: ${t.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { openReceipt(t) }) {
                                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Preview transaction receipt", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Receipt")
                                }
                                TextButton(onClick = { transactionToEdit = t }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit transaction", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Edit")
                                }
                                TextButton(onClick = { transactionToDelete = t }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete transaction", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Delete", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    transactionToEdit?.let { existing ->
        TransactionDialog(
            accounts = accounts,
            cats = cats,
            initialType = existing.transactionType,
            transactionToEdit = existing,
            existingSplits = splits.filter { it.transactionId == existing.id },
            close = { transactionToEdit = null },
            save = { title, amt, kind, src, dst, cat, dateMillis, note, splitEntries ->
                scope.launch {
                    dao.updateTransaction(existing.copy(
                        title = title, amount = amt, transactionType = kind,
                        accountId = src, destinationAccountId = dst,
                        categoryId = cat, dateMillis = dateMillis, note = note
                    ))
                    dao.deleteSplitsFor(existing.id)
                    if (splitEntries.isNotEmpty()) dao.insertSplits(
                        splitEntries.map { SplitEntity(transactionId = existing.id, categoryId = it.first, amount = it.second) }
                    )
                }
                transactionToEdit = null
            }
        )
    }

    transactionToDelete?.let { existing ->
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text("Delete transaction?") },
            text = { Text("${existing.title} — ${formatAmount(existing.amount, "PKR", false)} will be deleted. The affected account balances will be recalculated from the remaining transactions.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        dao.deleteSplitsFor(existing.id)
                        dao.deleteTransactionById(existing.id)
                    }
                    transactionToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { transactionToDelete = null }) { Text("Cancel") } }
        )
    }

    if (showAddDialog) {
        TransactionDialog(
            accounts = accounts,
            cats = cats,
            initialType = presetType,
            close = {
                showAddDialog = false
                onClearQuickAction()
            },
            save = { title, amt, kind, src, dst, cat, dateMillis, note, splitEntries ->
                scope.launch {
                    val txId = dao.insertTransaction(
                        TransactionEntity(
                            title = title,
                            amount = amt,
                            transactionType = kind,
                            accountId = src,
                            destinationAccountId = dst,
                            categoryId = cat,
                            dateMillis = dateMillis,
                            note = note
                        )
                    )
                    if (splitEntries.isNotEmpty()) {
                        dao.insertSplits(
                            splitEntries.map {
                                SplitEntity(transactionId = txId, categoryId = it.first, amount = it.second)
                            }
                        )
                    }
                }
                showAddDialog = false
                onClearQuickAction()
            }
        )
    }

    if (showCategoryDialog) {
        CategoryDialog(
            cats = cats,
            close = { showCategoryDialog = false },
            add = { n, t ->
                scope.launch {
                    dao.insertCategory(CategoryEntity(name = n, transactionType = t))
                }
            },
            del = { c ->
                scope.launch {
                    dao.deleteCategory(c)
                }
            }
        )
    }

    receiptBitmap?.let { bitmap ->
        AlertDialog(
            onDismissRequest = { receiptBitmap = null },
            title = { Text("Transaction receipt preview", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Raqamly transaction receipt with QR code",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = { shareReceipt(bitmap) }) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { saveReceipt(bitmap) }) { Text("Save image") }
                    TextButton(onClick = { receiptBitmap = null }) { Text("Close") }
                }
            }
        )
    }
    if (receiptBusy) {
        AlertDialog(onDismissRequest = {}, confirmButton = {}, text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp))
                Text("Preparing receipt preview…")
            }
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDialog(
    accounts: List<AccountEntity>,
    cats: List<CategoryEntity>,
    initialType: String = "Expense",
    transactionToEdit: TransactionEntity? = null,
    existingSplits: List<SplitEntity> = emptyList(),
    close: () -> Unit,
    save: (String, Double, String, Long?, Long?, Long?, Long, String, List<Pair<Long, Double>>) -> Unit
) {
    var title by remember { mutableStateOf(transactionToEdit?.title ?: "") }
    var amount by remember { mutableStateOf(transactionToEdit?.amount?.toString() ?: "") }
    var kind by remember { mutableStateOf(transactionToEdit?.transactionType ?: initialType) }
    var src by remember { mutableStateOf<Long?>(transactionToEdit?.accountId ?: accounts.firstOrNull()?.id) }
    var dst by remember { mutableStateOf<Long?>(transactionToEdit?.destinationAccountId) }
    var cat by remember { mutableStateOf<Long?>(transactionToEdit?.categoryId) }
    var note by remember { mutableStateOf(transactionToEdit?.note ?: "") }
    var selectedDateMillis by remember { mutableStateOf(transactionToEdit?.dateMillis ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var splitText by remember {
        mutableStateOf(existingSplits.mapNotNull { split ->
            cats.firstOrNull { it.id == split.categoryId }?.name?.let { "$it:${split.amount}" }
        }.joinToString(", "))
    }

    val availableCategories = cats.filter { it.transactionType == kind || it.transactionType == "Any" }
    val isTransfer = kind == "Transfer"

    fun parseSplits(): List<Pair<Long, Double>>? {
        if (splitText.isBlank()) return emptyList()
        val result = mutableListOf<Pair<Long, Double>>()
        val lines = splitText.split(",")
        for (line in lines) {
            val pair = line.trim().split(":")
            if (pair.size != 2) return null
            val category = cats.firstOrNull {
                it.name.equals(pair[0].trim(), ignoreCase = true) &&
                    (it.transactionType == "Expense" || it.transactionType == "Any")
            } ?: return null
            val value = pair[1].trim().toDoubleOrNull()?.takeIf { it > 0 } ?: return null
            result += category.id to value
        }
        return result.takeIf { it.isNotEmpty() }
    }

    AlertDialog(
        onDismissRequest = close,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(if (transactionToEdit == null) "New transaction" else "Edit transaction", fontWeight = FontWeight.Bold)
                Text(
                    "Record money clearly and keep your accounts up to date.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Transaction type selector
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("TRANSACTION TYPE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Income", "Expense", "Transfer").forEach { option ->
                            FilterChip(
                                selected = kind == option,
                                onClick = {
                                    kind = option
                                    cat = null
                                    dst = null
                                    validationMessage = null
                                },
                                label = { Text(option, maxLines = 1) },
                                modifier = Modifier.weight(1f),
                                shape = CircleShape
                            )
                        }
                    }
                }

                // Amount is visually prominent and accepts decimal input.
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; validationMessage = null },
                    label = { Text("Amount (PKR)") },
                    leadingIcon = { Text("₨", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("transaction_amount_input"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationMessage = null },
                    label = { Text("Description") },
                    placeholder = { Text(if (isTransfer) "e.g. Move money to savings" else "e.g. Groceries, Salary") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("transaction_title_input"),
                    shape = RoundedCornerShape(16.dp)
                )

                // Date selection
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }.testTag("transaction_date_picker_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("DATE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(selectedDateMillis)), fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Choose date", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

                // Account selection
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (isTransfer) "FROM ACCOUNT" else "ACCOUNT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Text(
                        if (isTransfer) "Choose the account money leaves." else "Choose an account or leave untracked.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (!isTransfer) {
                            FilterChip(
                                selected = src == null,
                                onClick = { src = null; validationMessage = null },
                                label = { Text("Untracked") },
                                shape = CircleShape
                            )
                        }
                        accounts.forEach { account ->
                            val masked = maskAccountNumber(account.accountNumber)
                            FilterChip(
                                selected = src == account.id,
                                onClick = { src = account.id; if (dst == src) dst = null; validationMessage = null },
                                leadingIcon = { InstitutionLogoKeyBadge(account.logoKey, size = 20.dp) },
                                label = {
                                    Column {
                                        Text(account.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            listOfNotNull(account.type, masked).joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }

                if (isTransfer) {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("TO ACCOUNT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            accounts.filter { it.id != src }.forEach { account ->
                                val masked = maskAccountNumber(account.accountNumber)
                                FilterChip(
                                    selected = dst == account.id,
                                    onClick = { dst = account.id; validationMessage = null },
                                    leadingIcon = { InstitutionLogoKeyBadge(account.logoKey, size = 20.dp) },
                                    label = {
                                        Column {
                                            Text(account.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                listOfNotNull(account.type, masked).joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        if (availableCategories.isEmpty()) {
                            Text("No categories available for this type. You can still save without a category.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                availableCategories.chunked(2).forEach { categoryRow ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        categoryRow.forEach { category ->
                                            FilterChip(
                                                selected = cat == category.id,
                                                onClick = { cat = if (cat == category.id) null else category.id },
                                                label = { Text(category.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier.weight(1f),
                                                shape = CircleShape
                                            )
                                        }
                                        if (categoryRow.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                if (kind == "Expense") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("SPLIT EXPENSE (OPTIONAL)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = splitText,
                            onValueChange = { splitText = it; validationMessage = null },
                            label = { Text("Category:Amount, Category:Amount") },
                            placeholder = { Text("Food:1200, Bills:800") },
                            supportingText = { Text("Split amounts must add up to the transaction total.") },
                            modifier = Modifier.fillMaxWidth().testTag("transaction_splits_input"),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Memo (optional)") },
                    placeholder = { Text("Add a reminder or extra detail") },
                    modifier = Modifier.fillMaxWidth().testTag("transaction_note_input"),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp)
                )

                validationMessage?.let { message ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amount.trim().replace(",", "").toDoubleOrNull()
                    val parsedSplits = if (kind == "Expense") parseSplits() else emptyList()
                    val message = when {
                        title.isBlank() -> "Please enter a description."
                        value == null || value <= 0 -> "Enter a valid amount greater than zero."
                        isTransfer && src == null -> "Choose a source account for this transfer."
                        isTransfer && dst == null -> "Choose a destination account."
                        isTransfer && src == dst -> "Source and destination accounts must be different."
                        isTransfer && accounts.none { it.id == src } -> "The selected source account is unavailable."
                        isTransfer && accounts.none { it.id == dst } -> "The selected destination account is unavailable."
                        kind == "Expense" && splitText.isNotBlank() && parsedSplits == null -> "Check the split format. Use Category:Amount and separate entries with commas."
                        kind == "Expense" && !parsedSplits.isNullOrEmpty() && abs(parsedSplits.sumOf { it.second } - value) >= 0.005 -> "Split amounts must equal the transaction amount."
                        else -> null
                    }
                    if (message != null) {
                        validationMessage = message
                    } else {
                        save(
                            title.trim(), value!!, kind, src, dst,
                            if (parsedSplits.isNullOrEmpty()) cat else null,
                            selectedDateMillis, note.trim(), parsedSplits ?: emptyList()
                        )
                    }
                },
                modifier = Modifier.testTag("save_transaction_button"),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)
            ) {
                Text(if (transactionToEdit == null) "Save transaction" else "Save changes")
            }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
fun CategoryDialog(
    cats: List<CategoryEntity>,
    close: () -> Unit,
    add: (String, String) -> Unit,
    del: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("Expense") }

    AlertDialog(
        onDismissRequest = close,
        title = { Text("Manage Categories") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("New Category Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Income", "Expense", "Any").forEach { t ->
                        FilterChip(selected = kind == t, onClick = { kind = t }, label = { Text(t) })
                    }
                }
                Text("Existing Categories", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                cats.forEach { c ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${c.name} (${c.transactionType})")
                        IconButton(onClick = { del(c) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    add(name.trim(), kind)
                    name = ""
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = close) { Text("Close") } }
    )
}

// -------------------------------------------------------------
// PART 2: REPORTS & BUDGETS SCREEN
// -------------------------------------------------------------
@Composable
fun ReportsScreen(
    accounts: List<AccountEntity>,
    cats: List<CategoryEntity>,
    txs: List<TransactionEntity>,
    budgets: List<BudgetEntity>,
    splits: List<SplitEntity>,
    scope: CoroutineScope,
    dao: FinanceDao,
    hideBalances: Boolean
) {
    var budgetCat by remember { mutableStateOf<Long?>(null) }
    var limit by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf("This month") }

    val today = remember { java.time.LocalDate.now() }
    val currentMonth = YearMonth.from(today)
    val monthKey = currentMonth.toString()
    val zone = ZoneId.systemDefault()
    val periodStart = when (selectedPeriod) {
        "Last 3 months" -> currentMonth.minusMonths(2).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        "This year" -> today.withDayOfYear(1).atStartOfDay(zone).toInstant().toEpochMilli()
        "All time" -> Long.MIN_VALUE
        else -> currentMonth.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    }
    val periodTransactions = txs.filter { it.dateMillis >= periodStart }
    val periodExpenses = periodTransactions.filter { it.transactionType == "Expense" }
    val periodIncome = periodTransactions.filter { it.transactionType == "Income" }.sumOf { it.amount }
    val periodSpent = periodExpenses.sumOf { it.amount }
    val netCashflow = periodIncome - periodSpent

    // Split transactions are attributed to their split categories exactly once.
    // Non-split expenses use the transaction's own category.
    val periodCategoryTotals = buildMap<Long?, Double> {
        periodExpenses.forEach { expense ->
            val expenseSplits = splits.filter { it.transactionId == expense.id }
            if (expenseSplits.isNotEmpty()) {
                expenseSplits.forEach { split ->
                    put(split.categoryId, (get(split.categoryId) ?: 0.0) + split.amount)
                }
            } else {
                put(expense.categoryId, (get(expense.categoryId) ?: 0.0) + expense.amount)
            }
        }
    }
    val categoryRows = periodCategoryTotals.entries.map { (categoryId, amount) ->
        val category = cats.firstOrNull { it.id == categoryId }
        (category?.name ?: "Uncategorized") to amount
    }.sortedByDescending { it.second }

    val currentMonthStart = currentMonth.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val currentMonthExpenses = txs.filter { it.transactionType == "Expense" && it.dateMillis >= currentMonthStart }
    val currentMonthCategoryTotals = buildMap<Long?, Double> {
        currentMonthExpenses.forEach { expense ->
            val expenseSplits = splits.filter { it.transactionId == expense.id }
            if (expenseSplits.isNotEmpty()) {
                expenseSplits.forEach { split -> put(split.categoryId, (get(split.categoryId) ?: 0.0) + split.amount) }
            } else {
                put(expense.categoryId, (get(expense.categoryId) ?: 0.0) + expense.amount)
            }
        }
    }
    val expenseCats = cats.filter { it.transactionType == "Expense" || it.transactionType == "Any" }
    val budgetedCats = expenseCats.mapNotNull { category ->
        val budget = budgets.firstOrNull { it.categoryId == category.id && it.monthKey == monthKey }
        if (budget != null) Triple(category, budget, currentMonthCategoryTotals[category.id] ?: 0.0) else null
    }

    val sixMonthRows = (5 downTo 0).map { offset ->
        val month = currentMonth.minusMonths(offset.toLong())
        val monthStart = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val nextStart = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val monthTxs = txs.filter { it.dateMillis >= monthStart && it.dateMillis < nextStart }
        Triple(month, monthTxs.filter { it.transactionType == "Income" }.sumOf { it.amount }, monthTxs.filter { it.transactionType == "Expense" }.sumOf { it.amount })
    }
    val maxMonthlyFlow = (sixMonthRows.maxOfOrNull { maxOf(it.second, it.third) } ?: 0.0).coerceAtLeast(1.0)

    val assetAccounts = accounts.filterNot { it.type.equals("Credit Card", ignoreCase = true) }
    val creditCards = accounts.filter { it.type.equals("Credit Card", ignoreCase = true) }
    val totalAssets = assetAccounts.sumOf { accountBalance(it, txs) }
    val totalCardDebt = creditCards.sumOf { creditCardUsed(it, txs) }
    val estimatedNetWorth = totalAssets - totalCardDebt

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Reports & Analytics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Understand your cash flow, spending and account position.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("This month", "Last 3 months", "This year", "All time").forEach { period ->
                FilterChip(selected = selectedPeriod == period, onClick = { selectedPeriod = period }, label = { Text(period) })
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("NET CASH FLOW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                Text(formatAmount(netCashflow, "PKR", hideBalances), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Income", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatAmount(periodIncome, "PKR", hideBalances), fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatAmount(periodSpent, "PKR", hideBalances), fontWeight = FontWeight.SemiBold)
                    }
                }
                Text("Transfers are excluded from income and expenses.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text("Six-month cash-flow trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                        Text("Income", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
                        Text("Expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                sixMonthRows.forEach { (month, incomeAmount, expenseAmount) ->
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(month.month.name.lowercase().replaceFirstChar { it.uppercase() }.take(3) + " " + month.year, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${formatAmount(incomeAmount, "PKR", hideBalances)}  /  ${formatAmount(expenseAmount, "PKR", hideBalances)}", style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(progress = { (incomeAmount / maxMonthlyFlow).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        LinearProgressIndicator(progress = { (expenseAmount / maxMonthlyFlow).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = MaterialTheme.colorScheme.onSurfaceVariant, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
            }
        }

        Text("Spending by category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (categoryRows.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text("No expenses found for this period.", Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            categoryRows.forEach { (name, amount) ->
                val fraction = if (periodSpent > 0) (amount / periodSpent).toFloat().coerceIn(0f, 1f) else 0f
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, fontWeight = FontWeight.SemiBold)
                            Text(formatAmount(amount, "PKR", hideBalances), fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        Text("${if (periodSpent > 0) (fraction * 100).toDouble().format(1) else "0.0"}% of expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Text("Account position", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Assets across accounts", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatAmount(totalAssets, "PKR", hideBalances), fontWeight = FontWeight.SemiBold)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Credit-card outstanding", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatAmount(totalCardDebt, "PKR", hideBalances), fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Estimated net position", fontWeight = FontWeight.Bold)
                    Text(formatAmount(estimatedNetWorth, "PKR", hideBalances), fontWeight = FontWeight.Bold)
                }
                Text("Based on recorded account balances and credit-card usage; this is not a full statement of all assets and liabilities.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (accounts.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    accounts.forEach { account ->
                        val amount = if (account.type.equals("Credit Card", true)) creditCardUsed(account, txs) else accountBalance(account, txs)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(account.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text(account.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(formatAmount(amount, account.currency, hideBalances), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Text("Monthly budget tracking · $monthKey", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (budgetedCats.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text("No budgets set for $monthKey. Set a category budget below to track spending limits.", Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            budgetedCats.forEach { (category, budget, used) ->
                val progress = if (budget.limitAmount > 0) (used / budget.limitAmount).toFloat() else 0f
                val remaining = budget.limitAmount - used
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(category.name, fontWeight = FontWeight.SemiBold)
                            Text("${formatAmount(used, "PKR", hideBalances)} / ${formatAmount(budget.limitAmount, "PKR", hideBalances)}", style = MaterialTheme.typography.bodySmall)
                        }
                        LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                        Text(if (remaining < 0) "Over budget by ${formatAmount(abs(remaining), "PKR", hideBalances)}" else "${formatAmount(remaining, "PKR", hideBalances)} remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Set / update monthly category budget", fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    expenseCats.forEach { category ->
                        FilterChip(selected = budgetCat == category.id, onClick = { budgetCat = category.id }, label = { Text(category.name) })
                    }
                }
                OutlinedTextField(value = limit, onValueChange = { limit = it.filter { ch -> ch.isDigit() || ch == '.' }.let { raw -> if (raw.count { it == '.' } <= 1) raw else limit } }, label = { Text("Monthly budget limit (PKR)") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Button(onClick = {
                    val categoryId = budgetCat
                    val value = limit.toDoubleOrNull()
                    if (categoryId != null && value != null && value > 0.0 && value.isFinite()) {
                        scope.launch { dao.upsertBudget(BudgetEntity(categoryId = categoryId, monthKey = monthKey, limitAmount = value)) }
                        limit = ""
                    }
                }, enabled = budgetCat != null && (limit.toDoubleOrNull()?.let { it > 0.0 && it.isFinite() } == true), shape = RoundedCornerShape(24.dp)) {
                    Text("Save budget")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun Double.format(decimals: Int): String = "%.$decimals f".replace(" ", "").format(this)

// -------------------------------------------------------------
// PART 2: SETTINGS SCREEN (CLEAN FINTECH CATEGORIES)
// -------------------------------------------------------------
@Composable
fun SettingsScreen(
    dao: FinanceDao,
    scope: CoroutineScope,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    hideBalances: Boolean,
    onToggleHideBalances: () -> Unit,
    accountsCount: Int,
    txsCount: Int,
    categories: List<CategoryEntity>,
    onOpenLogoVerification: () -> Unit = {},
    onOpenRecurring: () -> Unit = {},
    onOpenDebt: () -> Unit = {},
    onOpenReports: () -> Unit = {}
) {
    val context = LocalContext.current
    val settingsPreferences = remember(context) {
        context.getSharedPreferences("my_worth_preferences", android.content.Context.MODE_PRIVATE)
    }
    var notificationsEnabled by remember {
        mutableStateOf(settingsPreferences.getBoolean("notifications_enabled", true))
    }
    val backupManager = remember { BackupManager(dao) }

    var statusMessage by remember {
        mutableStateOf("Your finance data is stored strictly on this device and remains 100% offline.")
    }
    var isProcessing by remember { mutableStateOf(false) }

    // Dialog states for Import
    var previewPayload by remember { mutableStateOf<BackupPayload?>(null) }
    var previewSummary by remember { mutableStateOf<BackupSummary?>(null) }
    var validationErrors by remember { mutableStateOf<List<String>?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showCatalogueInfoDialog by remember { mutableStateOf(false) }

    // Launcher for Export (Save Document)
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                try {
                    // Generate the payload only after the document picker returns.
                    // The previous implementation captured a stale, initially-empty Compose state value.
                    val json = backupManager.createExportJsonString()
                    check(json.isNotBlank()) { "Backup data is empty; nothing was exported." }
                    val root = org.json.JSONObject(json)
                    val accountCount = root.optJSONArray("accounts")?.length() ?: 0
                    val transactionCount = root.optJSONArray("transactions")?.length() ?: 0
                    val result = backupManager.exportToUri(context.contentResolver, uri, json)
                    result.onSuccess {
                        statusMessage = "JSON backup saved and verified: $accountCount accounts, $transactionCount transactions ($it bytes)."
                    }.onFailure { err ->
                        statusMessage = "JSON export failed: ${err.localizedMessage}"
                    }
                } catch (err: Exception) {
                    statusMessage = "JSON export failed: ${err.localizedMessage}"
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    // Excel workbook export. The Android document picker can target local storage or Google Drive.
    val createExcelDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                try {
                    val json = backupManager.createExportJsonString()
                    check(json.isNotBlank()) { "Backup data is empty; nothing was exported." }
                    val root = org.json.JSONObject(json)
                    val accountCount = root.optJSONArray("accounts")?.length() ?: 0
                    val transactionCount = root.optJSONArray("transactions")?.length() ?: 0
                    val result = ExcelBackupManager.exportToUri(context.contentResolver, uri, json)
                    result.onSuccess {
                        statusMessage = "Excel backup saved and verified: $accountCount accounts, $transactionCount transactions ($it bytes)."
                    }.onFailure { err ->
                        statusMessage = "Excel export failed: ${err.localizedMessage}"
                    }
                } catch (err: Exception) {
                    statusMessage = "Excel export failed: ${err.localizedMessage}"
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    val openExcelDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                statusMessage = "Reading and validating Excel workbook..."
                val workbookResult = ExcelBackupManager.readFromUri(context.contentResolver, uri)
                val result = workbookResult.fold(
                    onSuccess = { BackupValidator.validateJson(it) },
                    onFailure = { ValidationResult.Failure(listOf("Excel import failed: ${it.localizedMessage}")) }
                )
                isProcessing = false
                when (result) {
                    is ValidationResult.Success -> {
                        statusMessage = "Excel workbook validated. Review the records before restoring."
                        previewPayload = result.payload
                        previewSummary = result.summary
                    }
                    is ValidationResult.Failure -> {
                        statusMessage = "Excel validation failed: ${result.errors.size} error(s). Existing data preserved."
                        validationErrors = result.errors
                    }
                }
            }
        }
    }

    // Launcher for Import (Open Document)
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isProcessing = true
                statusMessage = "Reading and validating backup file..."
                val result = backupManager.parseAndValidateFromUri(context.contentResolver, uri)
                isProcessing = false
                when (result) {
                    is ValidationResult.Success -> {
                        statusMessage = "Backup validated successfully. Awaiting restore confirmation."
                        previewPayload = result.payload
                        previewSummary = result.summary
                    }
                    is ValidationResult.Failure -> {
                        statusMessage = "Validation failed: ${result.errors.size} error(s) found. Existing data preserved."
                        validationErrors = result.errors
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Settings & Preferences", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // SECTION 1: APPEARANCE
        SettingsSectionHeader(title = "Appearance", icon = Icons.Default.Palette)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Theme", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (isDarkTheme) "Dark mode enabled" else "Light mode enabled",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleTheme() }
                )
            }
        }

        // SECTION 2: SECURITY & PRIVACY
        SettingsSectionHeader(title = "Security & Privacy", icon = Icons.Default.Security)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Mask Account Balances", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Hide monetary amounts across dashboard and account views",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = hideBalances,
                        onCheckedChange = { onToggleHideBalances() }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = FintechEmeraldAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Your records are stored in this app's private local storage. No account sign-in is required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text("Recurring Notifications", fontWeight = FontWeight.SemiBold)
                        Text(
                            if (notificationsEnabled) "Payment reminders are allowed by the app" else "Recurring reminders are paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            notificationsEnabled = enabled
                            settingsPreferences.edit().putBoolean("notifications_enabled", enabled).apply()
                        }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                AppLockSettings()
            }
        }

        // SECTION 3: BACKUP & RESTORE (V7 PRESERVED)
        SettingsSectionHeader(title = "Backup & Restore", icon = Icons.Default.Backup)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Export your finance records as a JSON backup or restore a validated backup. In the Android file picker, choose Google Drive to save to or import from your Drive account.",
                    style = MaterialTheme.typography.bodySmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                            createDocumentLauncher.launch("MyWorth_Backup_$dateStr.json")
                        },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_backup_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Export JSON")
                    }

                    OutlinedButton(
                        onClick = {
                            openDocumentLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                        },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_backup_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Import & Restore")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                            createExcelDocumentLauncher.launch("MyWorth_Backup_$dateStr.xlsx")
                        },
                        enabled = !isProcessing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Export Excel") }

                    OutlinedButton(
                        onClick = {
                            openExcelDocumentLauncher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/octet-stream", "*/*"))
                        },
                        enabled = !isProcessing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Import Excel") }
                }

                Text(
                    "Excel backups contain separate worksheets for accounts, categories, transactions, budgets, splits, recurring schedules/history and debts. Google Drive can be selected in the Android file picker when available. My Worth does not continuously sync data in the background.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // SECTION 4: ACCOUNT PREFERENCES
        SettingsSectionHeader(title = "Categories & Institutions", icon = Icons.Default.Category)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Expense & Income Categories", fontWeight = FontWeight.SemiBold)
                        Text("${categories.size} categories configured", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = { showCategoryDialog = true }) {
                        Text("Manage")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Financial Institution Logos", fontWeight = FontWeight.SemiBold)
                            Surface(
                                color = FintechEmeraldAccent.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "15 Verified",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FintechEmeraldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text("Review bundled institution logos and fallback status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = onOpenLogoVerification,
                        modifier = Modifier.testTag("settings_open_logo_verification_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Verify")
                    }
                }
            }
        }

        // SECTION 5: ADVANCED FINANCIAL MODULES
        SettingsSectionHeader(title = "Financial Modules", icon = Icons.Default.Settings)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Recurring Transactions", fontWeight = FontWeight.SemiBold)
                        Text("Automate repeating salaries, bills, and subscriptions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = onOpenRecurring, shape = RoundedCornerShape(8.dp)) {
                        Text("Open")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Borrow & Lend Manager", fontWeight = FontWeight.SemiBold)
                        Text("Track money owed, debt, and partial repayments", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = onOpenDebt, shape = RoundedCornerShape(8.dp)) {
                        Text("Open")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), thickness = 0.8.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Reports & Analytics", fontWeight = FontWeight.SemiBold)
                        Text("Review income, expenses and budgets", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = onOpenReports, shape = RoundedCornerShape(8.dp)) {
                        Text("Open")
                    }
                }
            }
        }

        // SECTION 6: ABOUT
        SettingsSectionHeader(title = "About", icon = Icons.Default.Info)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Raqamly", fontWeight = FontWeight.Bold)
                Text("Offline personal finance manager.", style = MaterialTheme.typography.bodySmall)
                Text("Default currency: PKR — Pakistani Rupee", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Storage: Local Room database • JSON backup and restore • Google Drive through Android file picker", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Database Records: $accountsCount accounts, $txsCount transactions", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("App version: ${runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "Unknown"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    // Restore Confirmation Dialog
    if (previewPayload != null && previewSummary != null) {
        val summary = previewSummary!!
        val payload = previewPayload!!
        val dateFormatted = try {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(summary.exportedAt))
        } catch (_: Exception) {
            "${summary.exportedAt}"
        }

        AlertDialog(
            onDismissRequest = {
                previewPayload = null
                previewSummary = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = "Restore Warning", tint = MaterialTheme.colorScheme.error)
                    Text("Restore Backup Confirmation")
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Are you sure you want to restore this backup? This will replace your current local database with the records in the backup file.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(4.dp))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Backup Information", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("Format: ${summary.format} (Version ${summary.version})")
                            Text("Exported: $dateFormatted")
                            Text("Accounts: ${summary.accountsCount} (Opening PKR %.2f)".format(summary.totalOpeningBalance))
                            Text("Categories: ${summary.categoriesCount}")
                            Text("Transactions: ${summary.transactionsCount}")
                            Text("Monthly Budgets: ${summary.budgetsCount}")
                            Text("Split Expense Lines: ${summary.splitsCount}")
                            if (summary.recurringSchedulesCount > 0) {
                                Text("Recurring Schedules: ${summary.recurringSchedulesCount}")
                            }
                            if (summary.debtRecordsCount > 0) {
                                Text("Debt Records: ${summary.debtRecordsCount}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toRestore = payload
                        previewPayload = null
                        previewSummary = null
                        scope.launch {
                            isProcessing = true
                            statusMessage = "Restoring database transactionally..."
                            val result = backupManager.restoreValidatedBackup(toRestore)
                            isProcessing = false
                            result.onSuccess {
                                statusMessage = "Backup successfully restored! " +
                                    "${summary.accountsCount} accounts, ${summary.categoriesCount} categories, " +
                                    "${summary.transactionsCount} transactions restored."
                            }.onFailure { e ->
                                statusMessage = "Restoration failed: ${e.localizedMessage}. Existing data was preserved."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_restore_button")
                ) {
                    Text("Confirm & Restore")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        previewPayload = null
                        previewSummary = null
                        statusMessage = "Restore cancelled. Existing data unchanged."
                    },
                    modifier = Modifier.testTag("cancel_restore_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Validation Errors Dialog
    if (validationErrors != null) {
        val errors = validationErrors!!
        AlertDialog(
            onDismissRequest = { validationErrors = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    Text("Invalid Backup File")
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "The selected JSON backup failed schema validation. Existing records have not been touched.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    errors.take(15).forEach { err ->
                        Text("• $err", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    if (errors.size > 15) {
                        Text("...and ${errors.size - 15} more error(s).", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { validationErrors = null },
                    modifier = Modifier.testTag("dismiss_validation_errors_button")
                ) {
                    Text("Dismiss")
                }
            }
        )
    }

    if (showCategoryDialog) {
        CategoryDialog(
            cats = categories,
            close = { showCategoryDialog = false },
            add = { n, t ->
                scope.launch {
                    dao.insertCategory(CategoryEntity(name = n, transactionType = t))
                }
            },
            del = { c ->
                scope.launch {
                    dao.deleteCategory(c)
                }
            }
        )
    }

    if (showCatalogueInfoDialog) {
        AlertDialog(
            onDismissRequest = { showCatalogueInfoDialog = false },
            title = { Text("Financial Institution Directory") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Raqamly includes locally bundled financial institution information for use without an internet connection.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "• Institution logo assets are bundled locally for offline use (Meezan, HBL, UBL, MCB, Allied, Bank Alfalah, Askari, Faysal, BankIslami, Soneri, Bank of Punjab, Easypaisa, JazzCash, SadaPay, Standard Chartered).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Any institution without a verified brand asset uses a clean neutral architectural fallback icon with explicit 'Fallback Icon' labeling.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Custom institutions can be added with user-defined names and brand colors.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showCatalogueInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
