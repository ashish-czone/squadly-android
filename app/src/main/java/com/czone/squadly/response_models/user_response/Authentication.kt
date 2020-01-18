package com.czone.squadly.response_models.user_response


import com.google.gson.annotations.SerializedName

data class Authentication(
    @SerializedName("signature")
    var signature: String?
)