package com.subham.smartwallet.data

import com.subham.smartwallet.model.AccountType
import com.subham.smartwallet.model.TransactionType
import com.subham.smartwallet.model.WalletAccount
import com.subham.smartwallet.model.WalletTransaction

class WalletRepository {
    fun accounts(): List<WalletAccount> = listOf(
        WalletAccount("cash", "Cash", AccountType.CASH, 0.0),
        WalletAccount("bank", "Bank Account", AccountType.BANK, 0.0)
    )

    fun recentTransactions(): List<WalletTransaction> = emptyList()

    fun totalBalance(): Double = accounts().sumOf { it.balance }

    fun totalIncome(): Double = recentTransactions()
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }

    fun totalExpenses(): Double = recentTransactions()
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
}
