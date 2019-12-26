package com.czone.squadly.api

import android.content.Intent
import android.util.Log
import com.czone.squadly.MainApplication
import com.czone.squadly.Models.User
import com.czone.squadly.view.activities.unpaired_screen.UnPairedScreen
import com.czone.squadly.utils.AppState
import com.czone.squadly.view.activities.splash_activity_screen.SplashActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.POST
import retrofit2.http.Multipart


interface ApiService {


    @Headers("Content-Type: application/json")
    @POST("login")
    fun login(@Body fbUser:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("get_updated_userdetails")
    fun getUpdatedUserDetails(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>


    @POST("onboarding")
    fun onboarding(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("link_user")
    fun linkUser(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("get_squad")
    fun getSquad(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>


    @POST("getProfile")
    fun getProfile(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("editProfile")
    fun editProfile(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("checkInviteCode")
    fun checkInviteCode(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("pause_account")
    fun pauseAccount(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("delete_account")
    fun deleteAccount(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @GET("app_constants")
    fun appConstants():
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("unLinkUser")
    fun unLinkUser(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("seen_squad")
    fun seenSquad(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("seen_squad")
    fun unseenSquad(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("reportSquad")
    fun reportSquad(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("leaveSquad")
    fun leaveSquad(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Headers("Content-Type: application/json")
    @POST("saveFcmAccessToken")
    fun saveFcmAccessToken(
        @Body user:MutableMap<String, Any?>):
            Observable<JsonObject>

    @Multipart
    @POST("fileUpload")
    fun fileUpload(@Part filePart: MultipartBody.Part, @Part("bucket") bucket:RequestBody, @Part("key") key:RequestBody): Observable<JsonObject>


    fun onPartnerFetched(callback: (User) -> Unit){
        val partner = AppState.create().getPartner()
        if(partner == null){
            val user = AppState.create().getUser()
            val getProfileRequest:MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?.match_user_id
            )

            var disposable =
                ApiService.instance.getProfile(getProfileRequest)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                        { result -> showPartnerResult(result, callback) },
                        { error -> showPartnerError(error.message) }
                    )
        }
    }

    private fun showPartnerResult(json: JsonObject, callback: (User) -> Unit) {
        if (json["success"].asBoolean == true) {
            val partner = Gson().fromJson(json, User::class.java)
            AppState.create().savePartner(partner!!)
            callback(partner)

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());

        }
    }
    private fun showPartnerError(error:String?){
        Log.e("error", error)
    }

    companion object {

        var unpaired: Boolean = false

        val instance by lazy {
            create("http://squadly-test.us-west-2.elasticbeanstalk.com/")
        }

        fun upload(): ApiService{
            return create("https://face.neargroup.me/")
        }



        fun create(baseUrl: String): ApiService {
            val interceptor : HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
                this.level = HttpLoggingInterceptor.Level.BODY
            }

            val client : OkHttpClient = OkHttpClient.Builder().apply {
                this.addInterceptor(interceptor)
                this.addInterceptor {
                    val original = it.request()

                    val builder = original.newBuilder()
                        //.header("User-Agent", "Your-App-Name")
                        .header("Content-Type", "application/json")

                        .method(original.method(), original.body())

                    val user = AppState.create().getUser()
                    if(user != null && user.authentication != null){
                        builder.header("Auth-Token", user.authentication!!.signature)
                            .header("User-Id", user.userDetails._id.toString())

                        Log.e("Auth userID", user.userDetails._id.toString())
                        Log.e("Auth sign", user.authentication!!.signature)
                    }

                    val request = builder.build()

                    var response = it.proceed(request)
                    val code = response.code()
                    if(code == 423 && !unpaired){
                        unpaired = true
                        AppState.create().clearUser()
                        AppState.create().clearPartner()
                        val context = MainApplication.applicationContext()
                        val intent = Intent(context, UnPairedScreen::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                    }
                    response
                }

            }

                .build()


            val retrofit = Retrofit.Builder()
                .addCallAdapterFactory(
                    RxJava2CallAdapterFactory.create())
                .addConverterFactory(
                    GsonConverterFactory.create())
                .baseUrl(baseUrl)
                .client(client)
                .build()



            return retrofit.create(ApiService::class.java)


        }
    }

}

