package com.arboy.bakul.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.arboy.bakul.util.FinanceUtil
import androidx.room.Transaction as Atomic

@Dao
interface WalletDao {

    @Insert
    suspend fun saveWallet(wallet: Wallet): Long

    @Delete
    suspend fun deleteWallet(wallet: Wallet)

    @Query("SELECT * FROM wallet_tb ORDER BY id DESC")
    fun getAllTodoList(): LiveData<List<Wallet>>

    @Query("SELECT * FROM wallet_tb WHERE status = :status")
    fun getWalletActive(status: String): LiveData<List<Wallet>>

    @Query("SELECT * FROM wallet_tb WHERE id = :id")
    suspend fun getWallet(id: Long): Wallet?

    @Query("UPDATE wallet_tb SET saldo=:saldo WHERE id = :id")
    suspend fun updateWalletSaldo(saldo: String, id: Long)

    @Query("UPDATE wallet_tb SET status=:status WHERE id = :id")
    suspend fun updateWalletStatus(status: Int, id: Long)

    @Query("SELECT * FROM transaction_tb ORDER BY id DESC")
    fun getAllTransaction(): LiveData<List<Transaction>>

    @Query("SELECT * FROM transaction_tb ORDER BY id DESC")
    suspend fun getTransactions(): List<Transaction>

    @Insert
    suspend fun insertTransactionRow(transaction: Transaction)

    @Update
    suspend fun updateTransactionRow(transaction: Transaction)

    @Delete
    suspend fun deleteTransactionRow(transaction: Transaction)

    // The functions below keep wallet balances in step with the transaction list.

    @Atomic
    suspend fun recordTransaction(transaction: Transaction): Boolean {
        val wallet = transaction.wallet_id?.let { getWallet(it) } ?: return false
        val effect = FinanceUtil.balanceEffect(transaction.type, transaction.nominal)
        val balance = FinanceUtil.parseAmount(wallet.saldo) + effect
        if (effect < 0 && balance < 0) return false

        updateWalletSaldo(balance.toString(), wallet.id!!)
        insertTransactionRow(transaction)
        return true
    }

    @Atomic
    suspend fun reviseTransaction(old: Transaction, updated: Transaction): Boolean {
        val oldWallet = old.wallet_id?.let { getWallet(it) }
        if (oldWallet == null) {
            // The original wallet is gone, so there is no balance to correct.
            updateTransactionRow(updated.copy(wallet_id = old.wallet_id, wallet_type = old.wallet_type))
            return true
        }

        val newWallet = updated.wallet_id?.let { getWallet(it) } ?: return false
        val restored =
            FinanceUtil.parseAmount(oldWallet.saldo) - FinanceUtil.balanceEffect(old.type, old.nominal)
        val base =
            if (newWallet.id == oldWallet.id) restored else FinanceUtil.parseAmount(newWallet.saldo)
        val effect = FinanceUtil.balanceEffect(updated.type, updated.nominal)
        val balance = base + effect
        if (effect < 0 && balance < 0) return false

        updateWalletSaldo(restored.toString(), oldWallet.id!!)
        updateWalletSaldo(balance.toString(), newWallet.id!!)
        updateTransactionRow(updated)
        return true
    }

    @Atomic
    suspend fun removeTransaction(transaction: Transaction) {
        transaction.wallet_id?.let { getWallet(it) }?.let { wallet ->
            val balance = FinanceUtil.parseAmount(wallet.saldo) -
                FinanceUtil.balanceEffect(transaction.type, transaction.nominal)
            updateWalletSaldo(balance.toString(), wallet.id!!)
        }
        deleteTransactionRow(transaction)
    }
}
