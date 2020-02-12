package me.neargroup.squadly.response_models


import com.google.gson.annotations.SerializedName

data class NormalStatusResponse(
    @SerializedName("message")
    var message: String?,
    @SerializedName("success")
    var success: Boolean,
    @SerializedName("error")
    var error: String?=""
)