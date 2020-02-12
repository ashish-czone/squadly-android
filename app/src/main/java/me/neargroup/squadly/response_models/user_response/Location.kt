package me.neargroup.squadly.response_models.user_response


import com.google.gson.annotations.SerializedName

data class Location(
    @SerializedName("coordinates")
    var coordinates: List<Double>,
    @SerializedName("type")
    var type: String?
)