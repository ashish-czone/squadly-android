package com.czone.squadly.view_model

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.czone.squadly.models.ChatMessage
import com.czone.squadly.models.SquadThread
import com.czone.squadly.models.SquadThreadUser
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import com.czone.squadly.utils.AppConstants.chatData
import com.czone.squadly.utils.AppConstants.chatThreads
import com.czone.squadly.utils.AppConstants.date
import com.czone.squadly.utils.AppConstants.isSquadActive
import com.czone.squadly.utils.AppConstants.msgList
import com.czone.squadly.utils.AppConstants.pauseTill
import com.czone.squadly.utils.AppConstants.paused
import com.czone.squadly.utils.AppConstants.squad
import com.czone.squadly.utils.AppConstants.squadId
import com.czone.squadly.utils.AppConstants.squads
import com.czone.squadly.utils.AppConstants.userData
import com.czone.squadly.utils.AppPreferences
import com.google.firebase.firestore.*
import com.google.gson.Gson
import io.reactivex.Completable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.observers.DisposableCompletableObserver
import io.reactivex.schedulers.Schedulers

class FirestoreViewModel : ViewModel() {

    private val TAG = "FIRESTORE_VIEW_MODEL"
    private var db = FirebaseFirestore.getInstance()
    var savedSquads: MutableLiveData<List<SquadThread>> = MutableLiveData()
    var savedMessages: MutableMap<String, MutableLiveData<List<ChatMessage>>> = mutableMapOf()
    var chatListener: MutableMap<String, ListenerRegistration> = mutableMapOf()

    var squadsListener: ListenerRegistration? = null
    var isSquadListener: ListenerRegistration? = null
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


    /*fun getCurrentSquads(userId: String) {

        val squadRef = db.collection(chatData)
            .document(squads)
            .collection(userId)
        squadRef.addSnapshotListener { collections, exception ->


            if (exception != null) {
                Log.w(TAG, "Listen failed.", exception)
                return@addSnapshotListener
            }

            Completable.fromAction {
                if (collections != null && !collections.isEmpty) {

                    for (doc in collections) {
                        //Log.d("data: ", doc.data.toString())
                        val docData = doc.toObject(SquadThread::class.java)
                        docData.id = doc.id

                        val dao = AppDatabase.getInstance()?.getChatsDao()
                        if (dao?.getChatCount(docData.match_id!!) == 0) {
                            val chat = ChatsModel(
                                docData.match_id!!,
                                docData.match_squad_id,
                                docData.user1,
                                docData.user2,
                                docData.create_time,
                                false
                            )
                            dao.insert(chat)

                        } else {

                        }
                        getSquadChats(docData.match_id!!)
                    }
                }
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(object : DisposableCompletableObserver() {
                    override fun onComplete() {
                        Log.i("db_entry", "squads set")
                    }

                    override fun onError(e: Throwable) {
                        Log.i("db_entry", e.message)
                    }

                })


        }

    }


    fun getSquadChats(matchId: String) {
        val messageDao = AppDatabase.getInstance()?.getMessagesDao()

        val disposable = messageDao?.getDateTimeOfSquad(matchId)
            ?.subscribeOn(Schedulers.computation())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe({ lastDate ->

                val msgRef = db.collection(chatData)
                    .document(matchId)
                    .collection(msgList)
                    .whereGreaterThanOrEqualTo(date, lastDate ?: "-1")
                    .orderBy(date, Query.Direction.DESCENDING)

                msgRef.addSnapshotListener { messages, e ->

                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e)
                        return@addSnapshotListener
                    }

                    Completable.fromAction {
                        val chatsDao = AppDatabase.getInstance()?.getChatsDao()
                        if (messages != null && !messages.isEmpty) {
                            for (msg in messages) {

                                val msgData = Gson().fromJson(
                                    msg.data.toString(),
                                    ChatMessage::class.java
                                )

                                if (messageDao.getMessageExistOrNot(msg.id) == 0) {
                                    val message = MessageModel(
                                        msg.id,
                                        msgData.matchId!!,
                                        msgData.attachmentType,
                                        msgData.sendName,
                                        msgData.senderId,
                                        msgData.body,
                                        msgData.date,
                                        msgData.msgStatus
                                    )
                                    messageDao.insert(message)

                                } else {

                                }
                                val chatModel = chatsDao?.getChat(msg.id)
                                chatModel?.sender_name = msgData.sendName
                                chatModel?.sent = msgData.date
                                chatModel?.message = msgData.body
                                chatModel?.isRead = AppPreferences.getState(isSquadActive) == msg.id
                                chatsDao?.update(chatModel!!)

                            }
                        }
                    }.subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeWith(object : DisposableCompletableObserver() {
                            override fun onComplete() {
                                Log.i("db_entry", "messages set")
                            }

                            override fun onError(e: Throwable) {
                                Log.i("db_entry", "some error")
                            }

                        })

                }
            }, { throwable ->
                Log.i("db_observer", "some error ${throwable.message}")
            })


    }*/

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
                    if (snapshot.data?.get(paused) != null && snapshot.data?.get(paused) as Boolean && snapshot.data?.get(
                            pauseTill
                        ) != null
                    )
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

        val docRef = db.collection(userData).document(userId)
        isSquadListener = docRef.addSnapshotListener { snapshot, e ->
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