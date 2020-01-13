package com.czone.squadly.utils

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Build
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.*


fun String.capFirst() = this[0].toUpperCase()+this.substring(1).toLowerCase(Locale.UK)

fun EditText.getTrimmedText() = this.text.toString().trim()

fun String.showToastLong(context:AppCompatActivity){
    Toast.makeText(context,this,Toast.LENGTH_LONG).show()
}

fun EditText.checkWithET(checkValue:String?):Boolean{

    return if(checkValue!=null && checkValue != this.getTrimmedText())
        true
    else checkValue == null && this.getTrimmedText() != ""

}

fun Drawable.setColorFilter(color: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        this.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_IN)
    } else {
        this.setColorFilter(color, PorterDuff.Mode.SRC_IN)
    }
}