package com.czone.squadly.models
import com.google.gson.annotations.SerializedName


data class User (

    @SerializedName("authentication") var authentication : Authentication?,
    @SerializedName("isNewUser") var isNewUser : Boolean?,
    @SerializedName("is_invite_code_linked") var is_invite_code_linked : Boolean?,
    @SerializedName("message") var message : String?,
    @SerializedName("success") var success : Boolean,
    @SerializedName("userDetails") var userDetails : UserDetails
)
