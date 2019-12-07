package com.czone.squadly

import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.FontRequest
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import com.czone.squadly.ui.main.ClearChatDialogFragment
import com.czone.squadly.ui.main.UnmatchDialogFragment
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.emoji.text.EmojiCompat
import androidx.emoji.text.FontRequestEmojiCompatConfig
import com.czone.squadly.Models.ChatMessage
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import com.czone.squadly.data.ChatsAdapter
import com.google.firebase.firestore.*
import com.google.firebase.firestore.FirebaseFirestore
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.Models.User
import com.czone.squadly.utils.AppState
import androidx.core.app.ComponentActivity
import androidx.core.app.ComponentActivity.ExtraData
import androidx.core.content.ContextCompat.getSystemService
import android.icu.lang.UCharacter.GraphemeClusterBreak.T
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.api.ApiService
import com.czone.squadly.data.FirestoreViewModel
import com.czone.squadly.data.SquadsAdapter
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.fragment_chat.*


class ConversationScreen : AppCompatActivity() {

    private lateinit var adapter: ChatsAdapter

    private lateinit var roomId:String
    private lateinit var user: User
    var disposable: Disposable? = null

    var users: User? = null

    private lateinit var input_chat_btn: ImageView;



    companion object {

        public lateinit var squad: SquadMessage
        // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F4BB] (PERSONAL COMPUTER)
        private val WOMAN_TECHNOLOGIST = ""
       private val WOMAN_DANCER = EmojiCompat.get().process("")


        // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F3A4] (MICROPHONE)
        private val WOMAN_SINGER = ""


        const val COLLECTION_KEY = "chats"

        var viaItsMatchScreen:Boolean = false
    }



    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_screen)
        setSupportActionBar(findViewById(R.id.toolbar))
        user = AppState.create().getUser()!!

        conversation_user1.text = squad.user1!!.name
        conversation_user2.text = squad.user2!!.name

        Utils.showProfilePic(pic1, user.userDetails.profile_pic, user.userDetails.gender)
        val partner = AppState.create().getPartner()
        if(partner != null){
            Utils.showProfilePic(pic2, partner!!.userDetails.profile_pic, partner!!.userDetails.gender)
        }else{
            getProfile()  //load partner
        }
        Utils.showProfilePic(pic3, "profile_"+ squad.user1!!.user_id, squad.user1!!.gender)
        Utils.showProfilePic(pic4, "profile_"+ squad.user2!!.user_id, squad.user2!!.gender)

        roomId = squad.match_id!!




        input_chat_btn = findViewById(R.id.input_chat_btn);
        input_chat_btn.setOnClickListener {
            sendMessage()
        }



        supportActionBar?.setDisplayHomeAsUpEnabled(true)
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
        AppState.create().saveClearChat(roomId, System.currentTimeMillis())
        showChatMessages()
        if(::adapter.isInitialized){
            adapter.chats = mutableListOf()
            adapter.notifyDataSetChanged()
        }


    }


    private fun showChatMessages() {
        val firestoreViewModel = ViewModelProviders.of(this)
            .get(FirestoreViewModel::class.java)
        val liveData = firestoreViewModel.getChats(roomId)!!
        liveData.removeObservers(this)
        liveData.observe(this, Observer {
            if (it != null) {
                Log.e("ChatRoomActivity", "Listen failed.")

            }
            if(it == null || it.isEmpty()){
                return@Observer
            }

            AppState.create().saveMessage(roomId, it.first().date!!)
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

                ClearChatDialogFragment().show(supportFragmentManager, "Title")
                true
            }
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment.roomId = roomId
                UnmatchDialogFragment.squad = squad
                UnmatchDialogFragment().show(supportFragmentManager, "Title")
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
        chat.put("senderId", user.userDetails._id.toString())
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


    private fun getProfile() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        users = AppState.create().getUser();
        val getProfileRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?.match_user_id
        )

        disposable =
            ApiService.instance.getProfile(getProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showPartnerResult(result) },
                    { error -> showPartnerError(error.message) }
                )
    }

    private fun showPartnerResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
//            val user: User? = Gson().fromJson(json, User::class.java)
//            AppState.create().saveUser(user!!)
            val partner = Gson().fromJson(json, User::class.java)
            Utils.showProfilePic(pic2, partner!!.userDetails.profile_pic, partner!!.userDetails.gender)

            AppState.create().savePartner(partner!!)

            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());

        }
    }
    private fun showPartnerError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }


    override fun onBackPressed() {
        super.onBackPressed()
        if(viaItsMatchScreen){
            viaItsMatchScreen = false
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)

        }else{
            finish()
        }
    }



}

