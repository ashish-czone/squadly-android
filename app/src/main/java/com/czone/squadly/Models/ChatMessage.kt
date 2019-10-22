package com.czone.squadly.Models

import java.util.*


class ChatMessage(
    var id: String,
    var chatRoomId: String?,
    var senderId: String?,
    var message: String?,
    var sent: Date?
)