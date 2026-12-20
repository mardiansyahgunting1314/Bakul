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

    fun saveTodo(wallet: Wallet) {
        viewModelScope.launch {
            repository.saveWallet(wallet)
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

    fun udpateWalletSaldo(saldo: String, wallet: Wallet) {
        viewModelScope.launch {
            repository.updateWalletSaldo(saldo, wallet)
        }
    }

    fun getAllTodoList(): LiveData<List<Wallet>> = allWalletList

    fun getWalletActive(): LiveData<List<Wallet>> = allWalletActive

    fun saveTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.saveTransaction(transaction)
        }
    }

    fun getAllTransaction(): LiveData<List<Transaction>> = allTransactionList

    fun deleteTrans(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTrans(transaction)
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }
}
