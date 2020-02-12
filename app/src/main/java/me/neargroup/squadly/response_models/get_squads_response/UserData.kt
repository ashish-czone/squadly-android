package me.neargroup.squadly.response_models.get_squads_response


import com.google.gson.annotations.SerializedName

data class UserData(
    @SerializedName("userDetails")
    var userDetails: UserDetails? = null
)