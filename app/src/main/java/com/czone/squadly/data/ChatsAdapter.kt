package com.czone.squadly.data


import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.cardview.widget.CardView
import com.czone.squadly.Models.ChatMessage
import com.czone.squadly.R
import com.czone.squadly.utils.Utils
import org.w3c.dom.Text
import java.text.SimpleDateFormat
import java.util.*


class ChatsAdapter(var chats: List<ChatMessage>, private var userId: String) :
    RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view: View
        if (viewType == SENT) {
            view = LayoutInflater.from(parent.context).inflate(
                R.layout.item_chat_sent,
                parent,
                false
            )
        } else {
            view = LayoutInflater.from(parent.context).inflate(
                R.layout.item_chat_received,
                parent,
                false
            )
        }
        return ChatViewHolder(view, viewType)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats, position)
    }

    override fun getItemViewType(position: Int): Int {
        return if (chats[position].senderId != null && chats[position].senderId!!.contentEquals(userId)) {
            SENT
        } else {
            RECEIVED
        }
    }

    override fun getItemCount(): Int {
            return chats.size
    }

    class ChatViewHolder(itemView: View, var viewType: Int) : RecyclerView.ViewHolder(itemView) {
        var message: TextView
        var senderName: TextView? = null
        var senderPic: ImageView? = null
        var sent: TextView
        var currentTime: TextView
        var currentTimeWrapper: CardView

        init {
            message = itemView.findViewById(R.id.chat_message)
            sent = itemView.findViewById(R.id.chat_sent_time)
            currentTime = itemView.findViewById(R.id.currentTime)
            currentTimeWrapper = itemView.findViewById(R.id.currentTimeWrapper)

            if(viewType == RECEIVED){
                senderName = itemView.findViewById(R.id.chat_sender_name)
                senderPic = itemView.findViewById(R.id.chat_sender_pic)
            }

        }

        fun bind(chats: List<ChatMessage>, position: Int) {
            val chat = chats[position]
            val msgDate = Date(chat.date!!)
            val format = SimpleDateFormat("MMM dd, yyyy")
            val msgDateString = format.format(msgDate)
            var msgDateString1: String?
            if(chats.size-1 == position){
                msgDateString1 = null
            }else{
                val msgDate1 = Date(chats[position+1].date!!)





                val format1 = SimpleDateFormat("MMM dd, yyyy")
                msgDateString1 = format1.format(msgDate1)
            }

            if(msgDateString != msgDateString1){
                currentTimeWrapper.visibility = View.VISIBLE
                currentTime.text = msgDateString
            }else{
                currentTimeWrapper.visibility = View.GONE
            }
            if(viewType == RECEIVED){
                senderName!!.text = chat.sendName
                Utils.showProfilePic(senderPic!!, "profile_"+ chat.senderId, "MALE")
            }

            sent.text = Utils.convertLongToTime(chat.date!!, "h:mm a")
            message.text = chat.body
        }


    }

    companion object {
        private val SENT =  0
        private val RECEIVED = 1
    }
}