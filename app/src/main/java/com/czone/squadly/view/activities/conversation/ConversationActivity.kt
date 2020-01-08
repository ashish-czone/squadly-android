package com.czone.squadly.view.activities.conversation

import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import com.czone.squadly.view.fragments.clear_chat_dialog_fragment.ClearChatDialogFragment
import com.czone.squadly.view.fragments.unmatch_dialog_fragment.UnmatchDialogFragment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.emoji.text.EmojiCompat
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import com.czone.squadly.adapters.ChatsAdapter
import com.google.firebase.firestore.FirebaseFirestore
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.models.User
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.models.SquadMessage
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view_model.FirestoreViewModel
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.utils.Utils
import io.reactivex.disposables.Disposable


class ConversationActivity : AppCompatActivity() {

    private lateinit var adapter: ChatsAdapter

    private lateinit var roomId:String
    private lateinit var user: User
    var disposable: Disposable? = null

    private lateinit var inputChatBtn: ImageView
    private var viaItsMatchScreen:Boolean = false



    companion object {

        lateinit var squad: SquadMessage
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
        viaItsMatchScreen = intent.getBooleanExtra("via_match_screen",false)
        setSupportActionBar(findViewById(R.id.toolbar))


        user = AppPreferences.getUser()!!

        conversation_user1.text = squad.user1!!.name
        conversation_user2.text = squad.user2!!.name

        Utils.showProfilePic(pic1, "profile_"+user.userDetails._id, user.userDetails.gender)

       AppPreferences.onPartnerFetched { partner ->
            Utils.showProfilePic(pic2, "profile_"+partner.userDetails._id, partner.userDetails.gender)
        }
        Utils.showProfilePic(pic3, "profile_"+ squad.user1!!.user_id, squad.user1!!.gender)
        Utils.showProfilePic(pic4, "profile_"+ squad.user2!!.user_id, squad.user2!!.gender)

        roomId = squad.match_id!!




        inputChatBtn = findViewById(R.id.input_chat_btn)
        inputChatBtn.setOnClickListener {
            sendMessage()
        }



        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.navigationIcon = getDrawable(R.drawable.back_icon)

        //supportActionBar?.setDisplayOptions()
        // set a LinearLayoutManager with default orientation
        val manager = LinearLayoutManager(this)
        manager.reverseLayout = true
        chats.layoutManager = manager
        chats.addOnLayoutChangeListener { vw, left, top, right, bottom,
            oldLeft, oldTop, oldRight, oldBottom ->
            if ( bottom < oldBottom) {
               chats.postDelayed( {
                   chats.scrollToPosition(0)
               }, 50)

            }

        }
        showChatMessages()

    }

    fun clearChat(){
        AppPreferences.saveClearChat(roomId, System.currentTimeMillis())
        showChatMessages()
        if(::adapter.isInitialized){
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
            if(it == null || it.isEmpty()){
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
            android.R.id.home -> {
                if(viaItsMatchScreen){
                    viaItsMatchScreen = false
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)

                }else{
                    finish()
                }

                true
            }
            R.id.action_clear_chat -> {
                //newGame()

                ClearChatDialogFragment()
                    .show(supportFragmentManager, "Title")
                true
            }
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment.roomId = roomId
                UnmatchDialogFragment.squad =
                    squad
                UnmatchDialogFragment()
                    .show(supportFragmentManager, "Title")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    private fun getEmoji(){
        EmojiCompat.get().registerInitCallback(object : EmojiCompat.InitCallback() {
            override fun onInitialized() {
                val compat = EmojiCompat.get()
//                regularTextView.text =  compat.process(getString(
//                    R.string.regular_text_view, EMOJI))
            }
        })

    }

    private fun sendMessage() {
        if (input_chat.text.toString() == "") {
            Toast.makeText(this, "Please Enter Message", Toast.LENGTH_SHORT).show()
            return
        }
        val chat = mutableMapOf<String, Any>()
        chat.put("attachmentType", 6)
        chat.put("matchId", roomId)
        chat.put("sendName", user.userDetails.name)
        chat.put("senderId", user.userDetails._id)
        chat.put("body", input_chat.text.toString())
        chat.put("date", System.currentTimeMillis())
        chat.put("msgStatus", 0)
        input_chat.setText("")
        FirebaseFirestore.getInstance()
            .collection("chat_new")
            .document(roomId)
            .collection("msg_list")
            .document()
            .set(chat)
            .addOnSuccessListener{
//                Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                    e ->
                Log.e("ERROR", e.message)
            }
    }




    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }


    override fun onBackPressed() {
       // super.onBackPressed()
        if(viaItsMatchScreen){
            viaItsMatchScreen = false
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)

        }else{
            super.onBackPressed()
        }
    }



}

