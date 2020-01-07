package com.czone.squadly.utils

import android.widget.EditText
import java.util.*

fun String.capFirst() = this[0].toUpperCase()+this.substring(1).toLowerCase(Locale.UK)

fun EditText.getTrimmedText() = this.text.toString().trim()
