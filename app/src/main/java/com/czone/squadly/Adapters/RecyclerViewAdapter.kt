package com.czone.squadly.Adapters

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileScreen
import com.czone.squadly.R
import java.util.*
import android.util.DisplayMetrics
import android.widget.ProgressBar
import com.czone.squadly.utils.ItemMoveCallback
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils


class RecyclerViewAdapter(private val mContext: Context, var data: MutableList<String>) :
    RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder>(),
    ItemMoveCallback.ItemTouchHelperContract {

    inner class MyViewHolder(var rowView: View) : RecyclerView.ViewHolder(rowView) {

        //val mTitle: TextView = rowView.findViewById(R.id.txtTitle)
        val plusBtn: ImageView = rowView.findViewById(R.id.plusBtn)
        val imageHolder: ImageView = rowView.findViewById(R.id.image_holder)
        val removeBtn: ImageView = rowView.findViewById(R.id.removeBtn)
        val imgLoader: ProgressBar = rowView.findViewById(R.id.imgLoader)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.cardview_row, parent, false)
        val displayMetrics = DisplayMetrics()
        val width = Resources.getSystem().getDisplayMetrics().widthPixels;
        val pixels = Utils.dpToPixels( 16f).toInt()
        val bigCardHeight = ((width-pixels)/2)

        val pixels1 = Utils.dpToPixels( 8f).toInt()
        val smallCardHeight = (bigCardHeight - pixels1)/2

        itemView.layoutParams.height = smallCardHeight
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        holder.rowView.setBackgroundResource(R.drawable.image_card_bg)
        holder.rowView.clipToOutline = true
        holder.plusBtn.setOnClickListener {
            (mContext as EditYourProfileScreen).openImageSelection(holder.imageHolder, holder.layoutPosition)
        }
        holder.removeBtn.setOnClickListener {
            (mContext as EditYourProfileScreen).removeImage(holder.layoutPosition)
        }
        val user = AppState.create().getUser()
        //Below case means we have image available for this position
        if(data.lastIndex > position){
            Utils.showProfilePic(holder.imageHolder, data[position+1], user!!.userDetails.gender)
            holder.removeBtn.visibility = View.VISIBLE
        }else if(data.lastIndex == position){
            holder.imageHolder.setImageURI(null)
            holder.imageHolder.setImageDrawable(null)
            holder.removeBtn.visibility = View.GONE
            holder.plusBtn.visibility = View.VISIBLE
        }else{
            holder.imageHolder.setImageURI(null)
            holder.imageHolder.setImageDrawable(null)
            holder.removeBtn.visibility = View.GONE
            holder.plusBtn.visibility = View.GONE
        }

    }



    override fun getItemCount(): Int {
        return 4
    }


    override fun onRowMoved(fromPosition: Int, toPosition: Int) {
        val frmPosition = fromPosition+1
        val tPosition = toPosition+1
        if (frmPosition < tPosition) {
            for (i in frmPosition until tPosition) {
                Collections.swap(data, i, i + 1)
            }
        } else {
            for (i in frmPosition downTo tPosition + 1) {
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