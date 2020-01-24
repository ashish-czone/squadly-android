package com.czone.squadly.adapters

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.R
import com.czone.squadly.listeners.OnPicUploadListener
import com.czone.squadly.utils.ItemMoveCallback
import com.czone.squadly.utils.Utils
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.cardview_row.*
import java.util.*


class ProfilePicsGridTempAdapter(
    private val mContext: Context,
    var data: MutableList<String>,
    private val userGender: String,
    private val updatedTime: String,
    private var onPicUploadListener: OnPicUploadListener
) :
    RecyclerView.Adapter<ProfilePicsGridTempAdapter.MyViewHolder>(),
    ItemMoveCallback.ItemTouchHelperContract {


    override fun getItemViewType(position: Int) = if (position == 0) 0 else 1

    inner class MyViewHolder(override val containerView: View) :
        RecyclerView.ViewHolder(containerView), LayoutContainer

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {

        return if (viewType == 0)
            MyViewHolder(
                LayoutInflater.from(parent.context).inflate(
                    R.layout.item_grid_first_item,
                    parent,
                    false
                )
            )
        else
            MyViewHolder(
                LayoutInflater.from(parent.context).inflate(
                    R.layout.cardview_row,
                    parent,
                    false
                )
            )

    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]

        val width = Resources.getSystem().displayMetrics.widthPixels
        val pixels = mContext.resources.getDimension(R.dimen._10sdp)
        var height = ((width - pixels) / 2)
        if (holder.itemViewType != 0) {
            height = height / 2 - mContext.resources.getDimension(R.dimen._4sdp)
        }

        holder.containerView.setBackgroundResource(R.drawable.image_card_bg)
        holder.containerView.clipToOutline = true
        holder.plus_btn.setOnClickListener {
            // onPicUploadListener.onImageSelection(holder.image_holder, holder.layoutPosition)
        }
        holder.remove_btn.setOnClickListener {
            //  onPicUploadListener.removeImage(holder.layoutPosition)
        }

        // Below case means we have image available for this position
        // Correct logic
        // change updated time to _time of image
        when {
            position <= data.lastIndex -> {
                Utils.showProfilePic(
                    holder.image_holder,
                    data[position],
                    userGender,
                    updatedTime
                )
                holder.remove_btn.visibility = View.VISIBLE
            }
            position == data.size -> {
                holder.image_holder.setImageURI(null)
                holder.image_holder.setImageDrawable(null)
                holder.remove_btn.visibility = View.GONE
                holder.plus_btn.visibility = View.VISIBLE
            }
            else -> {
                holder.image_holder.setImageURI(null)
                holder.image_holder.setImageDrawable(null)
                holder.remove_btn.visibility = View.GONE
                holder.plus_btn.visibility = View.GONE
            }
        }

        holder.item.layoutParams.height = height.toInt()
        holder.item.layoutParams.width = height.toInt()
    }


    override fun getItemCount(): Int {
        return 5
    }

    // try this code when needed
    override fun onRowMoved(fromPosition: Int, toPosition: Int) {
        val frmPosition = fromPosition
        val tPosition = toPosition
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
        // onPicUploadListener.onImageDrag()
    }

    override fun onRowSelected(myViewHolder: ProfilePicsGridAdapter.MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.GRAY)
    }

    override fun onRowClear(myViewHolder: ProfilePicsGridAdapter.MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.WHITE)
    }


}