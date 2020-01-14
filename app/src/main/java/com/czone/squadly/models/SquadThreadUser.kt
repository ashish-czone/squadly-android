package com.czone.squadly.models

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
class SquadThreadUser(
    var gender: String?=null,
    var name: String?=null,
    var user_id: String?=null,
    var first_name:String=""
)