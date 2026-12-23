package com.example.mywatertracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_table")
data class AccountEntity(
    /** Epoch milliseconds of when the water was drunk. */
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    /** Amount in millilitres. */
    @ColumnInfo(name = "amountMl") val amountMl: Int,
    /** Container nickname at the time (e.g. "Pink Owala x2"), kept even if the container is later edited or deleted. */
    @ColumnInfo(name = "containerName") val containerName: String? = null,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
