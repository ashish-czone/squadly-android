package com.czone.squadly.utils

import com.google.gson.JsonObject

data class ResponseModelStatus(
    var success:Boolean=false,
    var error:Boolean=false,
    var data: Any? =null,
    var errorMessage:String? =null)