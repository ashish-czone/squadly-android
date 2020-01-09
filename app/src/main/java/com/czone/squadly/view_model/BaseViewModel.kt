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
import com.czone.squadly.utils.ResponseStatus
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Part

class BaseViewModel : ViewModel() {

    private val compositeDisposable = CompositeDisposable()
    private val response = MutableLiveData<ResponseStatus>()
    private var dialog: Dialog? = null


    fun login(loginRequest: MutableMap<String, Any?>) {

        compositeDisposable.add(ApiService.instance.login(loginRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->run {
                    Log.d("Login response",result.toString())
                    response.value = ResponseStatus(
                        success = true,
                        data = result)
                }

                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun onBoarding(request: MutableMap<String, Any?>){
        compositeDisposable.add(ApiService.instance.onboarding(request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )

        )
    }

    fun getUpdatedDetails(requestId:MutableMap<String,Any?>){

        compositeDisposable.add(ApiService.instance.getUpdatedUserDetails(requestId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun getResponse() = response

    fun clearDisposables() {
        compositeDisposable.clear()
    }

    fun showProgressDialog(context: AppCompatActivity) {
        if (dialog == null) {
            dialog = Dialog(context)
            dialog?.setContentView(R.layout.dialog_progress)
            dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog?.setCancelable(false)
            dialog?.show()
        }
    }

    fun hideProgressDialog() = dialog?.apply { dismiss() }

    fun getProfileDetails(request: MutableMap<String, Any?>) {
        compositeDisposable.add(ApiService.instance.getProfile(request)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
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
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun checkInviteCode(checkInviteCodeRequest: MutableMap<String, Any?>){
        compositeDisposable.add(ApiService.instance.checkInviteCode(checkInviteCodeRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                    { error ->
                        response.value = ResponseStatus(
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
                        response.value = ResponseStatus(
                            success = true,
                            data = result
                        )
                    },
                    { error ->
                        response.value = ResponseStatus(
                            error = true,
                            errorMessage = error.message
                        )
                    }
                )
        )
    }

    fun fileUpload(@Part filePart: MultipartBody.Part, @Part("bucket") bucket: RequestBody, @Part("key") key: RequestBody){
        compositeDisposable.add(ApiService.upload().fileUpload(filePart, bucket, key)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            )
        )
    }

    fun pauseAccount(pauseAccountRequest: MutableMap<String, Any?>) {
        compositeDisposable.add(ApiService.instance.pauseAccount(pauseAccountRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                })
        )
    }
    
    fun deleteAccount(deleteAccountRequest:MutableMap<String,Any?>){
        compositeDisposable.add(
        ApiService.instance.deleteAccount(deleteAccountRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result ->
                    response.value = ResponseStatus(
                        success = true,
                        data = result
                    )
                },
                { error ->
                    response.value = ResponseStatus(
                        error = true,
                        errorMessage = error.message
                    )
                }
            ))
    }

}