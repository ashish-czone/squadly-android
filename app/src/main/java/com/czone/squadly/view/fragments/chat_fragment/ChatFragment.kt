package com.czone.squadly.view.fragments.chat_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.adapters.SquadsAdapter
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.GlobalListeners
import com.czone.squadly.view.fragments.BaseFragment
import kotlinx.android.synthetic.main.fragment_chat.*

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : BaseFragment() {

    private lateinit var user: UserResponseModel
    private lateinit var adapter: SquadsAdapter
    private val squadsList: ArrayList<ChatsModel> = ArrayList()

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

        if (AppPreferences.getUser() != null) {
            user = AppPreferences.getUser()!!
            val manager = LinearLayoutManager(activity)
            rv_squads.layoutManager = manager
            adapter = SquadsAdapter(squadsList,user.userDetails._id)
            rv_squads.adapter = adapter
            //showSquads()
            showCurrentSquads()
        }

    }

    private fun showCurrentSquads() {
        //fireStoreViewModel?.getCurrentSquads(user.userDetails._id)
        AppDatabase.getInstance()?.getChatsDao()?.getChats()?.observe(this, Observer { chatList ->

            if (chatList == null) {
                rv_squads.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            if (chatList.isEmpty()) {
                rv_squads.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }

            rv_squads.visibility = View.VISIBLE
            empty_chat.visibility = View.GONE
            squadsList.clear()
            squadsList.addAll(chatList)
            adapter.notifyDataSetChanged()
        })


        AppDatabase.getInstance()?.getChatsDao()?.getSent()?.observe(this, Observer { chatList->
            for(i in chatList)
                GlobalListeners.getSquadChats(i.matchId,i.sent!!)
        })
    }

    override fun onResume() {
        super.onResume()
        if (AppPreferences.getUser() != null) {
            //showSquads()
            //showCurrentSquads()
        }

    }


    /*private fun showSquads() {
        val liveData = fireStoreViewModel?.getSquads(user.userDetails._id)
        liveData?.removeObservers(this)
        liveData?.observe(this, Observer { it_val ->
            var it = it_val
            if (it == null) {
                rv_squads.visibility = View.GONE
                empty_chat.visibility = View.VISIBLE
                return@Observer
            }
            if (it.count() == 0) {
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
                fireStoreViewModel?.getChats(it1.match_id!!)?.observe(this, Observer { it2 ->
                    if (it2 != null) {
                        Log.e("ChatRoomActivity", "Listen failed.")

                    }
                    if (it2 != null && it2.isNotEmpty()) {
                        var newSquads = adapter.squads
                        newSquads.forEach { squad ->
                            if (squad.match_id == it1.match_id) {
                                squad.message = it2.first().body
                                squad.sent = it2.first().date
                                squad.sender_name = it2.first().sendName
                            }
                        }
                        newSquads = newSquads.sortedBy {
                            if (it.sent != null) {
                                it.sent
                            } else {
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

    }*/

}