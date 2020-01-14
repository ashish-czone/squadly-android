package com.czone.squadly.utils

import android.util.Log
import com.czone.squadly.models.ChatMessage
import com.czone.squadly.models.SquadThread
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import com.czone.squadly.utils.AppConstants.chatData
import com.czone.squadly.utils.AppConstants.chats
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.gson.Gson
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.observers.DisposableCompletableObserver
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject

object GlobalListeners {

    private val settings = FirebaseFirestoreSettings.Builder()
        .setPersistenceEnabled(true)
        .build()

    private var db = FirebaseFirestore.getInstance()
    private val TAG = "Global Listeners"
    private var chatListener: MutableMap<String, ListenerRegistration> = mutableMapOf()
    var squadListener: ListenerRegistration? = null

    fun getCurrentSquads(userId: String) {
        db.firestoreSettings = settings
        val squadRef = db.collection(chatData)
            .document(AppConstants.squads)
            .collection(userId)
        squadListener = squadRef.addSnapshotListener { collections, exception ->

            if (exception != null) {
                Log.w(TAG, "Listen failed.", exception)
                return@addSnapshotListener
            }

            Observable.create<String> { emitter ->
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
                                false,
                                sent = docData.create_time
                            )
                            dao.insert(chat)

                        } else {

                        }
                        emitter.onNext(docData.match_id!!)

                    }
                    emitter.onComplete()
                }
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ matchId ->
                    Log.i("db_squad", "squads set")
                    getSquadChats(matchId)
                },
                    { e ->
                        Log.i("db_squad_error", e.message!!)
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


    private fun getSquadChats(matchId: String) {
        chatListener[matchId]?.remove()
        val chatsDao = AppDatabase.getInstance()?.getChatsDao()

        val disposable = chatsDao?.getMaxSentTime(matchId)
            ?.subscribeOn(Schedulers.computation())
            ?.observeOn(AndroidSchedulers.mainThread())
            ?.subscribe({ lastDate ->

                val msgRef = db.collection(chatData)
                    .document(chats)
                    .collection(matchId)
                    .whereGreaterThanOrEqualTo(AppConstants.date, lastDate!!)
                    .orderBy(AppConstants.date, Query.Direction.DESCENDING)

                chatListener[matchId] = msgRef.addSnapshotListener { messages, e ->

                    if (e != null) {
                        Log.w(TAG, "Listen failed.", e)
                        return@addSnapshotListener
                    }

                    Completable.fromAction {
                        val messageDao = AppDatabase.getInstance()?.getMessagesDao()
                        if (messages != null && !messages.isEmpty) {
                            for (msg in messages) {

                                val msgData = msg.toObject(ChatMessage::class.java)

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

                                } else {

                                }
                                val chatModel = chatsDao.getParticularChat(matchId)

                                chatModel.senderName = msgData.sendName
                                chatModel.senderId = msgData.senderId
                                chatModel.sent = msgData.date
                                chatModel.message = msgData.body
                                chatModel.isRead = false
                                chatsDao.update(chatModel)


                            }
                        }
                    }.subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeWith(object : DisposableCompletableObserver() {
                            override fun onComplete() {
                                Log.i("db_messages", "messages set")
                            }

                            override fun onError(e: Throwable) {
                                Log.i("db_messages", e.message!!)
                            }

                        })

                }
            }, { throwable ->
                Log.i("db_observer", "some error ${throwable.message}")
            })


    }

    fun sendMessages(matchId: String, message: MutableMap<String, Any>) {
        db.firestoreSettings = settings
        val newMsgDoc = db.collection(chatData).document(chats).collection(matchId).document()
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
                }

                override fun onError(e: Throwable) {
                    Log.i("db_single_message_error", e.message!!)
                }

            })


        /*.set(chat)
        .addOnSuccessListener {
            //                Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener { e ->
            Log.e("ERROR", e.message!!)
        }*/
    }
}