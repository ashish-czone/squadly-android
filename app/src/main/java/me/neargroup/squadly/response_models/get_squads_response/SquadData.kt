package me.neargroup.squadly.response_models.get_squads_response


import com.google.gson.annotations.SerializedName

data class SquadData(
    @SerializedName("_id")
    var _id: String? = null,
    @SerializedName("location")
    var location: Location? = null,
    @SerializedName("Onboarded")
    var onboarded: Boolean? = null,
    @SerializedName("user_data1")
    var userData1: UserData? = null,
    @SerializedName("user_data2")
    var userData2: UserData? = null,
    @SerializedName("user_id1")
    var userId1: String? = null,
    @SerializedName("user_id2")
    var userId2: String? = null,
    @SerializedName("user_type_code")
    var userTypeCode: Int? = null,
    @SerializedName("yob")
    var yob: Int? = null
)