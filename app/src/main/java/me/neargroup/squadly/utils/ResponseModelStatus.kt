package me.neargroup.squadly.utils

data class ResponseModelStatus(
    var success:Boolean=false,
    var error:Boolean=false,
    var data: Any? =null,
    var errorMessage:String? =null)