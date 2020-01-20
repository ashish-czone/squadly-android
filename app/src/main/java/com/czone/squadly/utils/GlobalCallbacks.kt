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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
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

    fun getCurrentSquads(userId: String) {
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
            /*.subscribeWith(object : DisposableCompletableObserver() {
                override fun onComplete() {
                    Log.i("db_squad", "squads set")
                }

                override fun onError(e: Throwable) {
                    Log.i("db_squad_error", e.message!!)
                }

            })*/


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

                        /*chatModel.senderName = msgData.sendName
                        chatModel.senderId = msgData.senderId
                        chatModel.sent = msgData.date
                        chatModel.message = msgData.body
                        chatModel.isRead = false
                        chatsDao.update(chatModel)*/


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

    }

}