package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import androidx.room.withTransaction
import com.example.a212411_nurainanabiha_norizal_Project2.data.database.StayMateDatabase
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.StudentEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RoomEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.RentalWithRooms

class OfflineStayMateRepository(
    private val database: StayMateDatabase
) : StayMateRepository {

    private val studentDao = database.studentDao()
    private val rentalDao = database.rentalDao()
    private val roomDao = database.roomDao()
    private val favoriteDao = database.favoriteDao()

    // =====================================
    // STUDENT ACCOUNTS
    // =====================================

    override fun getAllStudents(): Flow<List<StudentEntity>> =
        studentDao.getAllStudents()

    override fun getStudentbyUsername(
        username: String
    ): Flow<StudentEntity?> =
        studentDao.getStudentbyUsername(username)

    override suspend fun insertStudent(
        student: StudentEntity
    ) {
        studentDao.insert(student)
    }

    // =====================================
    // RENTAL LISTINGS
    // =====================================

    override fun getAllRentals(): Flow<List<RentalEntity>> =
        rentalDao.getAllRentals()

    override fun getRental(
        rentalId: Int
    ): Flow<RentalEntity?> =
        rentalDao.getRental(rentalId)

    override fun getManagedRentals(
        username: String
    ): Flow<List<RentalEntity>> =
        rentalDao.getManagedRentals(username)

    override suspend fun insertRental(
        rental: RentalEntity,
        rooms: List<RoomEntity>
    ): Long = database.withTransaction {

        val rentalId = rentalDao.insert(
            rental.copy(id = 0)
        )

        rooms.forEach { room ->
            roomDao.insert(
                room.copy(rentalId = rentalId.toInt())
            )
        }

        rentalId
    }

    override suspend fun updateRental(
        rental: RentalEntity
    ) {
        rentalDao.update(rental)
    }

    override suspend fun deleteRental(
        rental: RentalEntity
    ) {
        rentalDao.delete(rental)
    }

    // =====================================
    // ROOM MANAGEMENT
    // =====================================

    override fun getAllRooms(): Flow<List<RoomEntity>> =
        roomDao.getAllRooms()

    override fun getRoomsByRental(
        rentalId: Int
    ): Flow<List<RoomEntity>> =
        roomDao.getRoomsByRental(rentalId)

    override suspend fun updateRoom(
        room: RoomEntity
    ) {
        roomDao.update(room)
    }

    // =====================================
    // WISHLIST
    // =====================================

    override fun getAllFavorites(): Flow<List<FavoriteEntity>> =
        favoriteDao.getAllFavorites()

    override fun getFavoriteRentalIds(
        username: String
    ): Flow<List<Int>> =
        favoriteDao.getFavoriteRentalIds(username)

    override suspend fun insertFavorite(
        favorite: FavoriteEntity
    ) {
        favoriteDao.insert(favorite)
    }

    override suspend fun deleteFavorite(
        username: String,
        rentalId: Int
    ) {
        favoriteDao.delete(username, rentalId)
    }

    // =====================================
    // INITIAL DATA
    // =====================================

    override suspend fun seedInitialData(
        students: List<StudentEntity>,
        rentals: List<RentalEntity>,
        rooms: List<RoomEntity>
    ) {
        database.withTransaction {

            studentDao.insertAll(students)

            if (rentalDao.getAllRentals().first().isEmpty()) {
                rentalDao.insertAll(rentals)
                roomDao.insertAll(rooms)
            }
        }
    }

    override fun getRentalsWithRooms(): Flow<List<RentalWithRooms>> =
        rentalDao.getRentalsWithRooms()
}