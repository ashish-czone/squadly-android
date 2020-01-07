package com.czone.squadly.adapters

import android.content.Context
import android.content.res.Resources
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.R
import com.czone.squadly.listeners.OnPicUploadListener
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.Utils
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.cardview_row.*


class ProfilePicsGridAdapter(
    private val mContext: Context,
    var data: MutableList<String>,
    private var onPicUploadListener: OnPicUploadListener
) :
    RecyclerView.Adapter<ProfilePicsGridAdapter.MyViewHolder>() {

    inner class MyViewHolder(override val containerView: View) :
        RecyclerView.ViewHolder(containerView), LayoutContainer {

        //val mTitle: TextView = containerView.findViewById(R.id.txtTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.cardview_row, parent, false)

        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        holder.containerView.setBackgroundResource(R.drawable.image_card_bg)
        holder.containerView.clipToOutline = true
        holder.plusBtn.setOnClickListener {
            onPicUploadListener.onImageSelection(holder.image_holder, holder.layoutPosition)
        }
        holder.removeBtn.setOnClickListener {
            onPicUploadListener.removeImage(holder.layoutPosition)
        }
        val user = AppPreferences.getUser()
        //Below case means we have image available for this position
        if (data.lastIndex > position) {
            Utils.showProfilePic(holder.image_holder, data[position + 1], user!!.userDetails.gender)
            holder.removeBtn.visibility = View.VISIBLE
        } else if (data.lastIndex == position) {
            holder.image_holder.setImageURI(null)
            holder.image_holder.setImageDrawable(null)
            holder.removeBtn.visibility = View.GONE
            holder.plusBtn.visibility = View.VISIBLE
        } else {
            holder.image_holder.setImageURI(null)
            holder.image_holder.setImageDrawable(null)
            holder.removeBtn.visibility = View.GONE
            holder.plusBtn.visibility = View.GONE
        }

        //val displayMetrics = DisplayMetrics()
        val width = Resources.getSystem().displayMetrics.widthPixels
        val pixels = mContext.resources.getDimension(R.dimen._10sdp)
        val height = (((width - pixels) / 2) / 2) - mContext.resources.getDimension(R.dimen._4sdp)


        /*al pixels1 = Utils.dpToPixels( 8f).toInt()
        val smallCardHeight = (bigCardHeight - pixels1)/2*/

        holder.item.layoutParams.height = height.toInt()
        holder.item.layoutParams.width = height.toInt()

    }


    override fun getItemCount(): Int {
        return 4
    }


    /*override fun onRowMoved(fromPosition: Int, toPosition: Int) {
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
        myViewHolder.containerView.setBackgroundColor(Color.GRAY)

    }

    override fun onRowClear(myViewHolder: MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.WHITE)

    }*/
}