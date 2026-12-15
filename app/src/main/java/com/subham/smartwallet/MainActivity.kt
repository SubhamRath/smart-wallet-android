package com.subham.smartwallet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.subham.smartwallet.model.TransactionType
import com.subham.smartwallet.model.WalletAccount
import com.subham.smartwallet.model.WalletTransaction
import com.subham.smartwallet.ui.WalletViewModel
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartWalletTheme { WalletApp() } }
    }
}

@Composable
private fun WalletApp(vm: WalletViewModel = viewModel()) {
    var showAddTransaction by remember { mutableStateOf(false) }

    if (showAddTransaction) {
        AddTransactionScreen(
            accounts = vm.accounts,
            onBack = { showAddTransaction = false },
            onSave = { title, amount, type, category, accountId ->
                vm.addTransaction(title, amount, type, category, accountId)
                showAddTransaction = false
            }
        )
    } else {
        WalletDashboard(
            vm = vm,
            onAddTransaction = { showAddTransaction = true }
        )
    }
}

@Composable
private fun WalletDashboard(
    vm: WalletViewModel,
    onAddTransaction: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text("Smart Wallet", style = MaterialTheme.typography.headlineMedium)
                Text("Your money, in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { BalanceCard(vm.balance) }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard("Income", vm.income, Modifier.weight(1f))
                    SummaryCard("Spent", vm.expenses, Modifier.weight(1f))
                }
            }
            item { Text("Accounts", style = MaterialTheme.typography.titleLarge) }
            items(vm.accounts) { AccountCard(it) }
            item { Text("Recent activity", style = MaterialTheme.typography.titleLarge) }
            if (vm.recentTransactions.isEmpty()) {
                item {
                    Text(
                        "No transactions yet. Tap + to add your first transaction.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(vm.recentTransactions, key = { it.id }) { transaction ->
                    TransactionCard(transaction)
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTransactionScreen(
    accounts: List<WalletAccount>,
    onBack: () -> Unit,
    onSave: (String, Double, TransactionType, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var category by remember { mutableStateOf("") }
    var accountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: "cash") }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Add transaction", style = MaterialTheme.typography.titleLarge)
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    label = { Text("Expense") }
                )
                FilterChip(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    label = { Text("Income") }
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Title") },
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Category") },
                placeholder = { Text("Food, travel, salary…") },
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = accounts.firstOrNull { it.id == accountId }?.name ?: "Cash",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Account") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    singleLine = true
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    accounts.forEach { account ->
                        DropdownMenuItem(
                            text = { Text(account.name) },
                            onClick = {
                                accountId = account.id
                                expanded = false
                            }
                        )
                    }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull()
                    when {
                        title.isBlank() -> error = "Enter a title."
                        parsedAmount == null || parsedAmount <= 0.0 -> error = "Enter a valid amount."
                        accounts.none { it.id == accountId } -> error = "Select an account."
                        else -> onSave(
                            title.trim(),
                            parsedAmount,
                            type,
                            category.trim().ifBlank { "Other" },
                            accountId
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save transaction")
            }
        }
    }
}

@Composable
private fun BalanceCard(balance: Double) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(22.dp)) {
            Text("Total balance", color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(6.dp))
            Text(formatRupees(balance), fontSize = 36.sp)
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: Double, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(formatRupees(value), style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun AccountCard(account: WalletAccount) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(account.name)
                Text(
                    account.type.name.replace("_", " ").lowercase()
                        .replaceFirstChar { it.uppercase() },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(formatRupees(account.balance))
        }
    }
}

@Composable
private fun TransactionCard(transaction: WalletTransaction) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(transaction.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${transaction.category} • ${transaction.dateLabel}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                (if (transaction.type == TransactionType.INCOME) "+ " else "- ") +
                    formatRupees(transaction.amount),
                color = if (transaction.type == TransactionType.INCOME) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private fun formatRupees(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value)

@Composable
private fun SmartWalletTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(),
        content = content
    )
}
