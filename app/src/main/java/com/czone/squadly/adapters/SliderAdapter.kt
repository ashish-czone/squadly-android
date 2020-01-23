package com.czone.squadly.adapters


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.R
import com.czone.squadly.utils.Utils


class SliderAdapter(
    private val data: List<String?>?,
    private var callback: (() -> Unit)?,
    private var gender: String,
    private val updatedTime:String
) :
    RecyclerView.Adapter<SliderAdapter.MyViewHolder>() {

    class MyViewHolder(rowView: View) : RecyclerView.ViewHolder(rowView) {

        var imageViewBackground: ImageView = itemView.findViewById(R.id.iv_auto_image_slider)
        //var textViewDescription: TextView = itemView.findViewById(R.id.tv_auto_image_slider)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.image_slider_layout_item, parent, false)
        itemView.isClickable = true
        if(callback != null){
            itemView.setOnClickListener {
                callback!!()
            }
        }

        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(viewHolder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        Utils.showProfilePic(viewHolder.imageViewBackground, data?.get(position), gender,currentTime = updatedTime)
    }


    override fun getItemCount() = data?.count()!!





}