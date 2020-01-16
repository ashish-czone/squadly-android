package com.czone.squadly.response_models.user_response_model


import com.google.gson.annotations.SerializedName

data class UserResponseModel(
    @SerializedName("authentication")
    var authentication: Authentication?,
    @SerializedName("isNewUser")
    var isNewUser: Boolean?,
    @SerializedName("message")
    var message: String?,
    @SerializedName("Onboarded")
    var onboarded: Boolean?,
    @SerializedName("success")
    var success: Boolean?,
    @SerializedName("userDetails")
    var userDetails: UserDetails?
)