package com.example.mywatertracker

data class Accnt(
    val timestamp: Long,
    val amountMl: Int,
    val containerLabel: String? = null
) : java.io.Serializable
