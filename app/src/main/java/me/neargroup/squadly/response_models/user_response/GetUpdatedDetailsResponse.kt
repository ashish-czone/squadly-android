package me.neargroup.squadly.response_models.user_response

import com.google.gson.annotations.SerializedName

class GetUpdatedDetailsResponse(

    @SerializedName("authentication") var authentication : Authentication?,
    @SerializedName("isNewUser") var isNewUser : Boolean?,
    @SerializedName("is_invite_code_linked") var is_invite_code_linked : Boolean?,
    @SerializedName("message") var message : String?,
    @SerializedName("success") var success : Boolean,
    @SerializedName("error") var error : String?,
    @SerializedName("userDetails") var userDetails : UserDetails,
    @SerializedName("partnerUserDetails") var partnerUserDetails: UserDetails?=null
)