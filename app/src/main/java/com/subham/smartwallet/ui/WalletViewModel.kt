package com.subham.smartwallet.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.subham.smartwallet.data.WalletRepository
import com.subham.smartwallet.model.TransactionType
import com.subham.smartwallet.model.WalletTransaction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WalletRepository(application)

    var transactions by mutableStateOf(repository.recentTransactions())
        private set

    val balance get() = repository.totalBalance(transactions)
    val income get() = repository.totalIncome(transactions)
    val expenses get() = repository.totalExpenses(transactions)
    val accounts get() = repository.accounts(transactions)
    val recentTransactions: List<WalletTransaction> get() = transactions.take(8)

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        accountId: String
    ) {
        repository.addTransaction(
            title = title,
            amount = amount,
            type = type,
            category = category,
            accountId = accountId,
            dateLabel = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        )
        transactions = repository.recentTransactions()
    }
}
