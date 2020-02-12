package me.neargroup.squadly.adapters


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.Utils


class SliderAdapter(
    private val imagesList: List<String?>?,
    private var callback: (() -> Unit)?,
    private var gender: String
) :
    RecyclerView.Adapter<SliderAdapter.MyViewHolder>() {

    class MyViewHolder(rowView: View) : RecyclerView.ViewHolder(rowView) {

        var imageViewBackground: ImageView = itemView.findViewById(R.id.iv_auto_image_slider)
        //var textViewDescription: TextView = itemView.findViewById(R.id.tv_auto_image_slider)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderAdapter.MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.image_slider_layout_item, parent, false)
        itemView.isClickable = true
        if (callback != null) {
            itemView.setOnClickListener {
                callback!!()
            }
        }

        return SliderAdapter.MyViewHolder(itemView)
    }

    override fun onBindViewHolder(viewHolder: SliderAdapter.MyViewHolder, position: Int) {
        //holder.mTitle.text = data[position]
        val lastIndexOf = imagesList?.get(position)?.lastIndexOf("_")!! + 1
        Utils.showProfilePic(
            viewHolder.imageViewBackground,
            imagesList[position],
            gender,
            imagesList[position]?.substring(lastIndexOf)
        )
    }


    override fun getItemCount() = imagesList?.size!!


}