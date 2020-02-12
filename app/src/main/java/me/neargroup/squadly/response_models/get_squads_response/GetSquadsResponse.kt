package me.neargroup.squadly.response_models.get_squads_response


import com.google.gson.annotations.SerializedName

data class GetSquadsResponse(
    @SerializedName("data")
    var `data`: List<SquadData?>? = null,
    @SerializedName("message")
    var message: String? = null,
    @SerializedName("success")
    var success: Boolean? = null
)