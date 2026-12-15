package com.example.a212411_nurainanabiha_norizal_Project2.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.SavedRentalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedRentalDao {

    // =====================================
    // SAVE OR UPDATE RENTAL
    // =====================================

    @Upsert
    suspend fun upsert(savedRental: SavedRentalEntity)

    // =====================================
    // OBSERVE ACCOUNT WISHLIST
    // =====================================

    @Query("""
        SELECT * FROM saved_rentals
        WHERE accountUid = :accountUid
        ORDER BY savedAt DESC
    """)
    fun getSavedRentals(
        accountUid: String
    ): Flow<List<SavedRentalEntity>>

    // =====================================
    // RETRIEVE SPECIFIC SAVED RENTAL
    // =====================================

    @Query("""
        SELECT * FROM saved_rentals
        WHERE accountUid = :accountUid
        AND cloudId = :cloudId
        LIMIT 1
    """)
    suspend fun getSavedRental(
        accountUid: String,
        cloudId: String
    ): SavedRentalEntity?

    // =====================================
    // REMOVE SAVED RENTAL
    // =====================================

    @Query("""
        DELETE FROM saved_rentals
        WHERE accountUid = :accountUid
        AND cloudId = :cloudId
    """)
    suspend fun deleteSavedRental(
        accountUid: String,
        cloudId: String
    )
}