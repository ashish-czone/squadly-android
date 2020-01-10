package com.czone.squadly.view_model

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.czone.squadly.models.ChatMessage
import com.czone.squadly.models.SquadThread
import com.czone.squadly.models.SquadThreadUser
import com.czone.squadly.utils.AppConstants.chatThreads
import com.czone.squadly.utils.AppConstants.pauseTill
import com.czone.squadly.utils.AppConstants.paused
import com.czone.squadly.utils.AppConstants.squad
import com.czone.squadly.utils.AppConstants.squadId
import com.czone.squadly.utils.AppConstants.userData
import com.czone.squadly.utils.AppPreferences
import com.google.firebase.firestore.*
import com.google.gson.Gson

class FirestoreViewModel : ViewModel() {

    private val TAG = "FIRESTORE_VIEW_MODEL"
    private var db = FirebaseFirestore.getInstance()
    var savedSquads: MutableLiveData<List<SquadThread>> = MutableLiveData()
    var savedMessages: MutableMap<String, MutableLiveData<List<ChatMessage>>> = mutableMapOf()
    var chatListener: MutableMap<String, ListenerRegistration> = mutableMapOf()

    var squadsListener: ListenerRegistration? = null
    val isPaused = MutableLiveData<MutableMap<String, Any?>>()
    val isSquad = MutableLiveData<Boolean>()

    fun getSquads(userId: String): LiveData<List<SquadThread>> {
        squadsListener?.remove()
        squadsListener =
            db.collection(squad) // squads
            .document(userId)    // userId
            .collection(chatThreads)  // chat list threads docs
            //.whereEqualTo("user_id", userId)
            .addSnapshotListener(EventListener<QuerySnapshot> { value, e ->

                if (e != null) {
                    Log.w(TAG, "Squad Listen failed.", e)
                    savedSquads.value = null
                    return@EventListener
                }

                val savedAddressList: MutableList<SquadThread> = mutableListOf()
                for (doc in value!!) {
                    //var addressItem = doc.toObject(SquadMessage::class.java)
                    val user1 = doc.get("user1") as? MutableMap<String, String>
                    val user2 = doc.get("user2") as? MutableMap<String, String>
                    user1?.apply {
                        val addressItem = SquadThread(
                            doc.id,
                            doc.getString("match_id"),
                            doc.getString("match_squad_id"),
                            SquadThreadUser(
                                user1["gender"]!!,
                                user1["name"]!!,
                                user1["user_id"]!!
                            ),
                            SquadThreadUser(
                                user2?.get("gender")!!,
                                user2["name"]!!,
                                user2["user_id"]!!
                            ),
                            doc.getLong("create_time")
                        )
                        savedAddressList.add(addressItem)
                        getChats(addressItem.match_id!!)
                    }

                }
                savedSquads.value = savedAddressList

            })

        return savedSquads
    }


    fun getCurrentSquads(userId:String){
        val squadRef = db.collection(squad)
            .document(userId)
            .collection(chatThreads)
        squadRef.addSnapshotListener { collections, exception ->
            if(exception!=null){
                Log.w(TAG, "Listen failed.", exception)
                return@addSnapshotListener
            }

            if(collections!=null && !collections.isEmpty){

                for(doc in collections){
                    val docData = Gson().fromJson(doc.data.toString(),SquadThread::class.java)
                    docData.id = doc.id


                }
            }
        }


    }

    fun getChats(squadId: String): LiveData<List<ChatMessage>> {

        var query = db.collection("chat_new").document(squadId).collection("msg_list")
            .orderBy("date", Query.Direction.DESCENDING)

        val clearChatStamps = AppPreferences.getClearChats()
        if (clearChatStamps[squadId] != null) {
            query = query.whereGreaterThan("date", clearChatStamps[squadId] as Long)
        }

        Log.e("Query", query.toString())
        chatListener[squadId]?.remove()
        chatListener[squadId] = query
            .addSnapshotListener(EventListener<QuerySnapshot> { value: QuerySnapshot?, e: FirebaseFirestoreException? ->

                if (e != null) {
                    Log.w(TAG, "Listen failed.", e)
                    savedMessages[squadId]?.value = null
                    return@EventListener
                }
//                    savedSquads.value!!.forEachIndexed { index, it ->
//                        if(it.match_id == squadId){
//                            savedSquads.value!![index].message = it.message
//                            savedSquads.value!![index].sent = it.sent
//                        }
//                    }
                val savedMessagesList: MutableList<ChatMessage> = mutableListOf()
                for (doc in value!!) {
                    val addressItem =
                        ChatMessage(
                            doc.id,
                            doc.getLong("attachmentType"),
                            doc.getString("matchId"),
                            doc.getString("sendName"),
                            doc.getString("senderId"),
                            doc.getString("body"),
                            doc.getLong("date"),
                            doc.getLong("messageStatus")
                        )

                    savedMessagesList.add(addressItem)
                }
                savedMessages[squadId]?.value = savedMessagesList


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
        if (savedMessages[squadId] == null) {
            savedMessages[squadId] = MutableLiveData()
        }
        return savedMessages[squadId]!!


    }

    fun getCurrentStatus(userId: String?) {
        val docRef = db.collection(userData).document(userId!!)
        docRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w(TAG, "Listen failed.", e)
                isPaused.value = mutableMapOf(paused to false)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                isPaused.value =
                    if (snapshot.data?.get(paused) as Boolean && snapshot.data?.get(pauseTill) != null)
                        mutableMapOf(paused to true, pauseTill to snapshot.data?.get(pauseTill))
                    else
                        mutableMapOf(paused to false)
                Log.d(TAG, "Current data: ${snapshot.data}")
            } else {
                Log.d(TAG, "Current data: null")
                isPaused.value = mutableMapOf(paused to false)
            }
        }

    }


    fun registerWithFireStore(userId: String) {

        val docRef = db.collection("userdata").document(userId)
        docRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w(TAG, "Listen failed.", e)
                // nothing to do here
                // isSquad.value = true
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                if (snapshot.data?.get(squadId) != null) {
                    isSquad.value = snapshot.data?.get(squadId).toString().trim() != ""
                    Log.d(TAG, "Current data: ${snapshot.data}")
                }
            } else {
                Log.d(TAG, "Current data: no data in this user_id")
            }
        }
    }

}