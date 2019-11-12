package com.czone.squadly.data


import android.content.Intent
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.startActivity
import com.czone.squadly.ConversationScreen
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.R


class SquadsAdapter(private var squads: List<SquadMessage>, private var userId: String) :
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

        init {
            message = itemView.findViewById(R.id.chat_message)
            name = itemView.findViewById(R.id.squad_name)
            sent = itemView.findViewById(R.id.latest_message_time)
        }

        fun bind(squad: SquadMessage) {
            message.setText(squad.message)
            name.setText("${squad.user1!!.name} and ${squad.user2!!.name}")
            sent.setText(squad.sent.toString())
            itemView.setOnClickListener {
                val intent = Intent(itemView.context, ConversationScreen::class.java)
                intent.putExtra("roomId", squad.match_id)
                startActivity(itemView.context, intent, null)
            }
        }
    }

    companion object {
        private val SENT =  0
        private val RECEIVED = 1
    }
}