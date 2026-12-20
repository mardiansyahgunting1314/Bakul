package com.arboy.bakul.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Wallet::class, Transaction::class], version = 4, exportSchema = false)
abstract class AtomDatabase : RoomDatabase() {

    abstract fun walletDao(): WalletDao

    companion object {
        private var INSTANCE: AtomDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transaction_tb ADD COLUMN category TEXT NOT NULL DEFAULT 'Lainnya'")
                db.execSQL("ALTER TABLE transaction_tb ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AtomDatabase? {
            if (INSTANCE == null) {
                synchronized(AtomDatabase::class) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AtomDatabase::class.java,
                        "bakul_db"
                    )
                        .addMigrations(MIGRATION_3_4)
                        .fallbackToDestructiveMigration()
                        .build()
                }
            }
            return INSTANCE
        }
    }
}
