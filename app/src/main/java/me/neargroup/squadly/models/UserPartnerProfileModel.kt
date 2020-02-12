package me.neargroup.squadly.models

import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import me.neargroup.squadly.response_models.user_response.UserResponseModel

class UserPartnerProfileModel(@Bindable var userPartner: UserResponseModel) : BaseObservable() {

    fun getCollegeVisibility() =
        if (userPartner.userDetails.college?.collegeName == null || userPartner.userDetails.college?.collegeName?.trim() == "")
            View.GONE else View.VISIBLE

    fun getWorkVisibility() =
        if (userPartner.userDetails.work?.jobProfile == null || userPartner.userDetails.work?.jobProfile?.trim() == "")
            View.GONE else View.VISIBLE

    fun getAboutVisibility() =
        if (userPartner.userDetails.aboutMe == null || userPartner.userDetails.aboutMe?.trim() == "")
            View.GONE else View.VISIBLE

}