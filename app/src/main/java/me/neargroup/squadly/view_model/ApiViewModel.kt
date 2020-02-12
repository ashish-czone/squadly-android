package me.neargroup.squadly.view_model

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.bumptech.glide.Glide
import me.neargroup.squadly.R
import me.neargroup.squadly.network.ApiCallInterface
import me.neargroup.squadly.response_models.get_squads_response.GetSquadsResponse
import me.neargroup.squadly.response_models.user_response.GetUpdatedDetailsResponse
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.utils.AppConstants
import me.neargroup.squadly.utils.Preferences
import me.neargroup.squadly.utils.ResponseModelStatus
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import me.neargroup.squadly.response_models.*
import okhttp3.MultipartBody
import okhttp3.RequestBody

class ApiViewModel(
    private val apiCallInterface: ApiCallInterface,
    private val appPreferences: Preferences
) : ViewModel() {

    private val compositeDisposable = CompositeDisposable()
    val modelResponse = MutableLiveData<ResponseModelStatus>()
    private var dialog: Dialog? = null


    fun showProgressDialog(context: AppCompatActivity) {
        if (dialog == null) {
            dialog = Dialog(context)
            dialog?.setContentView(R.layout.dialog_progress)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val loadingView = dialog?.findViewById<ImageView>(R.id.loading_gif)
            Glide.with(context).asGif().load(R.drawable.loading_gif).into(loadingView!!)
            dialog?.setCancelable(false)
            dialog?.show()
        }
    }

    fun hideProgressDialog() = dialog?.apply {
        dismiss()
        dialog = null
    }

    fun appConstants() {
        compositeDisposable.add(
            apiCallInterface.appConstants().subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread()).subscribe(
                    { result ->
                        modelResponse.value = ResponseModelStatus(
                            success = true,
                            data = result as AppConstantResponse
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

    fun login(loginRequest: MutableMap<String, Any?>) {

        compositeDisposable.add(
            apiCallInterface.login(loginRequest)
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
        compositeDisposable.add(apiCallInterface.checkInviteCode(checkInviteCodeRequest)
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

    fun linkUser(linkUserRequest: MutableMap<String, Any?>) {

        compositeDisposable.add(apiCallInterface.linkUser(linkUserRequest)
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

    fun sendNotificationToUsers(request: MutableMap<String, Any?>) {

        compositeDisposable.add(apiCallInterface.sendAppNotification(request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result -> showLog(result.message!!) },
                { error -> showLog(error.message!!) }
            ))
    }

    private fun showLog(message: String) = Log.d("notification send", message)

    fun fileUpload(filePart: MultipartBody.Part, bucket: RequestBody, key: RequestBody) {
        compositeDisposable.add(apiCallInterface.fileUploadByDagger(filePart, bucket, key)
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


    fun editProfile(request: MutableMap<String, Any?>) {

        compositeDisposable.add(
            apiCallInterface.editProfile(request)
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

        compositeDisposable.add(apiCallInterface.getUpdatedUserDetails(requestId)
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
        compositeDisposable.add(apiCallInterface.getProfile(request)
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

    fun pauseAccount(pauseAccountRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            apiCallInterface.pauseAccount(pauseAccountRequest)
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
            apiCallInterface.deleteAccount(deleteAccountRequest)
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
            apiCallInterface.unLinkUser(unLinkUserRequest)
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

    fun onBoarding(request: MutableMap<String, Any?>) {
        compositeDisposable.add(apiCallInterface.onBoarding(request)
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


    fun getSquads(request: MutableMap<String, Any?>) {

        compositeDisposable.add(
            apiCallInterface.getSquads(request).subscribeOn(Schedulers.io())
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

    fun seenSquad(request: MutableMap<String, Any?>) {

        compositeDisposable.add(
            apiCallInterface.seenSquad(request)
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
                            data = SeenSquadResponse(success = false, message = error.message!!),
                            errorMessage = error.message
                        )
                    }
                ))
    }

    fun leaveSquad(leaveSquadRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            apiCallInterface.leaveSquad(leaveSquadRequest)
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

    fun reportSquad(reportSquadRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(
            apiCallInterface.reportSquad(reportSquadRequest)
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

    fun sendFCMTokenToServer(token: String) {
        val user = appPreferences.getUser() ?: return
        val tokenRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user.userDetails._id,//is this FB userID or application's user ID
            "user_type" to "android",
            "access_token" to token
        )
        compositeDisposable.add(
            apiCallInterface.saveFcmAccessToken(tokenRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result, token) },
                    { error -> showError(error.message!!) }
                ))
    }

    private fun showResult(response: NormalStatusResponse, token: String) {
        Log.i("fcm_response", response.message!!)
        // check success condition here
        if (response.success) {
            appPreferences.saveState(AppConstants.OLD_FIREBASE_TOKEN, token)
            appPreferences.saveState(AppConstants.FIREBASE_TOKEN, token)
        }

    }

    private fun showError(error: String) {
        Log.e("error", error)
    }


    fun clearDisposables() {
        compositeDisposable.clear()
    }

}