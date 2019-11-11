package com.czone.squadly.data

import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.annotation.DimenRes
import android.util.TypedValue



class GridSpacingItemDecoration(
    private val spanCount: Int,
    private val spacing: Int,
    private val includeEdge: Boolean
) : RecyclerView.ItemDecoration() {

    fun dpToPixels(dp: Float): Float{
        // Converts 14 dip into its equivalent px
        val dip = dp

        val px = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dip,
            Resources.getSystem().getDisplayMetrics()
        )
        return px
    }

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view) // item position
        val pixels = dpToPixels(10f).toInt()
        if(position == 1){
            outRect.left = pixels
        }
        if(position == 2){
            outRect.top = pixels
        }
        if(position == 3){
            outRect.top = pixels
            outRect.left = pixels
        }

    }
}
