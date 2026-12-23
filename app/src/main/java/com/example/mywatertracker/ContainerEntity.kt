package com.example.mywatertracker

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Something you drink from: a bottle, cup, glass... with its own nickname and size. */
@Entity(tableName = "container_table")
data class ContainerEntity(
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "volumeMl") val volumeMl: Int,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
