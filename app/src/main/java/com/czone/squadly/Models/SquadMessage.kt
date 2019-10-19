package com.czone.squadly.Models

import java.util.*


class SquadMessage(
    var id: String,
    //Current user's ID
    var user_id: Long,
    //Squad's users
    var user1_pic: String?,
    var user2_pic: String?,

    //last message sent in this group
    var message: String?,
    var sent: Long?

)