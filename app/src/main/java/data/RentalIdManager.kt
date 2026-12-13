package com.example.a212411_nurainanabiha_norizal_Project2.data

import android.content.Context

class RentalIdManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "staymate_rental_ids",
        Context.MODE_PRIVATE
    )

    @Synchronized
    fun getLocalId(cloudId: String): Int {

        require(cloudId.isNotBlank())

        // Preserve the original six demo rental IDs.
        val demoId = cloudId
            .takeIf { it.startsWith("demo_") }
            ?.removePrefix("demo_")
            ?.toIntOrNull()

        if (demoId != null && demoId in 1..6 &&
            cloudId == "demo_$demoId"
        ) {
            return demoId
        }

        val key = "rental_$cloudId"

        // Return existing mapping.
        if (preferences.contains(key)) {
            return preferences.getInt(key, -1)
        }

        // Generate a new local ID.
        val nextId = preferences.getInt(
            "next_rental_id",
            1000
        )

        // Save the mapping persistently.
        val saved = preferences.edit()
            .putInt(key, nextId)
            .putInt("next_rental_id", nextId + 1)
            .commit()

        check(saved) {
            "Unable to save rental ID mapping."
        }

        return nextId
    }
}