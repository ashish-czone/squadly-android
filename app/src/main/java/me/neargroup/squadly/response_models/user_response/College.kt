package me.neargroup.squadly.response_models.user_response


import com.google.gson.annotations.SerializedName

data class College(
    @SerializedName("college_name")
    var collegeName: String?
)