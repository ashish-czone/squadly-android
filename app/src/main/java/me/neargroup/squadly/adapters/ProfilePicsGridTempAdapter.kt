package me.neargroup.squadly.adapters

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import me.neargroup.squadly.R
import me.neargroup.squadly.listeners.OnPicUploadListener
import me.neargroup.squadly.utils.ItemMoveCallback
import me.neargroup.squadly.utils.Utils
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.cardview_row.*
import java.util.*


class ProfilePicsGridTempAdapter(
    private val mContext: Context,
    var imagesList: MutableList<String>,
    private val userGender: String,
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
            onPicUploadListener.onImageSelection(holder.image_holder, holder.layoutPosition)
        }
        holder.remove_btn.setOnClickListener {
            onPicUploadListener.removeImage(holder.layoutPosition)
        }

        // Below case means we have image available for this position
        // Correct logic
        // change updated time to _time of image
        when {
            position <= imagesList.lastIndex -> {
                val lastIndexOf = imagesList[position].lastIndexOf("_") + 1
                Utils.showProfilePic(
                    holder.image_holder,
                    imagesList[position],
                    userGender,
                    imagesList[position].substring(lastIndexOf)
                )
                if (imagesList.size > 1)
                    holder.remove_btn.visibility = View.VISIBLE
                else
                    holder.remove_btn.visibility = View.GONE
            }
            position == imagesList.size -> {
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

        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(imagesList, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(imagesList, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)

        onPicUploadListener.onImageDrag()
    }

    override fun onRowSelected(myViewHolder: MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.GRAY)
    }

    override fun onRowClear(myViewHolder: MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.WHITE)
    }


}