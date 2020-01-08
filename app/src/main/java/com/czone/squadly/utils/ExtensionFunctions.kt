package com.czone.squadly.utils

import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.*

fun String.capFirst() = this[0].toUpperCase()+this.substring(1).toLowerCase(Locale.UK)

fun EditText.getTrimmedText() = this.text.toString().trim()

fun String.showToastLong(context:AppCompatActivity){
    Toast.makeText(context,this,Toast.LENGTH_LONG).show()
}
