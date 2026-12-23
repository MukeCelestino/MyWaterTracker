package com.example.mywatertracker

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [AccountEntity::class, ContainerEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao
    abstract fun containerDao(): ContainerDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * v1 stored time and amount as free text. v2 stores a timestamp and an integer amount.
         * Old time text can't be parsed, so old rows get "now" (+id to keep their order);
         * non-numeric amounts become 0.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE account_table_new (" +
                        "timestamp INTEGER NOT NULL, " +
                        "amountDrank INTEGER NOT NULL, " +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)"
                )
                database.execSQL(
                    "INSERT INTO account_table_new (timestamp, amountDrank, id) " +
                        "SELECT (strftime('%s','now') * 1000) + id, " +
                        "CAST(amountDrank AS INTEGER), id FROM account_table"
                )
                database.execSQL("DROP TABLE account_table")
                database.execSQL("ALTER TABLE account_table_new RENAME TO account_table")
            }
        }

        /**
         * v3: amounts move from whole cups to millilitres (1 cup = 8 fl oz), entries remember which
         * container they came from, and a container table is added with a starter "Cup".
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE container_table (" +
                        "name TEXT NOT NULL, " +
                        "volumeMl INTEGER NOT NULL, " +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)"
                )
                database.execSQL("INSERT INTO container_table (name, volumeMl) VALUES ('Cup', ${Volume.cupsToMl(1)})")
                database.execSQL(
                    "CREATE TABLE account_table_new (" +
                        "timestamp INTEGER NOT NULL, " +
                        "amountMl INTEGER NOT NULL, " +
                        "containerName TEXT, " +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL)"
                )
                database.execSQL(
                    "INSERT INTO account_table_new (timestamp, amountMl, containerName, id) " +
                        "SELECT timestamp, CAST(ROUND(amountDrank * ${Volume.ML_PER_CUP}) AS INTEGER), " +
                        "CASE WHEN amountDrank > 1 THEN 'Cup \u00D7' || amountDrank ELSE 'Cup' END, id " +
                        "FROM account_table"
                )
                database.execSQL("DROP TABLE account_table")
                database.execSQL("ALTER TABLE account_table_new RENAME TO account_table")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java, "Accounts-db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : RoomDatabase.Callback() {
                    // Fresh installs start with one container so the Add screen is usable.
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("INSERT INTO container_table (name, volumeMl) VALUES ('Cup', ${Volume.cupsToMl(1)})")
                    }
                })
                .build()
    }
}
