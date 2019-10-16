package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import com.czone.squadly.ui.main.ClearChatDialogFragment
import com.czone.squadly.ui.main.UnmatchDialogFragment
import com.google.firebase.firestore.FirebaseFirestore
import android.graphics.drawable.Drawable
import androidx.core.app.ComponentActivity
import androidx.core.app.ComponentActivity.ExtraData
import androidx.core.content.ContextCompat.getSystemService
import android.icu.lang.UCharacter.GraphemeClusterBreak.T
import android.widget.*


class ConversationScreen : AppCompatActivity() {

    private lateinit var input_chat_btn: ImageView;

    companion object {
        const val COLLECTION_KEY = "Chat"
        const val DOCUMENT_KEY = "Message"
        const val NAME_FIELD = "Name"
        const val TEXT_FIELD = "Text"
    }

    private val firestoreChat by lazy {
        FirebaseFirestore.getInstance().collection(COLLECTION_KEY).document(DOCUMENT_KEY)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_conversation_screen)
        setSupportActionBar(findViewById(R.id.toolbar))

        input_chat_btn = findViewById(R.id.input_chat_btn);
        input_chat_btn.setOnClickListener {
            sendMessage()

        }

        supportActionBar?.title = "Allan & Joanna"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //supportActionBar?.setDisplayOptions()
        realtimeUpdateListener()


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



    private fun sendMessage() {
        val newMessage = mapOf(
            NAME_FIELD to "aman",
            TEXT_FIELD to "test"
        )
        firestoreChat.set(newMessage)
            .addOnSuccessListener( {
                Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show()
            })
            .addOnFailureListener {
                    e ->
                Log.e("ERROR", e.message)
            }
    }

    private fun realtimeUpdateListener() {
        firestoreChat.addSnapshotListener { documentSnapshot, e ->
            when {
                e != null -> Log.e("ERROR", e.message)
                documentSnapshot != null && documentSnapshot.exists() -> {
                    with(documentSnapshot) {
                        //textDisplay.text = "${data[NAME_FIELD]}:${data[TEXT_FIELD]}"
                    }
                }
            }
        }
    }
}

