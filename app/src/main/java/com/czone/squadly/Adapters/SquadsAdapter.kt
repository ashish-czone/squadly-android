package com.czone.squadly.Adapters


import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat.startActivity
import com.czone.squadly.view.activities.conversation.ConversationScreen
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.R
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import java.text.SimpleDateFormat
import java.util.*


class SquadsAdapter(public var squads: List<SquadMessage>, private var userId: String) :
    RecyclerView.Adapter<SquadsAdapter.SquadViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SquadViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(
            R.layout.item_squad_read,
            parent,
            false
        )
        return SquadViewHolder(view)
    }

    override fun onBindViewHolder(holder: SquadViewHolder, position: Int) {
        holder.bind(squads[position])
    }

    override fun getItemViewType(position: Int): Int {
        //To be revisited, to toggle between read and unread view
        val messages = AppState.create().getMessages()
        if(squads[position].sent == null){
            return READ
        }
        if(messages?.get(squads[position].match_id) == null){
            return UNREAD
        }
        return if (squads[position].sent!! > messages[squads[position].match_id]!!) {
            UNREAD
        } else {
            READ
        }
    }

    override fun getItemCount(): Int {
            return squads.size
    }

    class SquadViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var message: TextView
        var squad_user :TextView
        var sent: TextView
        var sender_name: TextView
        var user1_pic:ImageView
        var user2_pic:ImageView
        var roundedContainer: LinearLayout
        var colonSeparator: TextView
        var msgWrapper: LinearLayout
        var redDot: ImageView

        init {
            message = itemView.findViewById(R.id.chat_message)
            squad_user = itemView.findViewById(R.id.squad_user)
            sent = itemView.findViewById(R.id.latest_message_time)
            sender_name = itemView.findViewById(R.id.chat_sender_name)
            user1_pic = itemView.findViewById(R.id.user1_pic)
            user2_pic = itemView.findViewById(R.id.user2_pic)
            roundedContainer = itemView.findViewById(R.id.test_clip)
            colonSeparator = itemView.findViewById(R.id.colon_separator)
            msgWrapper = itemView.findViewById(R.id.message_wrapper)
            redDot = itemView.findViewById(R.id.red_dot)
        }

        fun isRead(squad: SquadMessage): Boolean{
            val messages = AppState.create().getMessages()
            if(squad.sent == null){
                return true
            }
            if(messages?.get(squad.match_id) == null){
                return false
            }
            return if (squad.sent!! > messages[squad.match_id]!!) {
                false
            } else {
                true
            }
        }

        fun bind(squad: SquadMessage) {
            roundedContainer.clipToOutline = true
            squad_user.setText(squad.user1!!.name + " & "+ squad.user2!!.name)
            if(squad.sent != null){
                //sent.setText(Utils.convertLongToTime(squad.sent!!))
                sent.text = squad.sent!!.showTime(itemView.context)
            }else{
                sent.text = squad.create_time!!.showTime(itemView.context)
            }
            if(squad.message == null){
                //msgWrapper.visibility = View.GONE
                colonSeparator.visibility = View.GONE
            }else{
                //msgWrapper.visibility = View.VISIBLE
            }
            if(isRead(squad)){
                redDot.visibility = View.GONE
            }else{
                redDot.visibility = View.VISIBLE
                sent.setTextColor(Color.parseColor("#FE70A2"))
            }
            sender_name.text = squad.sender_name
            message.text = squad.message
            Utils.showProfilePic(user1_pic, "profile_"+ squad.user1!!.user_id, squad.user1!!.gender)
            Utils.showProfilePic(user2_pic, "profile_"+ squad.user2!!.user_id, squad.user2!!.gender)

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, ConversationScreen::class.java)
                ConversationScreen.squad = squad
                //intent.putExtra("roomId", squad.match_id)
                startActivity(itemView.context, intent, null)
            }
        }
    }

    companion object {
        private val READ =  0
        private val UNREAD = 1
    }
}

fun Long.showTime(context: Context): String {
    val calender = Calendar.getInstance()
    val calendarNow = Calendar.getInstance()
    calendarNow.time = Date()
    calender.time = Date(this)
    val year = calender.get(Calendar.YEAR)
    val month = calender.get(Calendar.MONTH)
    val day = calender.get(Calendar.DAY_OF_MONTH)
    val yearNow = calendarNow.get(Calendar.YEAR)
    val monthNow = calendarNow.get(Calendar.MONTH)
    val dayNow = calendarNow.get(Calendar.DAY_OF_MONTH)
    val yearDiff = yearNow - year
    val monthDiff = monthNow - month
    val dayDiff = dayNow - day
    return if (yearDiff != 0) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))
    } else {
        if (monthDiff != 0) {
            SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
        } else {
            when (dayDiff) {
                0 -> SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(this))
                1 -> context.resources.getString(R.string.yesterday)
                else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
            }
        }
    }
}