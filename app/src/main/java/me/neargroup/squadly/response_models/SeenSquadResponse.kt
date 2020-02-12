package me.neargroup.squadly.response_models


import com.google.gson.annotations.SerializedName

data class SeenSquadResponse(
    @SerializedName("is_squad_group")
    var isSquadGroup: Boolean?=false,
    @SerializedName("match_id")
    var matchId: String?=null,
    @SerializedName("message")
    var message: String,
    @SerializedName("success")
    var success: Boolean
)