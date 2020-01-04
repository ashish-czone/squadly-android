package com.czone.squadly.utils

import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import com.czone.squadly.adapters.RecyclerViewAdapter
import com.czone.squadly.R

class ItemMoveCallback(private val mAdapter: RecyclerViewAdapter) : ItemTouchHelper.Callback() {

    override fun isLongPressDragEnabled(): Boolean {
        return true
    }

    override fun isItemViewSwipeEnabled(): Boolean {
        return false
    }


    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, i: Int) {

    }

    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {

        val dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.START or ItemTouchHelper.END
        return ItemTouchHelper.Callback.makeMovementFlags(dragFlags, 0)
    }



    override fun onMove(
        recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        if(mAdapter.data.lastIndex > viewHolder.adapterPosition && mAdapter.data.lastIndex > target.adapterPosition){
            mAdapter.onRowMoved(viewHolder.adapterPosition, target.adapterPosition)
            return true
        }else{
            return false
        }

    }

    override fun onSelectedChanged(
        viewHolder: RecyclerView.ViewHolder?,
        actionState: Int
    ) {


        if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
            if (viewHolder is RecyclerViewAdapter.MyViewHolder) {
                val myViewHolder = viewHolder as RecyclerViewAdapter.MyViewHolder?
                mAdapter.onRowSelected(myViewHolder!!)
                viewHolder.rowView.clipToOutline = true
                viewHolder.rowView.alpha = 0.5f
                viewHolder.rowView.setBackgroundResource(R.drawable.image_card_bg)
            }

        }

        super.onSelectedChanged(viewHolder, actionState)
    }

    override fun clearView(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ) {
        super.clearView(recyclerView, viewHolder)

        if (viewHolder is RecyclerViewAdapter.MyViewHolder) {
            mAdapter.onRowClear(viewHolder)
            viewHolder.rowView.clipToOutline = true
            viewHolder.rowView.alpha = 1.0f
            viewHolder.rowView.setBackgroundResource(R.drawable.image_card_bg)
        }
    }

    interface ItemTouchHelperContract {

        fun onRowMoved(fromPosition: Int, toPosition: Int)
        fun onRowSelected(myViewHolder: RecyclerViewAdapter.MyViewHolder)
        fun onRowClear(myViewHolder: RecyclerViewAdapter.MyViewHolder)

    }

}