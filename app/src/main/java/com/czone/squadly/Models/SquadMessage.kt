package com.czone.squadly.Models

import java.util.*


class SquadMessage(
    var id: String,
    //Current user's ID
    var user_id: String,
    //Squad's users
    var user1_name: String?,
    var user1_pic: String?,
    var user2_name: String?,
    var user2_pic: String?,

    //last message sent in this group
    var message: String?,
    var sent: Date?

)