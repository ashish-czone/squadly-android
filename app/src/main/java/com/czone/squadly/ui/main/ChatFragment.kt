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
import com.czone.squadly.Models.SquadMessageUser
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.data.ChatsAdapter
import com.czone.squadly.data.FirestoreViewModel
import com.czone.squadly.data.SquadsAdapter
import com.czone.squadly.utils.AppState
import com.google.firebase.firestore.*
import com.google.firebase.firestore.EventListener
import kotlinx.android.synthetic.main.activity_conversation_screen.*
import kotlinx.android.synthetic.main.fragment_chat.*
import java.util.*

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : Fragment() {

    private lateinit var conversation: LinearLayout;

    private lateinit var db: FirebaseFirestore
    private lateinit var user: User
    private lateinit var adapter: SquadsAdapter

    private var squadsList: MutableList<String> = mutableListOf<String>()


    companion object {
        const val COLLECTION_KEY = "squad"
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

    override fun onResume() {
        super.onResume()
        showSquads()
    }


    private fun showSquads() {
        val firestoreViewModel = ViewModelProviders.of(this)
            .get(FirestoreViewModel::class.java)
        val liveData = firestoreViewModel.getSquads(user!!.userDetails._id.toString())
        liveData.removeObservers(this)
        liveData.observe(this, Observer { it_val ->
            var it = it_val
            if(it == null){
                squads_list_wrapper.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            if(it.count() == 0){
                squads_list_wrapper.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            squads_list_wrapper.visibility = View.VISIBLE
            empty_chat.visibility = View.GONE


            it = it.sortedBy {
                it.create_time
            }
            adapter = SquadsAdapter(it, user.userDetails._id.toString())
            squads.adapter = adapter
            adapter.notifyDataSetChanged()

            it.forEach { it1 ->
                firestoreViewModel.getChats(it1.match_id!!).observe(this, Observer { it2 ->
                    if (it2 != null) {
                        Log.e("ChatRoomActivity", "Listen failed.")

                    }
                    if(it2 == null || it2.isEmpty()){
                        return@Observer
                    }

                    var newSquads = adapter.squads
                    newSquads.forEach { squad ->
                        if(squad.match_id == it1.match_id){
                            squad.message = it2.first().body
                            squad.sent = it2.first().date
                            squad.sender_name = it2.first().sendName
                        }
                    }
                    newSquads = newSquads.sortedBy {
                        if(it.sent != null){
                            it.sent
                        }else{
                            it.create_time
                        }
                    }
                    adapter = SquadsAdapter(newSquads, user.userDetails._id.toString())
                    squads.adapter = adapter
                    adapter.notifyDataSetChanged()
                })

            }


        })

    }

}