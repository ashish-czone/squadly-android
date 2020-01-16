package com.czone.squadly.response_models.user_response_model


import com.google.gson.annotations.SerializedName

data class Location(
    @SerializedName("coordinates")
    var coordinates: List<Double?>?,
    @SerializedName("type")
    var type: String?
)