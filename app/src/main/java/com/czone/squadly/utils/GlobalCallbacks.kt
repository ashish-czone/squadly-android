package com.czone.squadly.utils

import android.util.Log
import com.czone.squadly.models.ChatMessageModel
import com.czone.squadly.models.SquadThreadModel
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import com.czone.squadly.utils.AppConstants.CHAT_DATA
import com.czone.squadly.utils.AppConstants.CHATS
import com.czone.squadly.utils.AppConstants.DATE
import com.czone.squadly.utils.AppConstants.SQUADS
import com.google.firebase.firestore.*
import com.google.gson.Gson
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.observers.DisposableCompletableObserver
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject

object GlobalCallbacks {

    private val settings = FirebaseFirestoreSettings.Builder()
        .setPersistenceEnabled(true)
        .build()

    private var db = FirebaseFirestore.getInstance()
    private const val TAG = "Global Listeners"
    private var chatListener: MutableMap<String, ListenerRegistration> = mutableMapOf()
    var squadListener: ListenerRegistration? = null
    private lateinit var squadDisposable: Disposable

   /* fun getCurrentSquads(userId: String) {
        db.firestoreSettings = settings
        val squadRef = db.collection(CHAT_DATA)
            .document(SQUADS)
            .collection(userId)
        squadListener = squadRef.addSnapshotListener { collections, exception ->

            val list = ArrayList<String>()
            if (exception != null) {
                Log.w(TAG, "Listen failed.", exception)
                checkForDelete(listOf())
                return@addSnapshotListener
            }
            Observable.create<String> { emitter ->
                if (collections != null && !collections.isEmpty) {

                    for (doc in collections) {
                        //Log.d("data: ", doc.data.toString())
                        val docData = doc.toObject(SquadThreadModel::class.java)
                        docData.id = doc.id

                        val dao = AppDatabase.getInstance()?.getChatsDao()
                        if (dao?.getChatCount(docData.match_id!!) == 0) {
                            val chat = ChatsModel(
                                docData.match_id!!,
                                docData.match_squad_id,
                                docData.user1,
                                docData.user2,
                                docData.create_time,
                                false,
                                sent = docData.create_time
                            )
                            dao.insert(chat)

                        }
                        emitter.onNext(docData.match_id!!)

                    }
                }
                emitter.onComplete()
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<String> {
                    override fun onComplete() {
                        Log.i("db_squad", "squads set")
                        checkForDelete(list)
                        squadDisposable.dispose()
                    }

                    override fun onSubscribe(d: Disposable) {
                        squadDisposable = d
                    }

                    override fun onNext(matchId: String) {
                        //getSquadChats(matchId)
                        list.add(matchId)
                    }

                    override fun onError(e: Throwable) {
                        Log.i("db_squad_error", e.message!!)
                    }

                }
                )
            *//*.subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_squad", "squads set")
                }

                override fun onError(e: Throwable) {
                    Log.i("db_squad_error", e.message!!)
                }

            })*//*


        }

    }

    fun getSquadChats(matchId: String, lastDate: Long) {
        chatListener[matchId]?.remove()
        val chatsDao = AppDatabase.getInstance()?.getChatsDao()
        val msgRef = db.collection(CHAT_DATA)
            .document(CHATS)
            .collection(matchId)
            .whereGreaterThan(DATE, lastDate)
            .orderBy(DATE)

        chatListener[matchId] = msgRef.addSnapshotListener { messages, e ->

            if (e != null) {
                Log.w(TAG, "Listen failed.", e)
                return@addSnapshotListener
            }
            var messageDisposable: Disposable? = null
            Observable.create<String> { emitter ->
                val messageDao = AppDatabase.getInstance()?.getMessagesDao()
                if (messages != null && !messages.isEmpty) {
                    for (msg in messages) {

                        val msgData = msg.toObject(ChatMessageModel::class.java)

                        if (messageDao?.getMessageExistOrNot(msg.id) == 0) {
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
                            emitter.onNext("new_message_arrived")

                        }
                        chatsDao?.updateChat(
                            false,
                            msgData.sendName!!,
                            msgData.senderId!!,
                            msgData.date!!,
                            msgData.body!!,
                            matchId
                        )
                        emitter.onNext("chat_updated")

                        *//*chatModel.senderName = msgData.sendName
                        chatModel.senderId = msgData.senderId
                        chatModel.sent = msgData.date
                        chatModel.message = msgData.body
                        chatModel.isRead = false
                        chatsDao.update(chatModel)*//*


                    }
                    emitter.onComplete()
                }
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : Observer<String> {
                    override fun onComplete() {
                        Log.i("db_messages", "completed...")
                        messageDisposable?.dispose()
                    }

                    override fun onSubscribe(d: Disposable) {
                        messageDisposable = d
                    }

                    override fun onNext(t: String) {

                        Log.i("db_messages", t)
                    }

                    override fun onError(e: Throwable) {
                        Log.i("db_messages", e.message!!)
                    }

                })


        }
    }

    fun sendMessages(matchId: String, message: MutableMap<String, Any>) {
        db.firestoreSettings = settings
        val newMsgDoc = db.collection(CHAT_DATA).document(CHATS).collection(matchId).document()
        val id = newMsgDoc.id
        newMsgDoc.set(message)
        val disposable = Completable.fromAction {
            Log.i("here_i_am", JSONObject(message as Map<String, Any>).toString())
            val messageModel = Gson().fromJson(
                JSONObject(message as Map<String, Any>).toString(),
                MessageModel::class.java
            )
            messageModel.messageId = id
            val dao = AppDatabase.getInstance()?.getMessagesDao()
            dao?.insert(messageModel)
        }.subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_single_message", "set")
                    setChatSeen(matchId)
                }

                override fun onError(e: Throwable) {
                    Log.i("db_single_message_error", e.message!!)
                }

            })
    }

    fun setChatSeen(roomId:String){
        val disposable = Completable.fromAction {
            AppDatabase.getInstance()?.getChatsDao()!!.updateIsRead(true, roomId)
        }.subscribeOn(Schedulers.io())
            .subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_is_read", "updated")
                }

                override fun onError(e: Throwable) {
                    Log.i("db_is_read", e.message!!)
                }

            })
    }

    fun checkForDelete(chatList:List<String>){

        val disposable = Completable.fromAction {
            AppDatabase.getInstance()?.getChatsDao()!!.deleteChat(chatList)
        }.subscribeOn(Schedulers.io())
            .subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_chat_deletion", "success")
                }

                override fun onError(e: Throwable) {
                    Log.i("db_is_read", e.message!!)
                }

            })

    }*/

}


