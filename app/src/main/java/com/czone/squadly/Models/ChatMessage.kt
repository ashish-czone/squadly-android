package com.czone.squadly.Models

import java.util.*


class ChatMessage(
    var id: String,
    var attachmentType:Long?,
    var matchId: String?,
    var sendName: String?,
    var senderId: String?,
    var body: String?,
    var date: Long?,
    var msgStatus: Long?
)