package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.StudentEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RoomEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalWithRooms

interface StayMateRepository {

    // =====================================
    // STUDENT ACCOUNTS
    // =====================================

    fun getAllStudents(): Flow<List<StudentEntity>>

    fun getStudentbyUsername(username: String): Flow<StudentEntity?> //letak getStudent by username

    suspend fun insertStudent(student: StudentEntity)

    // =====================================
    // RENTAL LISTINGS
    // =====================================

    fun getAllRentals(): Flow<List<RentalEntity>>

    fun getRental(rentalId: Int): Flow<RentalEntity?>

    fun getManagedRentals(username: String): Flow<List<RentalEntity>>

    suspend fun insertRental(
        rental: RentalEntity,
        rooms: List<RoomEntity>
    ): Long

    suspend fun updateRental(rental: RentalEntity)

    suspend fun deleteRental(rental: RentalEntity)

    // =====================================
    // ROOM MANAGEMENT
    // =====================================

    fun getAllRooms(): Flow<List<RoomEntity>>

    fun getRoomsByRental(rentalId: Int): Flow<List<RoomEntity>>

    suspend fun updateRoom(room: RoomEntity)

    // =====================================
    // WISHLIST
    // =====================================

    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    fun getFavoriteRentalIds(username: String): Flow<List<Int>>

    suspend fun insertFavorite(favorite: FavoriteEntity)

    suspend fun deleteFavorite(username: String, rentalId: Int)

    // =====================================
    // INITIAL DATA
    // =====================================

    suspend fun seedInitialData(
        students: List<StudentEntity>,
        rentals: List<RentalEntity>,
        rooms: List<RoomEntity>
    )

    fun getRentalsWithRooms(): Flow<List<RentalWithRooms>>
}