package com.czone.squadly.utils

import com.google.gson.JsonObject

data class ResponseStatus(
    var success:Boolean=false,
    var error:Boolean=false,
    var data: JsonObject? =null,
    var errorMessage:String? =null)