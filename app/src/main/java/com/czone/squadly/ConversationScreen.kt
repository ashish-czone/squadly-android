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



class ConversationScreen : AppCompatActivity() {

    private lateinit var adapter: ChatsAdapter
    private lateinit var db: FirebaseFirestore

    private lateinit var roomId:String
    private lateinit var user: User

    private lateinit var input_chat_btn: ImageView;

    private lateinit var input_emoji_btn: ImageView;


    companion object {
        // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F4BB] (PERSONAL COMPUTER)
        private val WOMAN_TECHNOLOGIST = "\uD83D\uDC69\u200D\uD83D\uDCBB"
       private val WOMAN_DANCER = EmojiCompat.get().process("neutral face \uD83D\uDE10")


        // [U+1F469] (WOMAN) + [U+200D] (ZERO WIDTH JOINER) + [U+1F3A4] (MICROPHONE)
        private val WOMAN_SINGER = "\uD83D\uDC69\u200D\uD83C\uDFA4"

        @JvmField
        val EMOJI = WOMAN_TECHNOLOGIST + " " + WOMAN_SINGER + " " + WOMAN_DANCER
        const val COLLECTION_KEY = "chats"
    }

    private val firestoreChat by lazy {
        FirebaseFirestore.getInstance().collection(COLLECTION_KEY).document()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)



        db = FirebaseFirestore.getInstance()
        roomId = intent.getStringExtra("roomId")

        user = AppState.create().getUser()!!
        setContentView(R.layout.activity_conversation_screen)
        setSupportActionBar(findViewById(R.id.toolbar))

        input_chat_btn = findViewById(R.id.input_chat_btn);
        input_chat_btn.setOnClickListener {
            sendMessage()

        }

        input_emoji_btn = findViewById(R.id.input_emoji_btn);
        input_emoji_btn.setOnClickListener {
            getEmoji()

        }





        supportActionBar?.title = "Allan & Joanna"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //supportActionBar?.setDisplayOptions()
        // set a LinearLayoutManager with default orientation
        val manager = LinearLayoutManager(this)
        manager.reverseLayout = true
        chats.layoutManager = manager
        showChatMessages()

        input_chat.setText(EMOJI)
    }

    fun getChats(roomId: String, listener: EventListener<QuerySnapshot>) {
        db!!.collection(COLLECTION_KEY)
            .whereEqualTo("chat_room_id", roomId)
            .orderBy("sent", Query.Direction.DESCENDING)
            .addSnapshotListener(listener)
    }

    private fun showChatMessages() {
        getChats(roomId, EventListener<QuerySnapshot>() { snapshots: QuerySnapshot?, e: FirebaseFirestoreException? ->

                if (e != null) {
                    Log.e("ChatRoomActivity", "Listen failed.", e)

                }
                if(snapshots == null){
                    return@EventListener
                }
                val messages = mutableListOf<ChatMessage>()
                for (doc in snapshots) {
                    messages.add(
                        ChatMessage(
                            doc.id,
                            doc.getString("chat_room_id"),
                            doc.getString("sender_id"),
                            doc.getString("message"),
                            doc.getLong("sent")
                        )
                    )
                }

                adapter = ChatsAdapter(messages, user.userDetails._id.toString())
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
                finish()
                true
            }
            R.id.action_clear_chat -> {
                //newGame()
                ClearChatDialogFragment().show(supportFragmentManager, "Title")
                true
            }
            R.id.action_unmatch -> {
                //showHelp()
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

        val chat = mutableMapOf<String, Any>()
        chat.put("chat_room_id", roomId)
        chat.put("sender_id", user.userDetails._id.toString())
        chat.put("message", input_chat.text.toString())
        chat.put("sent", System.currentTimeMillis())
        input_chat.setText("")
        FirebaseFirestore.getInstance().collection(COLLECTION_KEY).document().set(chat)
            .addOnSuccessListener{
                Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                    e ->
                Log.e("ERROR", e.message)
            }
    }







}

