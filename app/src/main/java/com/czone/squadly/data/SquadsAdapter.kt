package com.czone.squadly.data


import android.content.Intent
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat.startActivity
import com.czone.squadly.ConversationScreen
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.R
import com.czone.squadly.utils.Utils


class SquadsAdapter(public var squads: List<SquadMessage>, private var userId: String) :
    RecyclerView.Adapter<SquadsAdapter.SquadViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SquadViewHolder {
        val view: View
        if (viewType == SENT) {
            view = LayoutInflater.from(parent.context).inflate(
                R.layout.item_squad_read,
                parent,
                false
            )
        } else {
            view = LayoutInflater.from(parent.context).inflate(
                R.layout.item_squad_unread,
                parent,
                false
            )
        }
        return SquadViewHolder(view)
    }

    override fun onBindViewHolder(holder: SquadViewHolder, position: Int) {
        holder.bind(squads[position])
    }

    override fun getItemViewType(position: Int): Int {
        //To be revisited, to toggle between read and unread view
        return if (squads[position].id!!.contentEquals(userId)) {
            SENT
        } else {
            RECEIVED
        }
    }

    override fun getItemCount(): Int {
            return squads.size
    }

    class SquadViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var message: TextView
        var name :TextView
        var sent: TextView
        var sender_name: TextView
        var user1_pic:ImageView
        var user2_pic:ImageView
        var chat_sender_name:TextView

        init {
            message = itemView.findViewById(R.id.chat_message)
            name = itemView.findViewById(R.id.squad_name)
            sent = itemView.findViewById(R.id.latest_message_time)
            sender_name = itemView.findViewById(R.id.chat_sender_name)
            user1_pic = itemView.findViewById(R.id.user1_pic)
            user2_pic = itemView.findViewById(R.id.user2_pic)
            chat_sender_name = itemView.findViewById(R.id.chat_sender_name)
        }

        fun bind(squad: SquadMessage) {
            message.setText(squad.message)
            name.setText("${squad.user1!!.name} and ${squad.user2!!.name}")
            if(squad.sent != null){
                sent.setText(Utils.convertLongToTime(squad.sent!!))
            }
            chat_sender_name.text = squad.sender_name+":"
            sender_name.text = squad.message
            Utils.showProfilePic(user1_pic, "profile_"+ squad.user1!!.name, squad.user1!!.gender)
            Utils.showProfilePic(user2_pic, "profile_"+ squad.user2!!.name, squad.user2!!.gender)

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, ConversationScreen::class.java)
                ConversationScreen.squad = squad
                //intent.putExtra("roomId", squad.match_id)
                startActivity(itemView.context, intent, null)
            }
        }
    }

    companion object {
        private val SENT =  0
        private val RECEIVED = 1
    }
}