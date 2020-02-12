package me.neargroup.squadly.adapters


import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.text.Html
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.startActivity
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.DiffUtil
import me.neargroup.squadly.views.activities.ConversationActivity
import me.neargroup.squadly.R
import me.neargroup.squadly.room_db.tables.ChatsModel
import me.neargroup.squadly.utils.AppConstants.CURRENT_TIME
import me.neargroup.squadly.utils.DiffUtilsForChats
import me.neargroup.squadly.utils.Utils
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.item_squad_read.*
import java.text.SimpleDateFormat
import java.util.*


class SquadsAdapter(private var squads: ArrayList<ChatsModel>, private val userId: String) :
    RecyclerView.Adapter<SquadsAdapter.SquadViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SquadsAdapter.SquadViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(
            R.layout.item_squad_read,
            parent,
            false
        )
        return SquadViewHolder(view)
    }

    override fun onBindViewHolder(holder: SquadsAdapter.SquadViewHolder, position: Int) {
        holder.bind(squads[position], userId)
    }

    fun setData(newChatList: List<ChatsModel>) {
        val diffCallBack = DiffUtilsForChats(squads, newChatList)
        val diffResult = DiffUtil.calculateDiff(diffCallBack, true)
        squads.clear()
        squads.addAll(newChatList)
        diffResult.dispatchUpdatesTo(this)
    }

    override fun getItemCount(): Int {
        return squads.size
    }

    inner class SquadViewHolder(override val containerView: View) :
        RecyclerView.ViewHolder(containerView), LayoutContainer {


        @Suppress("DEPRECATION")
        fun bind(squad: ChatsModel, userId: String) {
            test_clip.clipToOutline = true
            squad_user.text = (squad.user1!!.first_name + " & " + squad.user2!!.first_name)
            if (squad.sent != null) {
                //sent.setText(Utils.convertLongToTime(squad.sent!!))
                latest_message_time.text = squad.sent!!.showTime()
            } else {
                latest_message_time.text = squad.createTime!!.showTime()
            }
            /*if (squad.message == null) {
                //msgWrapper.visibility = View.GONE
                colon_separator.visibility = View.GONE
            } else {
                //msgWrapper.visibility = View.VISIBLE
            }*/
            if (squad.isRead) {
                red_dot.visibility = View.GONE
                latest_message_time.setTextColor(Color.parseColor("#888888"))
            } else {
                red_dot.visibility = View.VISIBLE
                latest_message_time.setTextColor(Color.parseColor("#FE70A2"))
            }
            //chat_sender_name.text = squad.sender_name
            //chat_message.setUseSystemDefault(true)
            if (squad.message != null) {
                val msg =
                    if (squad.message == "" && squad.senderId == userId) ""
                    else if (squad.senderId == userId) "<b>You: </b> ${squad.message}"
                    else "<b>${squad.senderName}: </b> ${squad.message}"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                    chat_message.text = Html.fromHtml(msg, HtmlCompat.FROM_HTML_MODE_LEGACY)
                else
                    chat_message.text = Html.fromHtml(msg)
            } else
                chat_message.text = ("It’s a match! Send the first message")

            Utils.showProfilePic(
                user1_pic,
                "profile_" + squad.user1!!.user_id,
                squad.user1!!.gender,currentTime = CURRENT_TIME,isThumb = true
            )
            Utils.showProfilePic(
                user2_pic,
                "profile_" + squad.user2!!.user_id,
                squad.user2!!.gender,currentTime = CURRENT_TIME,isThumb = true
            )

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, ConversationActivity::class.java)
                //ConversationActivity.squad = squad
                intent.putExtra("match_id", squad.matchId)
                startActivity(itemView.context, intent, null)
            }
        }

        private fun Long.showTime(): String {
            val messageTime = Calendar.getInstance()
            val currentTime = Calendar.getInstance()
            currentTime.time = Date()
            messageTime.time = Date(this)  // message time "this"
            val year = messageTime.get(Calendar.YEAR)
            val yearNow = currentTime.get(Calendar.YEAR)
            val yearDiff = yearNow - year
            return if (yearDiff != 0) { // if year is not 0 then show full date
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))
            } else {
                val monthNow = currentTime.get(Calendar.MONTH)
                val month = messageTime.get(Calendar.MONTH)
                val monthDiff = monthNow - month
                if (monthDiff != 0) {  // if month is not 0 then show day and month
                    SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
                } else { // other wise show today time, yesterday and day/month
                    val dayNow = currentTime.get(Calendar.DAY_OF_MONTH)
                    val day = messageTime.get(Calendar.DAY_OF_MONTH)
                    when (dayNow - day) {
                        0 -> SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(this))
                        1 -> "yesterday"
                        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
                    }
                }
            }
        }
    }
}


