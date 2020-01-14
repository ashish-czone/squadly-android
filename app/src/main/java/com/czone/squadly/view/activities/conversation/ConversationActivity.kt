package com.czone.squadly.view.activities.conversation

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import com.czone.squadly.view.fragments.clear_chat_dialog_fragment.ClearChatDialogFragment
import com.czone.squadly.view.fragments.unmatch_dialog_fragment.UnmatchDialogFragment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.emoji.text.EmojiCompat
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import com.czone.squadly.adapters.ChatsAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.models.User
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.models.SquadThread
import com.czone.squadly.R
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.utils.AppConstants.isSquadActive
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.GlobalListeners
import com.czone.squadly.view_model.FirestoreViewModel
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.getTrimmedText
import com.czone.squadly.view.activities.BaseActivity
import com.google.firebase.firestore.FieldValue
import io.reactivex.Completable
import io.reactivex.Scheduler
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers


class ConversationActivity : BaseActivity() {

    private lateinit var adapter: ChatsAdapter

    private lateinit var roomId: String
    private lateinit var user: User
    var disposable: Disposable? = null
    private lateinit var currentChat: ChatsModel

    private var viaItsMatchScreen: Boolean = false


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
        roomId = intent.getStringExtra("match_id")!!

        viaItsMatchScreen = intent.getBooleanExtra("via_match_screen", false)
        databaseViewModel?.getSquad(roomId)?.observe(this, Observer {chat->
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

        //supportActionBar?.setDisplayOptions()
        // set a LinearLayoutManager with default orientation
        val manager = LinearLayoutManager(this)
        manager.reverseLayout = true
        chats.layoutManager = manager
        chats.addOnLayoutChangeListener { vw, left, top, right, bottom,
                                          oldLeft, oldTop, oldRight, oldBottom ->
            if (bottom < oldBottom) {
                chats.postDelayed({
                    chats.scrollToPosition(0)
                }, 50)

            }

        }
        showChatMessages()

    }

    fun clearChat() {
        AppPreferences.saveClearChat(roomId, System.currentTimeMillis())
        showChatMessages()
        if (::adapter.isInitialized) {
            adapter.chats = mutableListOf()
            adapter.notifyDataSetChanged()
        }


    }


    private fun showChatMessages() {
        val firestoreViewModel = ViewModelProviders.of(this)
            .get(FirestoreViewModel::class.java)
        val liveData = firestoreViewModel.getChats(roomId)
        liveData.removeObservers(this)
        liveData.observe(this, Observer {
            if (it != null) {
                Log.e("ChatRoomActivity", "Listen failed.")

            }
            if (it == null || it.isEmpty()) {
                return@Observer
            }

            AppPreferences.saveMessage(roomId, it.first().date!!)
            adapter = ChatsAdapter(it, user.userDetails._id.toString())
            chats.adapter = adapter
            adapter.notifyDataSetChanged()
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

                ClearChatDialogFragment()
                    .show(supportFragmentManager, "Title")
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


    private fun getEmoji() {
        EmojiCompat.get().registerInitCallback(object : EmojiCompat.InitCallback() {
            override fun onInitialized() {
                val compat = EmojiCompat.get()
//                regularTextView.text =  compat.process(getString(
//                    R.string.regular_text_view, EMOJI))
            }
        })

    }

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
        GlobalListeners.sendMessages(roomId,message)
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
        disposable?.dispose()
    }


    override fun onBackPressed() {
        super.onBackPressed()
        val chatDao = AppDatabase.getInstance()?.getChatsDao()
        val disposable = Completable.fromAction {
            chatDao?.getChat(roomId)?.
                subscribeOn(Schedulers.io())
                ?.subscribe {chatModel->
                    chatModel.isRead = true
                    chatDao.update(chatModel)
                }
        }.subscribeOn(Schedulers.io()).subscribe {}

    }


}

