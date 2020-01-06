package com.czone.squadly.utils

import java.util.*

fun String.capFirst() = this[0].toUpperCase()+this.substring(1).toLowerCase(Locale.UK)
