package com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model

import com.google.gson.annotations.SerializedName

data class NominatimResponse(

    @SerializedName("lat")
    val latitude: String? = null,

    @SerializedName("lon")
    val longitude: String? = null,

    @SerializedName("display_name")
    val displayName: String? = null
)