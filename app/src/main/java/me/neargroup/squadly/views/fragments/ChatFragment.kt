package me.neargroup.squadly.views.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.room_db.tables.ChatsModel
import me.neargroup.squadly.utils.AppConstants.CURRENT_TIME
import kotlinx.android.synthetic.main.fragment_chat.*
import me.neargroup.squadly.adapters.SquadsAdapter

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
            adapter = SquadsAdapter(
                squadsList,
                user.userDetails._id
            )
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


        /*appDatabase.getChatsDao().getSent().observe(viewLifecycleOwner, Observer { chatList ->
            for (i in chatList) fireStoreViewModel.getSquadChats(i.matchId, i.sent!!)
        })*/
        /*val isMatchId = appPreferences.getState(IS_MATCH_ID)

        if (isMatchId != NO_MATCH_ID) {
            appDatabase.getChatsDao().getChat(isMatchId!!).observe(viewLifecycleOwner, Observer<ChatsModel> { chat ->
                if (chat != null && appPreferences.getState(IS_MATCH_ID) != NO_MATCH_ID) {
                    val intent = Intent(homeActivity, ConversationActivity::class.java)
                    intent.putExtra("match_id", isMatchId)

                    startActivity(intent)
                }
            })
        }*/
    }

    /*override fun onResume() {
        super.onResume()
        if (appPreferences.getUser() != null) {
            //fireStoreViewModel.getCurrentSquads(user.userDetails._id)
            //showCurrentSquads()
        }

    }*/

}