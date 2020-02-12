package me.neargroup.squadly.response_models.get_squads_response
import com.google.gson.annotations.SerializedName

data class College (
    @SerializedName("college_name") var college_name : String
)