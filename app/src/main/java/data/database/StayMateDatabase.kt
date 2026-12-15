package com.example.a212411_nurainanabiha_norizal_Project2.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.StudentDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.RentalDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.RoomDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.FavoriteDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.SavedRentalDao

import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.StudentEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RoomEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.SavedRentalEntity

@Database(
    entities = [
        StudentEntity::class,
        RentalEntity::class,
        RoomEntity::class,
        FavoriteEntity::class,
        SavedRentalEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StayMateDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun rentalDao(): RentalDao
    abstract fun roomDao(): RoomDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun savedRentalDao(): SavedRentalDao

    companion object {

        @Volatile
        private var Instance: StayMateDatabase? = null

        // =====================================
        // DATABASE MIGRATION: VERSION 1 TO 2
        // =====================================

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_rentals` (
                        `accountUid` TEXT NOT NULL,
                        `cloudId` TEXT NOT NULL,
                        `rentalId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `locationRange` TEXT NOT NULL,
                        `rentalPrice` TEXT NOT NULL,
                        `posterName` TEXT NOT NULL,
                        `imageKey` TEXT NOT NULL,
                        `bedrooms` TEXT NOT NULL,
                        `bathrooms` TEXT NOT NULL,
                        `housemates` TEXT NOT NULL,
                        `furnishing` TEXT NOT NULL,
                        `wifi` TEXT NOT NULL,
                        `deposit` TEXT NOT NULL,
                        `tenantPreference` TEXT NOT NULL,
                        `roomsJson` TEXT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `isDemo` INTEGER NOT NULL,
                        `address` TEXT NOT NULL,
                        `latitude` REAL,
                        `longitude` REAL,
                        `savedAt` INTEGER NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`accountUid`, `cloudId`)
                    )
                    """.trimIndent()
                )
            }
        }

        // =====================================
        // DATABASE SINGLETON
        // =====================================

        fun getDatabase(context: Context): StayMateDatabase {

            return Instance ?: synchronized(this) {

                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StayMateDatabase::class.java,
                    "staymate_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}