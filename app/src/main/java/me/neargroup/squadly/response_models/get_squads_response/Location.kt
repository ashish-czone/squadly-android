package me.neargroup.squadly.response_models.get_squads_response


import com.google.gson.annotations.SerializedName

data class Location(
    @SerializedName("coordinates")
    var coordinates: List<Double>? = null,
    @SerializedName("type")
    var type: String? = null
)