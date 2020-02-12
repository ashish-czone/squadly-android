package me.neargroup.squadly.response_models


import com.google.gson.annotations.SerializedName

data class CheckInviteCodeResponse(
    @SerializedName("message")
    var message: String?,
    @SerializedName("name")
    var name: String?,
    @SerializedName("success")
    var success: Boolean?,
    @SerializedName("user_id")
    var userId: String?
)