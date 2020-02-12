package me.neargroup.squadly.views.activities

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import me.neargroup.squadly.views.fragments.dialog_fragments.UnmatchDialogFragment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import androidx.recyclerview.widget.LinearLayoutManager
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.room_db.tables.ChatsModel
import me.neargroup.squadly.room_db.tables.MessageModel
import me.neargroup.squadly.utils.AppConstants.CURRENT_TIME
import com.google.firebase.Timestamp
import com.vanniktech.emoji.EmojiPopup
import me.neargroup.squadly.adapters.MessagesAdapter
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.utils.getCurrentTime
import me.neargroup.squadly.utils.getTrimmedText
import me.neargroup.squadly.utils.showToastLong


class ConversationActivity : BaseActivity() {

    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var adapter: MessagesAdapter

    private lateinit var matchId: String
    private var partnerUpdatedAt: String? = null
    private var user: UserResponseModel? = null
    private lateinit var currentChat: ChatsModel
    private var user1 = ""
    private var user2 = ""
    private var partnerId = ""
    private var partnerName = ""
    private var viaItsMatchScreen: Boolean = false
    private val messagesList: ArrayList<MessageModel> = ArrayList()


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_screen)
        fireStoreViewModel.firebaseAnalytics("Open_Chat_View")
        getEmoji()
        matchId = intent.getStringExtra("match_id")!!
        viaItsMatchScreen = intent.getBooleanExtra("via_match_screen", false)
        appDatabase.getChatsDao().getChat(matchId).observe(this, Observer { chat ->
            if (chat != null) {
                currentChat = chat
                toolbar_title.text = ("${chat.user1!!.first_name} & ${chat.user2!!.first_name}")
                Utils.showProfilePic(
                    pic3,
                    "profile_" + chat.user1!!.user_id,
                    chat.user1!!.gender
                    , currentTime = CURRENT_TIME, isThumb = true
                )
                user1 = chat.user1!!.user_id!!
                Utils.showProfilePic(
                    pic4,
                    "profile_" + chat.user2!!.user_id,
                    chat.user2!!.gender
                    , currentTime = CURRENT_TIME, isThumb = true
                )
                user2 = chat.user2!!.user_id!!
            }

        })
        setSupportActionBar(toolbar_chats)
        supportActionBar?.title = null
        user = appPreferences.getUser()!!

        Utils.showProfilePic(
            pic1,
            user?.userDetails?.profilePic,
            user?.userDetails?.gender,
            user?.getCurrentTime(), isThumb = true
        )

        appPreferences.onPartnerFetched { partner ->
            partnerUpdatedAt = partner.getCurrentTime()
            partnerId = partner.userDetails._id
            partnerName = partner.userDetails.firstName!!
            Utils.showProfilePic(
                pic2,
                partner.userDetails.profilePic,
                partner.userDetails.gender,
                partnerUpdatedAt, isThumb = true
            )
        }


        input_chat.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                if (input_chat.getTrimmedText() == "")
                    bt_send.visibility = View.GONE
                else
                    bt_send.visibility = View.VISIBLE

            }

        })

        bt_send.setOnClickListener {
            sendMessage()
        }



        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar_chats.setNavigationOnClickListener {
            onBackPressed()
        }

        layoutManager = LinearLayoutManager(this)
        layoutManager.reverseLayout = true
        rv_messages.layoutManager = layoutManager
        adapter =
            MessagesAdapter(
                messagesList,
                user?.userDetails?._id!!,
                user?.userDetails?.matchUserId!!,
                partnerUpdatedAt
            )
        rv_messages.adapter = adapter
        rv_messages.addOnLayoutChangeListener { _, _, _, _, bottom,
                                                _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                rv_messages.postDelayed({
                    layoutManager.scrollToPosition(0)
                }, 50)

            }
        }
        showChatMessages()

    }


    private fun showChatMessages() {

        appDatabase.getMessagesDao().getMessagesOfSquad(matchId)
            .observe(this, Observer { messageList ->
                messagesList.clear()
                Log.i("message_arrived", "conversation")
                if (messageList == null) {
                    Log.e("ChatRoomActivity", "Listen failed.")
                    adapter.notifyDataSetChanged()
                    return@Observer
                }
                if (messageList.isEmpty()) {
                    adapter.notifyDataSetChanged()
                    return@Observer
                }
                messagesList.addAll(messageList)
                adapter.notifyDataSetChanged()
                layoutManager.scrollToPosition(0)
                fireStoreViewModel.setChatSeen(matchId)
            })

        appDatabase.getChatsDao().getAllMatchIds().observe(this, Observer { matchIdsList ->
            // handle this
            if (matchId !in matchIdsList) {
                "Squad no Longer Exist".showToastLong(this@ConversationActivity)
                finish()
            }
        })
    }


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.conversation_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle item selection
        return when (item.itemId) {
            /*R.id.action_clear_chat -> {
                //newGame()

                val dialog = Dialog(this@ConversationActivity)
                dialog.setContentView(R.layout.dialog_clear_chat)
                dialog.setCancelable(true)
                dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                dialog.findViewById<Button>(R.id.no_btn).setOnClickListener {
                    dialog.dismiss()
                }
                dialog.findViewById<Button>(R.id.yes_btn).setOnClickListener {
                    deleteMessageOfCurrentSquad()
                    dialog.dismiss()
                }
                dialog.show()
                true
            }*/
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment.getInstance(currentChat).show(supportFragmentManager, "Title")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /* private fun deleteMessageOfCurrentSquad() {

         var disposable: Disposable? = null
         Observable.create<String> { emitter ->
             appDatabase.getChatsDao().updateWhenDeleted(
                 true,
                 System.currentTimeMillis(),
                 matchId,
                 "",
                 user.userDetails._id
             )
             emitter.onNext("Chat updated")
             appDatabase.getMessagesDao().deleteCurrentChat(matchId)
             emitter.onNext("Messages deleted")
             emitter.onComplete()
         }.subscribeOn(Schedulers.io())
             .observeOn(AndroidSchedulers.mainThread())
             .subscribe(object : io.reactivex.Observer<String> {
                 override fun onComplete() {
                     disposable?.dispose()
                     "Chat is cleared".showToastLong(this@ConversationActivity)
                 }

                 override fun onSubscribe(d: Disposable) {
                     disposable = d
                 }

                 override fun onNext(t: String) {
                     Log.i("chats_deleted", t)
                 }

                 override fun onError(e: Throwable) {
                     Log.i("chats_deleted_error", e.message!!)
                 }

             })
     }*/


    private fun getEmoji() {
        val emojiPopup =
            EmojiPopup.Builder.fromRootView(layout_conversation).setOnEmojiPopupDismissListener {
                iv_emoji.setImageResource(R.drawable.ic_emoji)
            }.setOnEmojiPopupShownListener {
                iv_emoji.setImageResource(R.drawable.ic_keyboard)
            }.build(input_chat)

        iv_emoji.setOnClickListener {
            if (emojiPopup.isShowing) emojiPopup.dismiss()
            else emojiPopup.toggle()
        }
    }

    private fun sendMessage() {
        if (input_chat.getTrimmedText() == "") {
            Toast.makeText(this, "Please Enter Message", Toast.LENGTH_SHORT).show()
            return
        }
        val messageText = input_chat.getTrimmedText()
        input_chat.setText("")
        val message = mutableMapOf<String, Any>()
        message["attachmentType"] = 6L
        message["matchId"] = matchId
        message["sendName"] = user?.userDetails?.name!!
        message["senderId"] = user?.userDetails?._id!!
        message["body"] = messageText
        message["date"] = Timestamp.now()
        message["msgStatus"] = false
        val notificationRequest: MutableMap<String, Any?> = mutableMapOf(
            "user_ids" to arrayListOf(partnerId, user1, user2),
            "message" to "${user?.userDetails?.firstName} sent a message",
            "body" to messageText,
            "msgType" to "chat",
            "image" to "",
            "match_id" to matchId
        )
        apiViewModel.sendNotificationToUsers(notificationRequest)
        fireStoreViewModel.sendMessages(matchId, message)
        /*FirebaseFirestore.getInstance()
            .collection("chat_new")
            .document(roomId)
            .collection("msg_list")
            .document()
            .set(chat)
            .addOnSuccessListener {
                //                Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("ERROR", e.message!!)
            }*/
    }

    override fun onBackPressed() {
        fireStoreViewModel.setChatSeen(matchId)
        super.onBackPressed()
    }

    override fun onResume() {
        super.onResume()
        layout_conversation.hideKeyboard()
    }

    private fun View.hideKeyboard() {
        val inputMethodManager =
            context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
    }

}

