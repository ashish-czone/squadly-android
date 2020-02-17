package me.neargroup.squadly.utils

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Build
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import java.text.SimpleDateFormat
import java.util.*


fun String.capFirst() = this[0].toUpperCase() + this.substring(1).toLowerCase(Locale.UK)

fun EditText.getTrimmedText() = this.text.toString().trim()

fun String.showToastLong(context: AppCompatActivity) {
    Toast.makeText(context, this.replace(AppConstants.BASE_URL_NOT_FOR_TOAST,""), Toast.LENGTH_LONG).show()
}

fun EditText.checkWithET(checkValue: String?): Boolean {

    return if (checkValue != null && checkValue != this.getTrimmedText())
        true
    else checkValue == null && this.getTrimmedText() != ""

}

@Suppress("DEPRECATION")
fun Drawable.setColorFilter(color: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        this.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_IN)
    } else {
        this.setColorFilter(color, PorterDuff.Mode.SRC_IN)
    }
}

fun UserResponseModel?.getCurrentTime(): String? {

    if (this?.userDetails?.updatedAt == null && this?.userDetails?.createdAt == null)
        return System.currentTimeMillis().toString()
    else if (this.userDetails.updatedAt == null) return this.userDetails.createdAt!!
    else return this.userDetails.updatedAt!!

}

fun Long.showTime(): String {
    val messageTime = Calendar.getInstance()
    val currentTime = Calendar.getInstance()
    currentTime.time = Date()
    messageTime.time = Date(this)  // message time "this"
    val year = messageTime.get(Calendar.YEAR)
    val yearNow = currentTime.get(Calendar.YEAR)
    val yearDiff = yearNow - year
    return if (yearDiff != 0) { // if year is not 0 then show full date
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))
    } else {
        val monthNow = currentTime.get(Calendar.MONTH)
        val month = messageTime.get(Calendar.MONTH)
        val monthDiff = monthNow - month
        if (monthDiff != 0) {  // if month is not 0 then show day and month
            SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
        } else { // other wise show today time, yesterday and day/month
            val dayNow = currentTime.get(Calendar.DAY_OF_MONTH)
            val day = messageTime.get(Calendar.DAY_OF_MONTH)
            when (dayNow - day) {
                0 -> "Today"
                1 -> "Yesterday"
                else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
            }
        }
    }
}

fun Long.pauseRemaining(): String {
    val hrs = this / 3600
    return if (hrs > 48) "${hrs / 24} days & ${hrs % 24} hours." else "$hrs hours."
}