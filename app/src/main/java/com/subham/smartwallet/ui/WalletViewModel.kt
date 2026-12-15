package com.subham.smartwallet.ui

import androidx.lifecycle.ViewModel
import com.subham.smartwallet.data.WalletRepository

class WalletViewModel : ViewModel() {
    private val repository = WalletRepository()
    val balance get() = repository.totalBalance()
    val income get() = repository.totalIncome()
    val expenses get() = repository.totalExpenses()
    val accounts get() = repository.accounts()
    val recentTransactions get() = repository.recentTransactions()
}