/*
fun getSquads(userId: String): LiveData<List<SquadThreadModel>> {
    squadsListener?.remove()
    squadsListener =
        db.collection(AppConstants.SQUAD) // squads
            .document(userId)    // userId
            .collection(AppConstants.CHAT_THREADS)  // chat list threads docs
            //.whereEqualTo("user_id", userId)
            .addSnapshotListener(EventListener<QuerySnapshot> { value, e ->

                if (e != null) {
                    Log.w(TAG, "Squad Listen failed.", e)
                    savedSquads.value = null
                    return@EventListener
                }

                val savedAddressList: MutableList<SquadThreadModel> = mutableListOf()
                for (doc in value!!) {
                    //var addressItem = doc.toObject(SquadMessage::class.java)
                    val user1 = doc.get("user1") as? MutableMap<String, String>
                    val user2 = doc.get("user2") as? MutableMap<String, String>
                    user1?.apply {
                        val addressItem = SquadThreadModel(
                            doc.id,
                            doc.getString("match_id"),
                            doc.getString("match_squad_id"),
                            ChatUsersModel(
                                user1["gender"]!!,
                                user1["name"]!!,
                                user1["user_id"]!!
                            ),
                            ChatUsersModel(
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


*/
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


}*//*


fun getChats(squadId: String): LiveData<List<ChatMessageModel>> {

    var query = db.collection("chat_new").document(squadId).collection("msg_list")
        .orderBy("date", Query.Direction.DESCENDING)

    //val clearChatStamps = AppPreferences.getClearChats()
    */
/*if (clearChatStamps[squadId] != null) {
        query = query.whereGreaterThan("date", clearChatStamps[squadId] as Long)
    }*//*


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
            val savedMessagesList: MutableList<ChatMessageModel> = mutableListOf()
            for (doc in value!!) {
                val addressItem =
                    ChatMessageModel(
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


}*/
