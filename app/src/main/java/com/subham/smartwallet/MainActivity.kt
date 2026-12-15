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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.subham.smartwallet.model.WalletAccount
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
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { }) { Text("+", fontSize = 24.sp) }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text("Smart Wallet", style = MaterialTheme.typography.headlineMedium)
                Text("Your money, in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { BalanceCard(vm.balance) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryCard("Income", vm.income, Modifier.weight(1f))
                    SummaryCard("Spent", vm.expenses, Modifier.weight(1f))
                }
            }
            item { Text("Accounts", style = MaterialTheme.typography.titleLarge) }
            items(vm.accounts) { AccountCard(it) }
            item { Text("Recent activity", style = MaterialTheme.typography.titleLarge) }
            item {
                Text(
                    if (vm.recentTransactions.isEmpty()) {
                        "No transactions yet. Tap + to add your first transaction."
                    } else {
                        vm.recentTransactions.size.toString() + " transactions"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(80.dp))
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
            Text(account.name)
            Text(formatRupees(account.balance))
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
