package com.czone.squadly.response_models.user_response_model


import com.google.gson.annotations.SerializedName

data class UserDetails(
    @SerializedName("about_me")
    var aboutMe: String?,
    @SerializedName("address")
    var address: String?,
    @SerializedName("age")
    var age: Int?,
    @SerializedName("areaCode")
    var areaCode: Int?,
    @SerializedName("city")
    var city: String?,
    @SerializedName("college")
    var college: College?,
    @SerializedName("country")
    var country: String?,
    @SerializedName("created_at")
    var createdAt: String?,
    @SerializedName("emailId")
    var emailId: String?,
    @SerializedName("first_name")
    var firstName: String?,
    @SerializedName("gender")
    var gender: String?,
    @SerializedName("height")
    var height: String?,
    @SerializedName("_id")
    var _id: String,
    @SerializedName("images")
    var images: List<String>,
    @SerializedName("invite_code")
    var inviteCode: String?,
    @SerializedName("is_leader")
    var isLeader: Boolean,
    @SerializedName("last_pair_broken")
    var lastPairBroken: Boolean?,
    @SerializedName("locale")
    var locale: String?,
    @SerializedName("location")
    var location: Location,
    @SerializedName("login_reason")
    var loginReason: Int?,
    @SerializedName("login_type")
    var loginType: String?,
    @SerializedName("match_user_id")
    var matchUserId: String?,
    @SerializedName("name")
    var name: String,
    @SerializedName("Onboarded")
    var onboarded: Boolean,
    @SerializedName("profile_pic")
    var profilePic: String?,
    @SerializedName("squad_id")
    var squadId: String?,
    @SerializedName("state")
    var state: String?,
    @SerializedName("status")
    var status: String?,
    @SerializedName("updated_at")
    var updatedAt: String?,
    @SerializedName("user_type")
    var userType: String?,
    @SerializedName("work")
    var work: Work?,
    @SerializedName("pause") var pause: MutableMap<String, Int>?
)