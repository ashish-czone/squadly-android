package com.czone.squadly.response_models.user_response_model


import com.google.gson.annotations.SerializedName

data class Work(
    @SerializedName("company_name")
    var companyName: String?,
    @SerializedName("job_profile")
    var jobProfile: String?
)