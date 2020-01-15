package com.czone.squadly.view_model

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers

class DatabaseViewModel : ViewModel() {


    private val mutableSquadsList = MutableLiveData<List<ChatsModel>>()
    val mutableMessageList = MutableLiveData<List<MessageModel>>()
    val compositeDisposable = CompositeDisposable()
    val mutableSquadData = MutableLiveData<ChatsModel>()


    fun setChatListObservable(): MutableLiveData<List<ChatsModel>> {

        /*compositeDisposable.add(
            AppDatabase.getInstance()?.getChatsDao()?.getChats()?.subscribeOn(Schedulers.computation())
                ?.observeOn(AndroidSchedulers.mainThread())
                ?.subscribe({ squadsList ->
                    mutableSquadsList.postValue(squadsList)
                }, { throwable ->
                    Log.i("db_observer", "some error ${throwable.message}")
                })!!
        )*/
        return mutableSquadsList
    }

    fun setSquadsListObservable(matchId: String): MutableLiveData<List<MessageModel>> {

       /* compositeDisposable.add(
            AppDatabase.getInstance()?.getMessagesDao()?.getMessagesOfSquad(matchId)
                ?.subscribeOn(Schedulers.computation())
                ?.observeOn(AndroidSchedulers.mainThread())
                ?.subscribe({ messagesList ->
                    mutableMessageList.postValue(messagesList)
                }, { throwable ->
                    Log.i("db_observer", "some error ${throwable.message}")
                })!!

        )*/
        return mutableMessageList
    }

    fun getSquad(matchId: String): MutableLiveData<ChatsModel> {

        compositeDisposable.add(
            AppDatabase.getInstance()?.getChatsDao()?.getChat(matchId)
                ?.subscribeOn(Schedulers.computation())
                ?.observeOn(AndroidSchedulers.mainThread())
                ?.subscribe({ chat ->
                    mutableSquadData.value = chat
                }, { throwable ->
                    Log.i("db_observer", "some error ${throwable.message}")
                })!!

        )
        return mutableSquadData
    }

}