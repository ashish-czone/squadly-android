package me.neargroup.squadly.view_model

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import me.neargroup.squadly.models.ChatMessageModel
import me.neargroup.squadly.models.SquadThreadModel
import me.neargroup.squadly.room_db.AppDatabase
import me.neargroup.squadly.room_db.tables.ChatsModel
import me.neargroup.squadly.room_db.tables.MessageModel
import me.neargroup.squadly.utils.AppConstants.CHATS
import me.neargroup.squadly.utils.AppConstants.CHAT_DATA
import me.neargroup.squadly.utils.AppConstants.DATE
import me.neargroup.squadly.utils.AppConstants.PAUSE_TILL
import me.neargroup.squadly.utils.AppConstants.PAUSED
import me.neargroup.squadly.utils.AppConstants.SQUADS
import me.neargroup.squadly.utils.AppConstants.SQUAD_ID
import me.neargroup.squadly.utils.AppConstants.USER_DATA
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.*
import com.google.gson.Gson
import io.reactivex.Completable
import io.reactivex.CompletableObserver
import io.reactivex.Observable
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject
import kotlin.collections.ArrayList

class FireStoreViewModel(
    private val fireStoreInstance: FirebaseFirestore,
    private val appDatabase: AppDatabase,
    private val firebaseAnalytics: FirebaseAnalytics
) : ViewModel() {

    private val tag = "FIRESTORE_VIEW_MODEL"
    private var isSquadListener: ListenerRegistration? = null
    val isPaused = MutableLiveData<MutableMap<String, Any?>>()
    val isSquad = MutableLiveData<Boolean>()
    private var squadsListener: ListenerRegistration? = null
    //var isPauseListener: ListenerRegistration? = null
    private var chatListener: MutableMap<String, ListenerRegistration> = mutableMapOf()

    fun getCurrentSquads(userId: String) {
        squadsListener?.remove()

        val squadRef = fireStoreInstance.collection(CHAT_DATA)
            .document(SQUADS)
            .collection(userId)
        squadsListener = squadRef.addSnapshotListener { collections, exception ->

            val list = ArrayList<String>()
            if (exception != null) {
                Log.w(tag, "Listen failed.", exception)
                checkForDelete(listOf())
                return@addSnapshotListener
            }
            var disposable: Disposable? = null
            Observable.create<String> { emitter ->
                if (collections != null && !collections.isEmpty) {

                    for (doc in collections) {
                        //Log.d("data: ", doc.data.toString())
                        val docData = doc.toObject(SquadThreadModel::class.java)
                        docData.id = doc.id

                        val dao = appDatabase.getChatsDao()
                        if (dao.getChatCount(docData.match_id!!) == 0) {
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
                        disposable?.dispose()
                    }

                    override fun onSubscribe(d: Disposable) {
                        disposable = d
                    }

                    override fun onNext(matchId: String) {
                        getSquadChats(matchId)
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

    fun getSquadChats(matchId: String/*, lastDate: Long*/) {
        Log.i(tag, "Get Current Squads")

        //Timestamp(Date(lastDate))

        chatListener[matchId]?.remove()
        val chatsDao = appDatabase.getChatsDao()
        val msgRef = fireStoreInstance.collection(CHAT_DATA)
            .document(CHATS)
            .collection(matchId)
            //.whereGreaterThan(DATE, lastDate)
            .orderBy(DATE)


        chatListener[matchId] = msgRef.addSnapshotListener { messages, e ->

            if (e != null) {
                Log.w(tag, "Listen failed.", e)
                return@addSnapshotListener
            }
            var messageDisposable: Disposable? = null
            Observable.create<String> { emitter ->
                val messageDao = appDatabase.getMessagesDao()
                if (messages != null && !messages.isEmpty) {
                    for (msgChange in messages.documentChanges) {
                        val msg = msgChange.document
                        val msgData = msg.toObject(ChatMessageModel::class.java)

                        val timeInMillis = if (msgData.date != null) msgData.date?.seconds!! * 1000 + msgData.date?.nanoseconds!! / 1000000
                        else System.currentTimeMillis()

                        if (msgChange.type == DocumentChange.Type.ADDED) {
                            if (messageDao.getMessageExistOrNot(msg.id) == 0) {
                                val message = MessageModel(
                                    msg.id,
                                    msgData.matchId!!,
                                    msgData.attachmentType,
                                    msgData.sendName,
                                    msgData.senderId,
                                    msgData.body,
                                    timeInMillis,
                                    msgData.msgStatus
                                )
                                messageDao.insert(message)
                                emitter.onNext("new_message_arrived")
                                chatsDao.updateChat(
                                    false,
                                    msgData.sendName!!,
                                    msgData.senderId!!,
                                    timeInMillis,
                                    msgData.body!!,
                                    matchId
                                )
                                emitter.onNext("chat_updated")
                            }
                        } else if (msgChange.type == DocumentChange.Type.MODIFIED) {
                            messageDao.updateMessage(timeInMillis, msg.id)
                        }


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

    fun getPauseStatus(userId: String?) {
        //isPauseListener?.remove()

        val docRef = fireStoreInstance.collection(USER_DATA).document(userId!!)
        docRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w(tag, "Listen failed.", e)
                isPaused.value = mutableMapOf(PAUSED to false)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                isPaused.value =
                    if (snapshot.data?.get(PAUSED) != null
                        && snapshot.data?.get(PAUSED) as Boolean
                        && snapshot.data?.get(PAUSE_TILL) != null
                    )
                        mutableMapOf(PAUSED to true, PAUSE_TILL to snapshot.data?.get(PAUSE_TILL))
                    else
                        mutableMapOf(PAUSED to false)
                Log.d(tag, "Current data: ${snapshot.data}")
            } else {
                Log.d(tag, "Current data: null")
                isPaused.value = mutableMapOf(PAUSED to false)
            }
        }

    }

    fun registerWithFireStore(userId: String) {
        isSquadListener?.remove()
        val docRef = fireStoreInstance.collection(USER_DATA).document(userId)
        isSquadListener = docRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.w(tag, "Listen failed.", e)
                // nothing to do here
                // isSquad.value = true
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                if (snapshot.data?.get(SQUAD_ID) != null) {
                    isSquad.value = snapshot.data?.get(SQUAD_ID).toString().trim() != ""
                    Log.d(tag, "Current data: ${snapshot.data}")
                }
            } else {
                Log.d(tag, "Current data: no data in this user_id")
            }
        }
    }

    fun sendMessages(matchId: String, message: MutableMap<String, Any>) {

        val newMsgDoc =
            fireStoreInstance.collection(CHAT_DATA).document(CHATS).collection(matchId).document()
        val id = newMsgDoc.id
        newMsgDoc.set(message)
        /* newMsgDoc.get().addOnCompleteListener {
             if(it.isSuccessful){
                 val data = it.result?.data
                 (data?.get("date") as Timestamp).nanoseconds
             }
         }
         newMsgDoc.get(Source.CACHE).addOnCompleteListener {

         }*/

        // getting doc id to set key in db
        //var insertDisposable: Disposable? = null
        Log.i("here_i_am", JSONObject(message as Map<String, Any>).toString())
        // making model for message insert
        val messageModel = Gson().fromJson(
            JSONObject(message as Map<String, Any>).toString(),
            MessageModel::class.java
        )

        messageModel.messageId = id
        // setting data of a message to db
        /*Completable.fromAction {
            appDatabase.getMessagesDao().insert(messageModel)
        }.subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onComplete() {
                    insertDisposable?.dispose()
                    Log.i("db_single_message", "set")
                    setChatSeen(matchId)
                }

                override fun onSubscribe(d: Disposable) {
                    insertDisposable = d
                }

                override fun onError(e: Throwable) {
                    Log.i("db_single_message_error", e.message!!)
                }

            })*/

    }

    fun setChatSeen(roomId: String) {
        var updateDisposable: Disposable? = null
        Completable.fromAction {
            appDatabase.getChatsDao().updateIsRead(true, roomId)
        }.subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onComplete() {
                    Log.i("db_is_read", "updated")
                    updateDisposable?.dispose()
                }

                override fun onSubscribe(d: Disposable) {
                    updateDisposable = d
                }

                override fun onError(e: Throwable) {

                }

            })
    }

    fun checkForDelete(chatList: List<String>) {

        var deleteDisposable: Disposable? = null
        Completable.fromAction {
            appDatabase.getChatsDao().deleteChat(chatList)
        }.subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : CompletableObserver {
                override fun onComplete() {
                    Log.i("db_squad_deleted", "success")
                    deleteDisposable?.dispose()
                }

                override fun onSubscribe(d: Disposable) {
                    deleteDisposable = d
                }

                override fun onError(e: Throwable) {
                    Log.i("db_squad_deleted_error", e.message!!)
                }

            })

    }

    fun firebaseAnalytics(keyName: String) {
        firebaseAnalytics.logEvent(keyName, null)
    }

}