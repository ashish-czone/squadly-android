package com.czone.squadly.models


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