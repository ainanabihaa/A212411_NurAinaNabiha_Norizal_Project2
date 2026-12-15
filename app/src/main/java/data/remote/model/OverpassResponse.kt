package com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model

import com.google.gson.annotations.SerializedName

// =====================================
// OVERPASS API RESPONSE
// =====================================

data class OverpassResponse(

    @SerializedName("elements")
    val elements: List<OverpassElement>? = null,

    @SerializedName("remark")
    val remark: String? = null
)

// =====================================
// INDIVIDUAL OSM ELEMENT
// =====================================

data class OverpassElement(

    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("lat")
    val latitude: Double? = null,

    @SerializedName("lon")
    val longitude: Double? = null,

    @SerializedName("center")
    val center: OverpassCenter? = null,

    @SerializedName("tags")
    val tags: Map<String, String>? = null
)

// =====================================
// CENTER COORDINATES
// =====================================

data class OverpassCenter(

    @SerializedName("lat")
    val latitude: Double? = null,

    @SerializedName("lon")
    val longitude: Double? = null
)