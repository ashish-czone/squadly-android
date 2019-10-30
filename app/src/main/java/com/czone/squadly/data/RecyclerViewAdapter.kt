package com.czone.squadly.data

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.R
import java.util.*
import kotlin.collections.ArrayList


class RecyclerViewAdapter(private val mContext: Context, private val data: ArrayList<String>) :
    RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder>(),
    ItemMoveCallback.ItemTouchHelperContract {

    inner class MyViewHolder(internal var rowView: View) : RecyclerView.ViewHolder(rowView) {

        //val mTitle: TextView = rowView.findViewById(R.id.txtTitle)
        val plusBtn: ImageView = rowView.findViewById(R.id.plusBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.cardview_row, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        holder.plusBtn.setOnClickListener {
            (mContext as EditYourProfileScreen).openImageSelection(holder.plusBtn, position)
        }
    }


    override fun getItemCount(): Int {
        return data.size
    }


    override fun onRowMoved(fromPosition: Int, toPosition: Int) {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(data, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(data, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
    }

    override fun onRowSelected(myViewHolder: MyViewHolder) {
        myViewHolder.rowView.setBackgroundColor(Color.GRAY)

    }

    override fun onRowClear(myViewHolder: MyViewHolder) {
        myViewHolder.rowView.setBackgroundColor(Color.WHITE)

    }
}