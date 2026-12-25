package com.arboy.bakul.database

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "transaction_tb")
@Parcelize
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long?,
    @ColumnInfo(name = "nominal") val nominal: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "wallet_type") val wallet_type: String,
    @ColumnInfo(name = "desc") val desc: String,
    @ColumnInfo(name = "category") val category: String = "Lainnya",
    @ColumnInfo(name = "createdAt") val createdAt: Long = System.currentTimeMillis(),
    /** Null for older records whose wallet could not be identified. */
    @ColumnInfo(name = "wallet_id") val wallet_id: Long? = null
) : Parcelable
