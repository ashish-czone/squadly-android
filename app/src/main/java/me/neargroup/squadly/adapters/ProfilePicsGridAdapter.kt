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


class ProfilePicsGridAdapter(
    private val mContext: Context,
    var data: MutableList<String>,
    private val userGender: String,
    private val updatedTime:String,
    private var onPicUploadListener: OnPicUploadListener
) :
    RecyclerView.Adapter<ProfilePicsGridAdapter.MyViewHolder>(){

    inner class MyViewHolder(override val containerView: View) :
        RecyclerView.ViewHolder(containerView), LayoutContainer

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfilePicsGridAdapter.MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.cardview_row, parent, false)

        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ProfilePicsGridAdapter.MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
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
            position < data.lastIndex -> {
                Utils.showProfilePic(
                    holder.image_holder,
                    data[position + 1],
                    userGender,
                    updatedTime
                )
                holder.remove_btn.visibility = View.VISIBLE
            }
            position == data.lastIndex -> {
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

        val width = Resources.getSystem().displayMetrics.widthPixels
        val pixels = mContext.resources.getDimension(R.dimen._10sdp)
        val height = (((width - pixels) / 2) / 2) - mContext.resources.getDimension(R.dimen._4sdp)

        holder.item.layoutParams.height = height.toInt()
        holder.item.layoutParams.width = height.toInt()
    }


    override fun getItemCount(): Int {
        return 4
    }

    // try this code when needed
    fun onRowMoved(fromPosition: Int, toPosition: Int) {
        val frmPosition = fromPosition + 1
        val tPosition = toPosition + 1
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
        onPicUploadListener.onImageDrag()
    }

    fun onRowSelected(myViewHolder: ProfilePicsGridAdapter.MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.GRAY)

    }

    fun onRowClear(myViewHolder: ProfilePicsGridAdapter.MyViewHolder) {
        myViewHolder.containerView.setBackgroundColor(Color.WHITE)

    }
}