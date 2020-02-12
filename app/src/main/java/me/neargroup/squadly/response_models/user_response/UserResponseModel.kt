package me.neargroup.squadly.response_models.user_response

import com.google.gson.annotations.SerializedName


data class UserResponseModel (

    @SerializedName("authentication") var authentication : Authentication?=null,
    @SerializedName("isNewUser") var isNewUser : Boolean?=null,
    @SerializedName("is_invite_code_linked") var is_invite_code_linked : Boolean?=null,
    @SerializedName("message") var message : String?,
    @SerializedName("success") var success : Boolean,
    @SerializedName("error") var error : String?="",
    @SerializedName("userDetails") var userDetails : UserDetails
)
