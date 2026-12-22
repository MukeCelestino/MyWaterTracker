package com.example.mywatertracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_table")
data class AccountEntity(
    /** Epoch milliseconds of when the water was drunk. */
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    /** Number of cups. */
    @ColumnInfo(name = "amountDrank") val amountDrank: Int,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
