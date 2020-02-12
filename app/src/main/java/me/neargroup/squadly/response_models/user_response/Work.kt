package me.neargroup.squadly.response_models.user_response


import com.google.gson.annotations.SerializedName

data class Work(
    @SerializedName("company_name")
    var companyName: String?,
    @SerializedName("job_profile")
    var jobProfile: String?
)