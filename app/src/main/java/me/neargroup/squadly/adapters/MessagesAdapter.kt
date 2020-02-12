package me.neargroup.squadly.adapters


import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import me.neargroup.squadly.R
import me.neargroup.squadly.room_db.tables.MessageModel
import me.neargroup.squadly.utils.AppConstants.CURRENT_TIME
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.utils.showTime
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.item_chat_received.*
import kotlinx.android.synthetic.main.item_squad_read.chat_message
import java.text.SimpleDateFormat
import java.util.*


class MessagesAdapter(
    private var chatsList: List<MessageModel>,
    private val userId: String,
    private val matchUserId: String,
    private val partnerUpdatedAt: String?
) :  RecyclerView.Adapter<MessagesAdapter.ChatViewHolder>() {


    override fun getItemViewType(position: Int): Int {
        return if (chatsList[position].senderId != null && chatsList[position].senderId!!.contentEquals(
                userId
            )
        ) SENT
        else RECEIVED

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view: View = if (viewType == SENT) {
            LayoutInflater.from(parent.context).inflate(
                R.layout.item_chat_sent,
                parent,
                false
            )
        } else {
            LayoutInflater.from(parent.context).inflate(
                R.layout.item_chat_received,
                parent,
                false
            )
        }
        return ChatViewHolder(view, viewType)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(chatsList, position)
    }


    override fun getItemCount(): Int {
        return chatsList.size
    }

    inner class ChatViewHolder(override val containerView: View, private var viewType: Int) :
        RecyclerView.ViewHolder(containerView), LayoutContainer {


        fun bind(chats: List<MessageModel>, position: Int) {
            val chat = chats[position]
            val msgDateCurrentString = chat.date?.convertLongToTime()
            var msgDatePrevious: String? = null

            if (position != chats.size - 1
                && chats.size > 1
            ) msgDatePrevious = chats[position + 1].date?.convertLongToTime()

            when {
                position == chats.size - 1 && chats.isNotEmpty() -> {
                    current_time.visibility = View.VISIBLE
                    current_time.text = chat.date?.showTime()
                }
                msgDateCurrentString != msgDatePrevious -> {
                    current_time.visibility = View.VISIBLE
                    current_time.text = chat.date?.showTime()
                }
                else -> {
                    current_time.visibility = View.GONE
                }
            }
            if (viewType == RECEIVED) {
                if (position == chats.size - 1
                    || (position != chats.size - 1 && chats[position + 1].senderId != chat.senderId && chats.size > 1)
                    || current_time.visibility == View.VISIBLE
                ) {
                    chat_sender_name.text = chat.sendName?.split(" ")?.get(0) ?: ""

                    chat_sender_name.visibility = View.VISIBLE
                    chat_sender_pic.visibility = View.VISIBLE
                    if (chat.senderId == matchUserId) {
                        Utils.showProfilePic(
                            chat_sender_pic,
                            "profile_" + chat.senderId,
                            "MALE",
                            partnerUpdatedAt,
                            isThumb = true
                        )
                        chat_sender_name.setTextColor(Color.parseColor("#FE70A2"))
                    } else {
                        Utils.showProfilePic(
                            chat_sender_pic,
                            "profile_" + chat.senderId,
                            "MALE",
                            currentTime = CURRENT_TIME,
                            isThumb = true
                        )
                        chat_sender_name.setTextColor(Color.parseColor("#5252C3"))
                    }
                } else {
                    chat_sender_name.visibility = View.GONE
                    chat_sender_pic.visibility = View.INVISIBLE
                }
            }

            chat_sent_time.text = chat.date?.convertLongToTime("h:mm a")
            chat_message.text = chat.body
        }


    }

    private fun Long.convertLongToTime(timeFormat: String = "MMM dd, yyyy"): String {
        val date = Date(this)
        val format = SimpleDateFormat(timeFormat, Locale.getDefault())
        return format.format(date)
    }

    companion object {
        private const val SENT = 0
        private const val RECEIVED = 1
    }
}