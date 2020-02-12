package me.neargroup.squadly.models

import android.view.View.*
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import me.neargroup.squadly.response_models.get_squads_response.UserData
import me.neargroup.squadly.utils.capFirst

class SquadUsersModel(@Bindable var user1: UserData, @Bindable var user2: UserData, @Bindable var currentUser: UserData) :
    BaseObservable() {


    fun getCollegeVisibility() =
        if (currentUser.userDetails?.college?.college_name == null || currentUser.userDetails?.college?.college_name == "")
            GONE else VISIBLE

    fun getWorkVisibility() =
        if (currentUser.userDetails?.work?.job_profile == null || currentUser.userDetails?.work?.job_profile == "")
            GONE else VISIBLE

    fun getAboutVisibility() =
        if (currentUser.userDetails?.about_me == null || currentUser.userDetails?.about_me?.trim() == "")
            GONE else VISIBLE

    fun getUser1Gender() = user1.userDetails?.gender?.capFirst()

    fun getUser2Gender() = user2.userDetails?.gender?.capFirst()

    fun getDotsUser1() =
        if (user1.userDetails?.images?.size!! > 1 )
            VISIBLE else GONE

    fun getDotsUser2() =
        if (user2.userDetails?.images?.size!! > 1 )
            VISIBLE else GONE
}