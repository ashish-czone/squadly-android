package com.czone.squadly.utils

import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.annotation.DimenRes
import android.util.TypedValue
import com.czone.squadly.utils.Utils


class GridSpacingItemDecoration(
    private val spanCount: Int,
    private val spacing: Int,
    private val includeEdge: Boolean
) : RecyclerView.ItemDecoration() {



    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view) // item position
        val pixels = Utils.dpToPixels( 8f).toInt()
        //val pixels = 10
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
