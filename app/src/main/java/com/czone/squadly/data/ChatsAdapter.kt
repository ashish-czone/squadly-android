package com.czone.squadly.data


import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.czone.squadly.Models.ChatMessage
import com.czone.squadly.R


class ChatsAdapter(private var chats: List<ChatMessage>, private var userId: String) :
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
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chats[position])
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

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var message: TextView

        init {
            message = itemView.findViewById(R.id.chat_message)
        }

        fun bind(chat: ChatMessage) {
            message.setText(chat.message)
        }
    }

    companion object {
        private val SENT =  0
        private val RECEIVED = 1
    }
}