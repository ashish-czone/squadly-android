package com.czone.squadly.utils.pin


import android.content.res.Resources

/**
 * Created by poovam-5255 on 3/3/2018.
 *
 * Util class to contain helper methods
 */

object Util {
    fun dpToPx(dp: Float): Float {
        return dp * Resources.getSystem().displayMetrics.density
    }
}