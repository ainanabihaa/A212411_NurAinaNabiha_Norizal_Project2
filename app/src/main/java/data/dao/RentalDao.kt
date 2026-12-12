package com.example.a212411_nurainanabiha_norizal_Project2.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Transaction
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalWithRooms

@Dao
interface RentalDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(rental: RentalEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(rentals: List<RentalEntity>)

    @Update
    suspend fun update(rental: RentalEntity)

    @Delete
    suspend fun delete(rental: RentalEntity)

    @Query("SELECT * FROM rentals ORDER BY id ASC")
    fun getAllRentals(): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE id = :rentalId")
    fun getRental(rentalId: Int): Flow<RentalEntity?>

    @Query("SELECT * FROM rentals WHERE posterName = :username")
    fun getManagedRentals(username: String): Flow<List<RentalEntity>>

    @Transaction
    @Query("SELECT * FROM rentals ORDER BY id ASC")
    fun getRentalsWithRooms(): Flow<List<RentalWithRooms>>
}