package com.czone.squadly.Models
import com.google.gson.annotations.SerializedName
import java.sql.Timestamp

/*
Copyright (c) 2019 Kotlin Data Classes Generated from JSON powered by http://www.json2kotlin.com

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

For support, please feel free to contact me at https://www.linkedin.com/in/syedabsar */


data class UserDetails (

    @SerializedName("_id") var _id : String,
    @SerializedName("created_at") var created_at : String,
    @SerializedName("emailId") var emailId : String?,
    @SerializedName("age") var age : Int,
    @SerializedName("gender") var gender : String?,
    @SerializedName("images") var images : MutableList<String>,
    @SerializedName("is_leader") var is_leader : Boolean,
    @SerializedName("locale") var locale : String,
    @SerializedName("location") var location1 : Location1,
    @SerializedName("login_reason") var login_reason : Int?,
    @SerializedName("login_type") var login_type : String,
    @SerializedName("match_user_id") var match_user_id : String,
    @SerializedName("name") var name : String,
    @SerializedName("about_me") var about_me : String,
    @SerializedName("profile_pic") var profile_pic : String,
    @SerializedName("squad_id") var squad_id : String?,
    @SerializedName("status") var status : String,
    @SerializedName("user_type") var user_type : String,
    @SerializedName("invite_code") var invite_code : String,
    @SerializedName("Onboarded") var Onboarded : Boolean,
    @SerializedName("address") var address : String,
    @SerializedName("city") var city : String,
    @SerializedName("state") var state : String,
    @SerializedName("country") var country : String,
    @SerializedName("areaCode") var areaCode : Int,
    @SerializedName("work") var work : Work?,
    @SerializedName("college") var college : College?,
    @SerializedName("pause") var pause: MutableMap<String, Int>?,
    @SerializedName("last_pair_broken") var last_pair_broken : Boolean
)