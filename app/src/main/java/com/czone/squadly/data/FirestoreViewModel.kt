package com.czone.squadly.data

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.czone.squadly.Models.ChatMessage
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.Models.SquadMessageUser
import com.czone.squadly.ui.main.ChatFragment
import com.google.firebase.firestore.*

class FirestoreViewModel : ViewModel(){

    val TAG = "FIRESTORE_VIEW_MODEL"
    var db = FirebaseFirestore.getInstance()
    var savedSquads : MutableLiveData<List<SquadMessage>> = MutableLiveData()
    var savedMessages : MutableMap<String, MutableLiveData<List<ChatMessage>>> = mutableMapOf()

    fun getSquads(userId: String): LiveData<List<SquadMessage>> {
        db!!.collection("squad").document(userId).collection("chat_threads")
            //.whereEqualTo("user_id", userId)
            .addSnapshotListener(EventListener<QuerySnapshot> { value, e ->

                if (e != null) {
                    Log.w(TAG, "Listen failed.", e)
                    savedSquads.value = null
                    return@EventListener
                }

                var savedAddressList : MutableList<SquadMessage> = mutableListOf()
                for (doc in value!!) {
                    //var addressItem = doc.toObject(SquadMessage::class.java)
                    var user1 = doc.get("user1") as MutableMap<String, String>
                    var user2 = doc.get("user2") as MutableMap<String, String>
                    var addressItem = SquadMessage(
                        doc.id,
                        doc.getString("match_id"),
                        doc.getString("match_squad_id"),
                        SquadMessageUser(
                            user1["gender"]!!,
                            user1["name"]!!,
                            user1["user_id"]!!
                        ),
                        SquadMessageUser(
                            user2["gender"]!!,
                            user2["name"]!!,
                            user2["user_id"]!!
                        )
                    )
                    savedAddressList.add(addressItem)
                    getChats(addressItem.match_id!!)
                }
                savedSquads.value = savedAddressList

            })

        return savedSquads
    }

    fun getChats(squadId: String) : MutableLiveData<List<ChatMessage>>?{

            db!!.collection("chat_new").document(squadId).collection("msg_list")
                .addSnapshotListener(EventListener<QuerySnapshot>() { value: QuerySnapshot?, e: FirebaseFirestoreException? ->

                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e)
                        savedMessages[squadId]?.value = null
                        return@EventListener
                    }

                    var savedMessagesList : MutableList<ChatMessage> = mutableListOf()
                    for (doc in value!!) {
                        var addressItem = doc.toObject(ChatMessage::class.java)
                        savedMessagesList.add(addressItem)
                    }
                    savedMessages[squadId]?.value = savedMessagesList

//                    messages.add(
//                        ChatMessage(
//                            doc.id,
//                            doc.getString("chat_room_id"),
//                            doc.getString("sender_id"),
//                            doc.getString("message"),
//                            doc.getLong("sent")
//                        )
//                    )
                    //                    if (e == null) {
//
//                        for (dc in snapshots!!.documentChanges) {
//                            when (dc.type) {
//                                DocumentChange.Type.ADDED -> Log.d("getChats", "New message: ${dc.document.data}")
//                                //DocumentChange.Type.MODIFIED -> Log.d("getChats", "Modified city: ${dc.document.data}")
//                                //DocumentChange.Type.REMOVED -> Log.d("getChats", "Removed city: ${dc.document.data}")
//                            }
//                        }
//                    }


                })
            return savedMessages[squadId]


    }

}