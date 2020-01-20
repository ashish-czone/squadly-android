package com.czone.squadly.view_model

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.response_models.CheckInviteCodeResponse
import com.czone.squadly.response_models.FileUploadResponse
import com.czone.squadly.response_models.NormalStatusResponse
import com.czone.squadly.response_models.SeenSquadResponse
import com.czone.squadly.response_models.get_squads_response.GetSquadsResponse
import com.czone.squadly.response_models.user_response.GetUpdatedDetailsResponse
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.utils.*
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MultipartBody
import okhttp3.RequestBody

class BaseViewModel : ViewModel() {

    private val compositeDisposable = CompositeDisposable()
    val modelResponse = MutableLiveData<ResponseModelStatus>()
    private var dialog: Dialog? = null


    fun showProgressDialog(context: AppCompatActivity) {
        if (dialog == null) {
            dialog = Dialog(context)
            dialog?.setContentView(R.layout.dialog_progress)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCancelable(false)
            dialog?.show()
        }
    }

    fun hideProgressDialog() = dialog?.apply {
        dismiss()
        dialog = null
    }

    fun login(loginRequest: MutableMap<String, Any?>) {

        compositeDisposable.add(ApiService.instance.login(loginRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as UserResponseModel
                    )


                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun onBoarding(request: MutableMap<String, Any?>) {
        compositeDisposable.add(ApiService.instance.onBoarding(request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as UserResponseModel
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )

        )
    }

    fun getUpdatedDetails(requestId: MutableMap<String, Any?>) {

        compositeDisposable.add(ApiService.instance.getUpdatedUserDetails(requestId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as GetUpdatedDetailsResponse
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }


    fun getProfileDetails(request: MutableMap<String, Any?>) {
        compositeDisposable.add(ApiService.instance.getProfile(request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as UserResponseModel
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun linkUser(linkUserRequest: MutableMap<String, Any?>) {

        compositeDisposable.add(ApiService.instance.linkUser(linkUserRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as UserResponseModel
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun checkInviteCode(checkInviteCodeRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(ApiService.instance.checkInviteCode(checkInviteCodeRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as CheckInviteCodeResponse
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun editProfile(request: MutableMap<String, Any?>) {

        compositeDisposable.add(
            ApiService.instance.editProfile(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as UserResponseModel
                        )
                    },
                    { error ->
                        modelResponse.value = ResponseModelStatus(
                            error = true,
                            errorMessage = error.message
                        )
                    }
                )
        )
    }

    fun fileUpload(filePart: MultipartBody.Part, bucket: RequestBody, key: RequestBody) {
        compositeDisposable.add(ApiService.upload().fileUpload(filePart, bucket, key)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        data = FileUploadResponse(success = false, error = error.message!!),
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun pauseAccount(pauseAccountRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as UserResponseModel
                        )
                    },
                    { error ->
                        modelResponse.value = ResponseModelStatus(
                            error = true,
                            errorMessage = error.message
                        )
                    })
        )
    }

    fun deleteAccount(deleteAccountRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            ApiService.instance.deleteAccount(deleteAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as NormalStatusResponse
                        )
                    },
                    { error ->
                        modelResponse.value = ResponseModelStatus(
                            error = true,
                            errorMessage = error.message
                        )
                    }
                ))
    }

    fun unlinkPair(unLinkUserRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            ApiService.instance.unLinkUser(unLinkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as NormalStatusResponse
                        )
                    },
                    { error ->
                        modelResponse.value = ResponseModelStatus(
                            error = true,
                            errorMessage = error.message
                        )
                    }
                )
        )
    }

    fun getSquads(request: MutableMap<String, Any?>) {

        compositeDisposable.add(
            ApiService.instance.getSquads(request).subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    modelResponse.value = ResponseModelStatus(
                        success = true,
                        data = result as GetSquadsResponse
                    )
                },
                { error ->
                    modelResponse.value = ResponseModelStatus(
                        error = true,
                        data = GetSquadsResponse(message = error.message, success = false),
                        errorMessage = error.message
                    )
                }
            ))
    }

    fun seenSquad(request: MutableMap<String, Any?>){

        compositeDisposable.add(
            ApiService.instance.seenSquad(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as SeenSquadResponse
                        )
                    },
                    { error ->
                        modelResponse.value = ResponseModelStatus(
                            error = true,
                            data = SeenSquadResponse(success = false,message = error.message!!),
                            errorMessage = error.message
                        )
                    }
                ))
    }

    fun sendFCMTokenToServer(token: String) {
        val user = AppPreferences.getUser() ?: return
        val tokenRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user.userDetails._id,//is this FB userID or application's user ID
            "user_type" to "android",
            "access_token" to token
        )
        compositeDisposable.add(
            ApiService.instance.saveFcmAccessToken(tokenRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result, token) },
                    { error -> showError(error.message!!) }
                ))
    }

    private fun showResult(response: NormalStatusResponse, token: String) {
        Log.i("fcm_response",response.message!!)
        // check success condition here
        if(response.success){
            AppPreferences.saveState(AppConstants.OLD_FIREBASE_TOKEN, token)
            AppPreferences.saveState(AppConstants.FIREBASE_TOKEN, token)
        }

    }

    private fun showError(error: String) {
        Log.e("error", error)
    }

    fun clearDisposables() {
        compositeDisposable.clear()
    }

}