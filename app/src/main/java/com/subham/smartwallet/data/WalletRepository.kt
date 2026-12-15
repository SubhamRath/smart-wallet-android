package com.subham.smartwallet.data

import android.content.Context
import com.subham.smartwallet.model.AccountType
import com.subham.smartwallet.model.TransactionType
import com.subham.smartwallet.model.WalletAccount
import com.subham.smartwallet.model.WalletTransaction
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class WalletRepository(context: Context) {
    private val preferences = context.getSharedPreferences("smart_wallet", Context.MODE_PRIVATE)
    private val transactionsKey = "transactions"

    fun recentTransactions(): List<WalletTransaction> {
        val raw = preferences.getString(transactionsKey, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(raw)
            List(json.length()) { index ->
                val item = json.getJSONObject(index)
                WalletTransaction(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    amount = item.getDouble("amount"),
                    type = TransactionType.valueOf(item.getString("type")),
                    category = item.getString("category"),
                    accountId = item.getString("accountId"),
                    dateLabel = item.getString("dateLabel")
                )
            }
        }.getOrElse { emptyList() }
            .sortedByDescending { it.id }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        accountId: String,
        dateLabel: String
    ) {
        val updated = recentTransactions().toMutableList().apply {
            add(
                WalletTransaction(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    accountId = accountId,
                    dateLabel = dateLabel
                )
            )
        }
        saveTransactions(updated)
    }

    fun accounts(transactions: List<WalletTransaction>): List<WalletAccount> =
        listOf(
            WalletAccount("cash", "Cash", AccountType.CASH, accountBalance("cash", transactions)),
            WalletAccount("bank", "Bank Account", AccountType.BANK, accountBalance("bank", transactions))
        )

    private fun accountBalance(accountId: String, transactions: List<WalletTransaction>): Double =
        transactions
            .filter { it.accountId == accountId }
            .sumOf {
                if (it.type == TransactionType.INCOME) it.amount else -it.amount
            }

    fun totalBalance(transactions: List<WalletTransaction>): Double =
        accounts(transactions).sumOf { it.balance }

    fun totalIncome(transactions: List<WalletTransaction>): Double =
        transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

    fun totalExpenses(transactions: List<WalletTransaction>): Double =
        transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    private fun saveTransactions(transactions: List<WalletTransaction>) {
        val json = JSONArray()
        transactions.forEach { transaction ->
            json.put(
                JSONObject().apply {
                    put("id", transaction.id)
                    put("title", transaction.title)
                    put("amount", transaction.amount)
                    put("type", transaction.type.name)
                    put("category", transaction.category)
                    put("accountId", transaction.accountId)
                    put("dateLabel", transaction.dateLabel)
                }
            )
        }
        preferences.edit().putString(transactionsKey, json.toString()).apply()
    }
}
