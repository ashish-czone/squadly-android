package com.czone.squadly.views.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.adapters.SquadsAdapter
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.utils.AppConstants.CURRENT_TIME
import com.czone.squadly.utils.AppConstants.IS_MATCH_ID
import com.czone.squadly.utils.AppConstants.NO_MATCH_ID
import com.czone.squadly.views.activities.ConversationActivity
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import kotlinx.android.synthetic.main.fragment_chat.*

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : BaseFragment() {

    private lateinit var user: UserResponseModel
    private lateinit var adapter: SquadsAdapter
    private val squadsList: ArrayList<ChatsModel> = ArrayList()
    private val homeActivity: HomeActivity by lazy {
        activity as HomeActivity
    }

    //private var squadsList: MutableList<String> = mutableListOf<String>()


    /*companion object {
        const val COLLECTION_KEY = "squad"
    }*/

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // to get updated images of current chats
        CURRENT_TIME = System.currentTimeMillis().toString()
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (appPreferences.getUser() != null) {
            user = appPreferences.getUser()!!
            val manager = LinearLayoutManager(activity)
            rv_squads.layoutManager = manager
            adapter = SquadsAdapter(squadsList, user.userDetails._id)
            rv_squads.adapter = adapter
            //showSquads()
            showCurrentSquads()
        }

    }

    private fun showCurrentSquads() {
        //fireStoreViewModel.getCurrentSquads(user.userDetails._id)
        appDatabase.getChatsDao().getChats().observe(viewLifecycleOwner, Observer { chatList ->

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
            adapter.setData(chatList)
        })


        appDatabase.getChatsDao().getSent().observe(viewLifecycleOwner, Observer { chatList ->
            for (i in chatList)
                fireStoreViewModel.getSquadChats(i.matchId, i.sent!!)
        })
        val isMatchId = appPreferences.getState(IS_MATCH_ID)

        if (isMatchId != NO_MATCH_ID) {
            appDatabase.getChatsDao().getChat(isMatchId!!).observe(viewLifecycleOwner, Observer<ChatsModel> { chat ->
                if (chat != null && appPreferences.getState(IS_MATCH_ID) != NO_MATCH_ID) {
                    val intent = Intent(homeActivity, ConversationActivity::class.java)
                    intent.putExtra("match_id", isMatchId)
                    appPreferences.saveState(IS_MATCH_ID, NO_MATCH_ID)
                    startActivity(intent)
                }
            })
        }
    }

    override fun onResume() {
        super.onResume()
        if (appPreferences.getUser() != null) {
            //fireStoreViewModel.getCurrentSquads(user.userDetails._id)
            //showCurrentSquads()
        }

    }

    override fun onStop() {
        super.onStop()
        //fireStoreViewModel.squadsListener?.remove()
    }

    /*private fun showSquads() {
        val liveData = fireStoreViewModel.getSquads(user.userDetails._id)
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
                fireStoreViewModel.getChats(it1.match_id!!)?.observe(this, Observer { it2 ->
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