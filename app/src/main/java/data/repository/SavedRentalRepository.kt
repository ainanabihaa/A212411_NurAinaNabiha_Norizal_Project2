package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.database.StayMateDatabase
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.SavedRentalEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.mapper.toSavedRentalEntity

class SavedRentalRepository(context: Context) {

    private val appContext = context.applicationContext

    private val savedRentalDao =
        StayMateDatabase.getDatabase(appContext)
            .savedRentalDao()

    private val wishlistMutex = Mutex()

    // =====================================
    // OBSERVE SAVED RENTALS
    // =====================================

    fun getSavedRentals(
        accountUid: String
    ): Flow<List<SavedRentalEntity>> {

        return savedRentalDao.getSavedRentals(accountUid)
    }

    // =====================================
    // TOGGLE SAVED RENTAL
    // =====================================

    suspend fun toggleSavedRental(
        accountUid: String,
        rental: Rental
    ) = wishlistMutex.withLock {

        require(accountUid.isNotBlank())
        require(rental.cloudId.isNotBlank())

        val existing = savedRentalDao.getSavedRental(
            accountUid = accountUid,
            cloudId = rental.cloudId
        )

        if (existing != null) {

            savedRentalDao.deleteSavedRental(
                accountUid = accountUid,
                cloudId = rental.cloudId
            )

        } else {

            savedRentalDao.upsert(
                rental.toSavedRentalEntity(
                    context = appContext,
                    accountUid = accountUid
                )
            )
        }
    }

    // =====================================
    // REMOVE SAVED RENTAL
    // =====================================

    suspend fun removeSavedRental(
        accountUid: String,
        cloudId: String
    ) = wishlistMutex.withLock {

        savedRentalDao.deleteSavedRental(
            accountUid = accountUid,
            cloudId = cloudId
        )
    }

    // Save a legacy favorite without toggling an existing record.
    suspend fun migrateLegacyFavorite(
        accountUid: String,
        rental: Rental
    ) = wishlistMutex.withLock {

        require(accountUid.isNotBlank())
        require(rental.cloudId.isNotBlank())

        val existing = savedRentalDao.getSavedRental(
            accountUid,
            rental.cloudId
        )

        if (existing == null) {

            savedRentalDao.upsert(
                rental.toSavedRentalEntity(
                    context = appContext,
                    accountUid = accountUid
                )
            )
        }
    }

    // =====================================
    // REFRESH EXISTING CACHED RENTAL
    // =====================================

    suspend fun refreshSavedRental(
        accountUid: String,
        rental: Rental
    ) = wishlistMutex.withLock {

        val existing = savedRentalDao.getSavedRental(
            accountUid = accountUid,
            cloudId = rental.cloudId
        ) ?: return@withLock

        savedRentalDao.upsert(
            rental.toSavedRentalEntity(
                context = appContext,
                accountUid = accountUid,
                savedAt = existing.savedAt
            )
        )
    }
}