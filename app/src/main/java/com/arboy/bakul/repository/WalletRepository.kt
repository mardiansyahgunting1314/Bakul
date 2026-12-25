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

    /** Returns false, without saving anything, when the wallet does not have enough money. */
    suspend fun recordTransaction(transaction: Transaction): Boolean =
        walletDao.recordTransaction(transaction)

    /** Returns false, without saving anything, when the wallet does not have enough money. */
    suspend fun reviseTransaction(old: Transaction, new: Transaction): Boolean =
        walletDao.reviseTransaction(old, new)

    suspend fun removeTransaction(transaction: Transaction) {
        walletDao.removeTransaction(transaction)
    }
}
