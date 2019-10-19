package com.czone.squadly.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.util.Log
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.ConversationScreen
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.Models.ChatMessage
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.data.ChatsAdapter
import com.czone.squadly.data.SquadsAdapter
import com.czone.squadly.utils.AppState
import com.google.firebase.firestore.*
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import kotlinx.android.synthetic.main.fragment_chat.*

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : Fragment() {

    private lateinit var conversation: LinearLayout;

    private lateinit var db: FirebaseFirestore
    private lateinit var user: User
    private lateinit var adapter: SquadsAdapter

    companion object {
        const val COLLECTION_KEY = "squads"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_chat, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = FirebaseFirestore.getInstance()
        user = AppState.create().getUser()!!
        val manager = LinearLayoutManager(activity)
        manager.reverseLayout = true
        squads.layoutManager = manager
        showSquads()
    }

    fun getSquads(userId: String, listener: EventListener<QuerySnapshot>) {
        db!!.collection(ChatFragment.COLLECTION_KEY)
            .whereEqualTo("user_id", userId)
            .addSnapshotListener(listener)
    }

    private fun showSquads() {
        getSquads(user!!.userDetails._id.toString(), EventListener<QuerySnapshot>() { snapshots: QuerySnapshot?, e: FirebaseFirestoreException? ->

            if (e != null) {
                Log.e("ChatRoomActivity", "Listen failed.", e)

            }
            if(snapshots == null){
                return@EventListener
            }
            val messages = mutableListOf<SquadMessage>()
            for (doc in snapshots) {
                messages.add(
                    SquadMessage(
                        doc.id,
                        doc.getLong("user_id")!!,
                        doc.getString("user1_pic"),
                        doc.getString("user2_pic"),
                        doc.getString("message"),
                        doc.getLong("sent")
                    )
                )
            }

            adapter = SquadsAdapter(messages, user.userDetails._id.toString())
            squads.adapter = adapter
            adapter.notifyDataSetChanged()
        })
    }

}