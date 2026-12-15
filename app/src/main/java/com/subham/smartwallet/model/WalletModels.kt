package com.subham.smartwallet.model

data class WalletAccount(
    val id: String,
    val name: String,
    val type: AccountType,
    val balance: Double
)

enum class AccountType { CASH, BANK, CREDIT_CARD, INVESTMENT }

data class WalletTransaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val accountId: String,
    val dateLabel: String
)

enum class TransactionType { INCOME, EXPENSE }
