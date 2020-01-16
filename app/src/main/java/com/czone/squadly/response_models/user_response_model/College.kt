package com.czone.squadly.response_models.user_response_model


import com.google.gson.annotations.SerializedName

data class College(
    @SerializedName("college_name")
    var collegeName: String?
)