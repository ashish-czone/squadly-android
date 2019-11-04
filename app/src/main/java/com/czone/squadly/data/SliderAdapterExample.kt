package com.czone.squadly.data


import android.content.Context
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.R
import com.smarteist.autoimageslider.SliderViewAdapter
import com.squareup.picasso.Picasso


class SliderAdapterExample(private val context: Context?, private val data: MutableList<String>) :
    RecyclerView.Adapter<SliderAdapterExample.MyViewHolder>() {

    class MyViewHolder(internal var rowView: View) : RecyclerView.ViewHolder(rowView) {

        var imageViewBackground: ImageView
        var textViewDescription: TextView

        init {
            imageViewBackground = itemView.findViewById(R.id.iv_auto_image_slider)
            textViewDescription = itemView.findViewById(R.id.tv_auto_image_slider)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.image_slider_layout_item, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(viewHolder: MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        Picasso
                .get()
                .load(data[position])
                .placeholder(R.drawable.boy)
                .error(R.drawable.boy)
                .into(viewHolder.imageViewBackground);

    }


    override fun getItemCount(): Int {
        return data.count()
    }




}