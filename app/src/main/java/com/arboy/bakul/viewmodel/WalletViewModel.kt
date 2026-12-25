package com.arboy.bakul.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.repository.WalletRepository
import kotlinx.coroutines.launch

class WalletViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WalletRepository = WalletRepository(application)
    private val allWalletList: LiveData<List<Wallet>> = repository.getWalletList()
    private val allWalletActive: LiveData<List<Wallet>> = repository.getWalletActive()
    private val allTransactionList: LiveData<List<Transaction>> = repository.getTransactionList()

    fun saveTodo(wallet: Wallet, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.saveWallet(wallet)
            onSaved()
        }
    }

    fun deleteTodo(wallet: Wallet) {
        viewModelScope.launch {
            repository.deleteWallets(wallet)
        }
    }

    fun udpateWalletStatus(status: Int, wallet: Wallet) {
        viewModelScope.launch {
            repository.updateWalletStatus(status, wallet)
        }
    }

    fun getAllTodoList(): LiveData<List<Wallet>> = allWalletList

    fun getWalletActive(): LiveData<List<Wallet>> = allWalletActive

    fun getAllTransaction(): LiveData<List<Transaction>> = allTransactionList

    fun deleteTrans(transaction: Transaction) {
        viewModelScope.launch {
            repository.removeTransaction(transaction)
        }
    }

    /** Saves a new transaction, or replaces [old] when editing, and updates the wallet balance. */
    fun saveTransaction(old: Transaction?, new: Transaction, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val saved =
                if (old == null) repository.recordTransaction(new)
                else repository.reviseTransaction(old, new)
            onResult(saved)
        }
    }
}
