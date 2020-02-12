package me.neargroup.squadly.models

import me.neargroup.squadly.response_models.user_response.UserResponseModel
import com.google.gson.annotations.SerializedName


data class Squad (

    @SerializedName("_id") var _id : String,
    @SerializedName("create_time") var create_time : Long,
    @SerializedName("user_data1") val user1 : UserResponseModel,
    @SerializedName("user_data2") val user2 : UserResponseModel
)