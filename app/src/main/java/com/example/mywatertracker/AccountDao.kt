package com.example.mywatertracker

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM account_table ORDER BY timestamp DESC, id DESC")
    fun getAll(): Flow<List<AccountEntity>>

    @Insert
    suspend fun insertAll(accounts: List<AccountEntity>)

    @Insert
    suspend fun insert(account: AccountEntity)

    @Query("DELETE FROM account_table")
    suspend fun deleteAll()
}
