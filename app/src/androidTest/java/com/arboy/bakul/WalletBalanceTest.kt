package com.arboy.bakul

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.arboy.bakul.database.AtomDatabase
import com.arboy.bakul.database.Transaction
import com.arboy.bakul.database.Wallet
import com.arboy.bakul.database.WalletDao
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WalletBalanceTest {

    private lateinit var database: AtomDatabase
    private lateinit var dao: WalletDao
    private var cash = 0L
    private var bank = 0L

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AtomDatabase::class.java).build()
        dao = database.walletDao()
        cash = dao.saveWallet(Wallet(null, "Tunai", "", "100000", 1))
        bank = dao.saveWallet(Wallet(null, "Bank", "", "500000", 1))
    }

    @After
    fun tearDown() = database.close()

    private fun expense(amount: Long, wallet: Long = cash) =
        Transaction(null, amount.toString(), "Uang Keluar", "Tunai", "", wallet_id = wallet)

    private suspend fun balance(id: Long) = dao.getWallet(id)!!.saldo.toLong()

    @Test
    fun recordingChangesTheBalance() = runBlocking {
        assertTrue(dao.recordTransaction(expense(30_000)))
        assertTrue(dao.recordTransaction(expense(5_000).copy(type = "Uang Masuk")))
        assertEquals(75_000L, balance(cash))
    }

    @Test
    fun expenseAboveTheBalanceIsRejected() = runBlocking {
        assertFalse(dao.recordTransaction(expense(100_001)))
        assertEquals(100_000L, balance(cash))
        assertTrue(dao.getTransactions().isEmpty())
    }

    @Test
    fun editingTheAmountCorrectsTheBalance() = runBlocking {
        dao.recordTransaction(expense(90_000))
        val saved = dao.getTransactions().single()
        assertTrue(dao.reviseTransaction(saved, saved.copy(nominal = "95000")))
        assertEquals(5_000L, balance(cash))
        assertFalse(dao.reviseTransaction(dao.getTransactions().single(), saved.copy(nominal = "100001")))
        assertEquals(5_000L, balance(cash))
    }

    @Test
    fun movingToAnotherWalletCorrectsBoth() = runBlocking {
        dao.recordTransaction(expense(40_000))
        val saved = dao.getTransactions().single()
        assertTrue(dao.reviseTransaction(saved, saved.copy(wallet_id = bank, wallet_type = "Bank")))
        assertEquals(100_000L, balance(cash))
        assertEquals(460_000L, balance(bank))
    }

    @Test
    fun deletingRestoresTheBalance() = runBlocking {
        dao.recordTransaction(expense(40_000))
        dao.removeTransaction(dao.getTransactions().single())
        assertEquals(100_000L, balance(cash))
        assertTrue(dao.getTransactions().isEmpty())
    }

    @Test
    fun editingAfterTheWalletIsDeletedLeavesOthersAlone() = runBlocking {
        dao.recordTransaction(expense(40_000))
        val saved = dao.getTransactions().single()
        dao.deleteWallet(dao.getWallet(cash)!!)
        assertTrue(dao.reviseTransaction(saved, saved.copy(nominal = "50000", wallet_id = null)))
        assertEquals("50000", dao.getTransactions().single().nominal)
        assertEquals(500_000L, balance(bank))
    }
}
