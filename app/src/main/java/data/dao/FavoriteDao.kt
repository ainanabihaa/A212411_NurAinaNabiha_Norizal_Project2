package com.example.a212411_nurainanabiha_norizal_Project2.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("""
        DELETE FROM favorites
        WHERE username = :username
        AND rentalId = :rentalId
    """)
    suspend fun delete(username: String, rentalId: Int)

    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT rentalId FROM favorites WHERE username = :username")
    fun getFavoriteRentalIds(username: String): Flow<List<Int>>
}