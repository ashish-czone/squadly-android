package com.czone.squadly.view.activities.conversation

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import com.czone.squadly.view.fragments.unmatch_dialog_fragment.UnmatchDialogFragment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import com.czone.squadly.adapters.MessagesAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.daos.ChatsDao
import com.czone.squadly.room_db.daos.MessagesDao
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import com.czone.squadly.utils.*
import com.czone.squadly.view.activities.BaseActivity
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.observers.DisposableCompletableObserver
import io.reactivex.schedulers.Schedulers


class ConversationActivity : BaseActivity() {

    private lateinit var chatDao: ChatsDao
    private lateinit var messagesDao:MessagesDao
    private lateinit var adapter: MessagesAdapter

    private lateinit var roomId: String
    private lateinit var user: User
    private lateinit var currentChat: ChatsModel

    private var viaItsMatchScreen: Boolean = false
    private val messagesList: ArrayList<MessageModel> = ArrayList()


    companion object {

        //lateinit var squad: ChatsModel
        /*// [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F4BB] (PERSONAL COMPUTER)
        private val WOMAN_TECHNOLOGIST = ""
       private val WOMAN_DANCER = EmojiCompat.get().process("")


        // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F3A4] (MICROPHONE)
        private val WOMAN_SINGER = ""


        const val COLLECTION_KEY = "chats"*/


    }


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_screen)

        chatDao = AppDatabase.getInstance()?.getChatsDao()!!
        messagesDao = AppDatabase.getInstance()?.getMessagesDao()!!
        roomId = intent.getStringExtra("match_id")!!

        viaItsMatchScreen = intent.getBooleanExtra("via_match_screen", false)
        databaseViewModel?.getSquad(roomId)?.observe(this, Observer { chat ->
            currentChat = chat
            toolbar_title.text = ("${chat.user1!!.first_name} & ${chat.user2!!.first_name}")
            Utils.showProfilePic(pic3, "profile_" + chat.user1!!.user_id, chat.user1!!.gender)
            Utils.showProfilePic(pic4, "profile_" + chat.user2!!.user_id, chat.user2!!.gender)
        })
        setSupportActionBar(toolbar_chats)
        supportActionBar?.title = null
        user = AppPreferences.getUser()!!

        Utils.showProfilePic(pic1, "profile_" + user.userDetails._id, user.userDetails.gender)

        AppPreferences.onPartnerFetched { partner ->
            Utils.showProfilePic(
                pic2,
                "profile_" + partner.userDetails._id,
                partner.userDetails.gender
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

        val manager = LinearLayoutManager(this)
        rv_messages.layoutManager = manager
        adapter = MessagesAdapter(messagesList, user.userDetails._id)
        rv_messages.adapter = adapter
        rv_messages.addOnLayoutChangeListener { _, _, _, _, bottom,
                                                _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                rv_messages.postDelayed({
                    rv_messages.smoothScrollToPosition(messagesList.size-1)
                }, 50)

            }
        }
        showChatMessages()

    }


    private fun showChatMessages() {

        messagesDao.getMessagesOfSquad(roomId).observe(this, Observer { messageList ->
            messagesList.clear()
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
            rv_messages.smoothScrollToPosition(messagesList.size-1)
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
            /*android.R.id.home -> {
                if(viaItsMatchScreen){
                    viaItsMatchScreen = false
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)

                }else{
                    finish()
                }

                true
            }*/
            R.id.action_clear_chat -> {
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
            }
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment.getInstance(currentChat).show(supportFragmentManager, "Title")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun deleteMessageOfCurrentSquad() {

        var disposable: Disposable? = null
        Observable.create<String> { emitter ->
            chatDao.updateWhenDeleted(true,System.currentTimeMillis(),roomId,"No messages",user.userDetails._id)
            emitter.onNext("Chat updated")
            messagesDao.deleteCurrentChat(roomId)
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
    }


  /*  private fun getEmoji() {
        EmojiCompat.get().registerInitCallback(object : EmojiCompat.InitCallback() {
            override fun onInitialized() {
                val compat = EmojiCompat.get()
//                regularTextView.text =  compat.process(getString(
//                    R.string.regular_text_view, EMOJI))
            }
        })

    }*/

    private fun sendMessage() {
        if (input_chat.getTrimmedText() == "") {
            Toast.makeText(this, "Please Enter Message", Toast.LENGTH_SHORT).show()
            return
        }
        val message = mutableMapOf<String, Any>()
        message["attachmentType"] = 6L
        message["matchId"] = roomId
        message["sendName"] = user.userDetails.name
        message["senderId"] = user.userDetails._id
        message["body"] = input_chat.getTrimmedText()
        message["date"] = System.currentTimeMillis()
        message["msgStatus"] = 0
        input_chat.setText("")
        GlobalListeners.sendMessages(roomId, message)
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


    override fun onPause() {
        super.onPause()
        val disposable = Completable.fromAction {
            chatDao.updateIsRead(true, roomId)
        }.subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_is_read", "updated")
                }

                override fun onError(e: Throwable) {
                    Log.i("db_is_read", e.message!!)
                }

            })
    }

}

