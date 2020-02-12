package me.neargroup.squadly.response_models.get_squads_response


import com.google.gson.annotations.SerializedName

data class UserDetails(
    @SerializedName("address")
    var address: String? = null,
    @SerializedName("age")
    var age: Int? = null,
    @SerializedName("areaCode")
    var areaCode: Int? = null,
    @SerializedName("city")
    var city: String? = null,
    @SerializedName("country")
    var country: String? = null,
    @SerializedName("created_at")
    var createdAt: String? = null,
    @SerializedName("emailId")
    var emailId: String? = null,
    @SerializedName("first_name")
    var firstName: String? = null,
    @SerializedName("gender")
    var gender: String? = null,
    @SerializedName("_id")
    var id: String? = null,
    @SerializedName("images")
    var images: List<String?>? = null,
    @SerializedName("invite_code")
    var inviteCode: String? = null,
    @SerializedName("is_leader")
    var isLeader: Boolean? = null,
    @SerializedName("locale")
    var locale: String? = null,
    @SerializedName("location")
    var location: Location? = null,
    @SerializedName("login_reason")
    var loginReason: Int? = null,
    @SerializedName("login_type")
    var loginType: String? = null,
    @SerializedName("match_user_id")
    var matchUserId: String? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("Onboarded")
    var onboarded: Boolean? = null,
    @SerializedName("profile_pic")
    var profilePic: String? = null,
    @SerializedName("squad_id")
    var squadId: String? = null,
    @SerializedName("state")
    var state: String? = null,
    @SerializedName("status")
    var status: String? = null,
    @SerializedName("user_type")
    var userType: String? = null,
    @SerializedName("work")
    var work: Work?= null,
    @SerializedName("college")
    var college: College?= null,
    @SerializedName("about_me") var about_me : String
    )