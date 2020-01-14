package com.czone.squadly.models

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
class ChatMessage(
    var id: String?=null,
    var attachmentType:Long?=null,
    var matchId: String?=null,
    var sendName: String?=null,
    var senderId: String?=null,
    var body: String?=null,
    var date: Long?=null,
    var msgStatus: Long?=null
)