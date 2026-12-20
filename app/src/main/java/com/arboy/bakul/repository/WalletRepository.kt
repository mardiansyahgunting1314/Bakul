package com.arboy.bakul.repository

import android.app.Application
import androidx.lifecycle.LiveData
import com.arboy.bakul.database.AtomDatabase
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.database.WalletDao

class WalletRepository(application: Application) {

    private val walletDao: WalletDao
    private val allWallets: LiveData<List<Wallet>>
    private val allWalletsWhereStatus: LiveData<List<Wallet>>
    private val allTransaction: LiveData<List<Transaction>>

    init {
        val database = AtomDatabase.getInstance(application.applicationContext)
        walletDao = database!!.walletDao()
        allTransaction = walletDao.getAllTransaction()
        allWallets = walletDao.getAllTodoList()
        allWalletsWhereStatus = walletDao.getWalletActive("1")
    }

    fun getWalletList(): LiveData<List<Wallet>> = allWallets

    fun getWalletActive(): LiveData<List<Wallet>> = allWalletsWhereStatus

    fun getTransactionList(): LiveData<List<Transaction>> = allTransaction

    suspend fun saveWallet(wallet: Wallet) {
        walletDao.saveWallet(wallet)
    }

    suspend fun deleteWallets(wallet: Wallet) {
        walletDao.deleteWallet(wallet)
    }

    suspend fun updateWalletStatus(status: Int, wallet: Wallet) {
        wallet.id?.let { walletDao.updateWalletStatus(status, it) }
    }

    suspend fun updateWalletSaldo(saldo: String, wallet: Wallet) {
        wallet.id?.let { walletDao.updateWalletSaldo(saldo, it) }
    }

    suspend fun saveTransaction(transaction: Transaction) {
        walletDao.saveTransaction(transaction)
    }

    suspend fun deleteTrans(transaction: Transaction) {
        walletDao.deleteTrans(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        walletDao.updateTransaction(transaction)
    }
}
