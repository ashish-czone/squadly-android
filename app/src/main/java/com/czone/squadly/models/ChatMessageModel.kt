package com.czone.squadly.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp


// just for json object to POJO classes
@Keep
@IgnoreExtraProperties
class ChatMessageModel(
    var id: String?=null,
    var attachmentType:Long?=null,
    var matchId: String?=null,
    var sendName: String?=null,
    var senderId: String?=null,
    var body: String?=null,
    //var date: Long?=null,
    var msgStatus: Boolean?=null,
    var date:Timestamp?=null
)