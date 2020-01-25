package com.czone.squadly.utils

import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import com.czone.squadly.adapters.ProfilePicsGridAdapter
import com.czone.squadly.R
import com.czone.squadly.adapters.ProfilePicsGridTempAdapter

class ItemMoveCallback(private val mAdapter: ProfilePicsGridTempAdapter) :
    ItemTouchHelper.Callback() {

    override fun isLongPressDragEnabled(): Boolean {
        return true
    }

    override fun isItemViewSwipeEnabled(): Boolean {
        return false
    }


    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

    }


    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        val dragFlags =
            if (viewHolder.adapterPosition < mAdapter.imagesList.size)
                ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.START or ItemTouchHelper.END
            else 0
        return makeMovementFlags(dragFlags, 0)
    }


    override fun onMove(
        recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        return if (mAdapter.imagesList.size >
            kotlin.math.abs(viewHolder.adapterPosition - target.adapterPosition)
            && target.adapterPosition < mAdapter.imagesList.size
        ) {
            mAdapter.onRowMoved(viewHolder.adapterPosition, target.adapterPosition)
            true
        } else false

    }

    override fun onSelectedChanged(
        viewHolder: RecyclerView.ViewHolder?,
        actionState: Int
    ) {


        if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
            if (viewHolder is ProfilePicsGridAdapter.MyViewHolder) {
                val myViewHolder = viewHolder as ProfilePicsGridTempAdapter.MyViewHolder?
                mAdapter.onRowSelected(myViewHolder!!)
                viewHolder.containerView.clipToOutline = true
                viewHolder.containerView.alpha = 0.5f
                viewHolder.containerView.setBackgroundResource(R.drawable.image_card_bg)
            }

        }

        super.onSelectedChanged(viewHolder, actionState)
    }

    override fun clearView(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ) {
        super.clearView(recyclerView, viewHolder)

        if (viewHolder is ProfilePicsGridTempAdapter.MyViewHolder) {
            mAdapter.onRowClear(viewHolder)
            viewHolder.containerView.clipToOutline = true
            viewHolder.containerView.alpha = 1.0f
            viewHolder.containerView.setBackgroundResource(R.drawable.image_card_bg)
        }
    }

    interface ItemTouchHelperContract {

        fun onRowMoved(fromPosition: Int, toPosition: Int)
        fun onRowSelected(myViewHolder: ProfilePicsGridTempAdapter.MyViewHolder)
        fun onRowClear(myViewHolder: ProfilePicsGridTempAdapter.MyViewHolder)

    }

}
