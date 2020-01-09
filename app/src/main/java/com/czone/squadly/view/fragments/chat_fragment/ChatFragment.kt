package com.czone.squadly.view.fragments.chat_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.view_model.FirestoreViewModel
import com.czone.squadly.adapters.SquadsAdapter
import com.czone.squadly.utils.AppPreferences
import kotlinx.android.synthetic.main.fragment_chat.*

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : Fragment() {

    private lateinit var firestoreViewModel: FirestoreViewModel
    private lateinit var user: User
    private lateinit var adapter: SquadsAdapter

    //private var squadsList: MutableList<String> = mutableListOf<String>()


    /*companion object {
        const val COLLECTION_KEY = "squad"
    }*/

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firestoreViewModel = ViewModelProviders.of(this)
            .get(FirestoreViewModel::class.java)
        if(AppPreferences.getUser() != null){
            user = AppPreferences.getUser()!!
            val manager = LinearLayoutManager(activity)
            manager.reverseLayout = true
            rv_squads.layoutManager = manager
            showSquads()
        }

    }

    override fun onResume() {
        super.onResume()
        if(AppPreferences.getUser() != null){
            showSquads()
        }

    }


    private fun showSquads() {
        val liveData = firestoreViewModel.getSquads(user.userDetails._id)
        liveData.removeObservers(this)
        liveData.observe(this, Observer { it_val ->
            var it = it_val
            if(it == null){
                rv_squads.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            if(it.count() == 0){
                rv_squads.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            rv_squads.visibility = View.VISIBLE
            empty_chat.visibility = View.GONE


            it = it.sortedBy {
                it.create_time
            }
            adapter = SquadsAdapter(it, user.userDetails._id)
            rv_squads.adapter = adapter
            adapter.notifyDataSetChanged()

            it.forEach { it1 ->
                firestoreViewModel.getChats(it1.match_id!!).observe(this, Observer { it2 ->
                    if (it2 != null) {
                        Log.e("ChatRoomActivity", "Listen failed.")

                    }
                    if(it2 != null && it2.isNotEmpty()){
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
                        adapter = SquadsAdapter(
                            newSquads,
                            user.userDetails._id
                        )
                        rv_squads.adapter = adapter
                        adapter.notifyDataSetChanged()
                    }

                })

            }


        })

    }

}