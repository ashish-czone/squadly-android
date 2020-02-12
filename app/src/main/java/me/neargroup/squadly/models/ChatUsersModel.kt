package me.neargroup.squadly.models

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

// just for json object to POJO classes
@Keep
@IgnoreExtraProperties
class ChatUsersModel(
    var gender: String?=null,
    var name: String?=null,
    var user_id: String?=null,
    var first_name:String=""
)