/*
package me.neargroup.squadly.adapters


import android.content.Context
import android.content.Intent
import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat.startActivity
import me.neargroup.squadly.view.activities.ConversationActivity
import me.neargroup.squadly.models.SquadThread
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppPreferences
import me.neargroup.squadly.utils.Utils
import kotlinx.android.extensions.LayoutContainer
import kotlinx.android.synthetic.main.item_squad_read.*
import java.text.SimpleDateFormat
import java.util.*


class SquadsAdapter(var squads: List<SquadThread>, private var userId: String) :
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
        val messages = AppPreferences.getMessages()
        if (squads[position].sent == null) {
            return READ
        }
        if (messages?.get(squads[position].match_id) == null) {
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

    class SquadViewHolder(override val containerView: View) :
        RecyclerView.ViewHolder(containerView), LayoutContainer {


        fun isRead(squad: SquadThread): Boolean {
            val messages = AppPreferences.getMessages()
            if (squad.sent == null) {
                return true
            }
            if (messages?.get(squad.match_id) == null) {
                return false
            }
            return if (squad.sent!! > messages[squad.match_id]!!) {
                false
            } else {
                true
            }
        }

        fun bind(squad: SquadThread) {
            test_clip.clipToOutline = true
            squad_user.setText(squad.user1!!.name + " & " + squad.user2!!.name)
            if (squad.sent != null) {
                //sent.setText(Utils.convertLongToTime(squad.sent!!))
                latest_message_time.text = squad.sent!!.showTime(itemView.context)
            } else {
                latest_message_time.text = squad.create_time!!.showTime(itemView.context)
            }
            if (squad.message == null) {
                //msgWrapper.visibility = View.GONE
                colon_separator.visibility = View.GONE
            } else {
                //msgWrapper.visibility = View.VISIBLE
            }
            if (isRead(squad)) {
                red_dot.visibility = View.GONE
            } else {
                red_dot.visibility = View.VISIBLE
                latest_message_time.setTextColor(Color.parseColor("#FE70A2"))
            }
            chat_sender_name.text = squad.sender_name
            chat_message.text = squad.message
            Utils.showProfilePic(
                user1_pic,
                "profile_" + squad.user1!!.user_id,
                squad.user1!!.gender
            )
            Utils.showProfilePic(
                user2_pic,
                "profile_" + squad.user2!!.user_id,
                squad.user2!!.gender
            )

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, ConversationActivity::class.java)
                ConversationActivity.squad = squad
                //intent.putExtra("roomId", squad.match_id)
                startActivity(itemView.context, intent, null)
            }
        }
    }

    companion object {
        private val READ = 0
        private val UNREAD = 1
    }
}

fun Long.showTime(context: Context): String {
    val messageTime = Calendar.getInstance()
    val currentTime = Calendar.getInstance()
    currentTime.time = Date()
    messageTime.time = Date(this)  // message time "this"
    val year = messageTime.get(Calendar.YEAR)
    val yearNow = currentTime.get(Calendar.YEAR)
    val yearDiff = yearNow - year
    return if (yearDiff != 0) { // if year is not 0 then show full date
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))
    } else {
        val monthNow = currentTime.get(Calendar.MONTH)
        val month = messageTime.get(Calendar.MONTH)
        val monthDiff = monthNow - month
        if (monthDiff != 0) {  // if month is not 0 then show day and month
            SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
        } else { // other wise show today time, yesterday and day/month
            val dayNow = currentTime.get(Calendar.DAY_OF_MONTH)
            val day = messageTime.get(Calendar.DAY_OF_MONTH)
            when (dayNow - day) {
                0 -> SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(this))
                1 -> context.resources.getString(R.string.yesterday)
                else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
            }
        }
    }
}
*/
