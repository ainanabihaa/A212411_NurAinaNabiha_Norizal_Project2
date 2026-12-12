package com.example.a212411_nurainanabiha_norizal_Project2.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.StudentDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.RentalDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.RoomDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.dao.FavoriteDao
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.StudentEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RoomEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity

@Database(
    entities = [
        StudentEntity::class,
        RentalEntity::class,
        RoomEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StayMateDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun rentalDao(): RentalDao
    abstract fun roomDao(): RoomDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {

        @Volatile
        private var Instance: StayMateDatabase? = null

        fun getDatabase(context: Context): StayMateDatabase {
            return Instance ?: synchronized(this) {
                Instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StayMateDatabase::class.java,
                    "staymate_database"
                )
                    .build()
                    .also { Instance = it }
            }
        }
    }
}