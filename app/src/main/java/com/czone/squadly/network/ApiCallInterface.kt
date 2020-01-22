package com.czone.squadly.network


import com.czone.squadly.response_models.CheckInviteCodeResponse
import com.czone.squadly.response_models.FileUploadResponse
import com.czone.squadly.response_models.NormalStatusResponse
import com.czone.squadly.response_models.SeenSquadResponse
import com.czone.squadly.response_models.get_squads_response.GetSquadsResponse
import com.czone.squadly.response_models.user_response.GetUpdatedDetailsResponse
import com.czone.squadly.response_models.user_response.UserResponseModel
import io.reactivex.Single
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.POST
import retrofit2.http.Multipart


interface ApiCallInterface {

    @Headers("Content-Type: application/json")
    @POST("login")
    fun login(@Body fbUser: MutableMap<String, Any?>):
            Single<UserResponseModel>

    @Headers("Content-Type: application/json")
    @POST("get_updated_userdetails")
    fun getUpdatedUserDetails(
        @Body user: MutableMap<String, Any?>
    ):
            Single<GetUpdatedDetailsResponse>


    @POST("onboarding")
    fun onBoarding(
        @Body user: MutableMap<String, Any?>
    ):
            Single<UserResponseModel>

    @Headers("Content-Type: application/json")
    @POST("link_user")
    fun linkUser(
        @Body user: MutableMap<String, Any?>
    ):
            Single<UserResponseModel>

    /*// no use till now
    @Headers("Content-Type: application/json")
    @POST("get_squad")
    fun getSquad(
        @Body user: MutableMap<String, Any?>
    ):
            Single<JsonObject>*/

    @Headers("Content-Type: application/json")
    @POST("get_squad")
    fun getSquads(
        @Body user: MutableMap<String, Any?>
    ):
            Single<GetSquadsResponse>


    @POST("getProfile")
    fun getProfile(
        @Body user: MutableMap<String, Any?>
    ):
            Single<UserResponseModel>

    @Headers("Content-Type: application/json")
    @POST("editProfile")
    fun editProfile(
        @Body user: MutableMap<String, Any?>
    ):
            Single<UserResponseModel>

    @Headers("Content-Type: application/json")
    @POST("checkInviteCode")
    fun checkInviteCode(
        @Body user: MutableMap<String, Any?>
    ):
            Single<CheckInviteCodeResponse>

    @Headers("Content-Type: application/json")
    @POST("pause_account")
    fun pauseAccount(
        @Body user: MutableMap<String, Any?>
    ):
            Single<UserResponseModel>

    @Headers("Content-Type: application/json")
    @POST("delete_account")
    fun deleteAccount(
        @Body user: MutableMap<String, Any?>
    ):
            Single<NormalStatusResponse>

    /*@Headers("Content-Type: application/json")
    @GET("app_constants")
    fun appConstants():
            Single<JsonObject>*/

    @Headers("Content-Type: application/json")
    @POST("unLinkUser")
    fun unLinkUser(
        @Body user: MutableMap<String, Any?>
    ):
            Single<NormalStatusResponse>

    @Headers("Content-Type: application/json")
    @POST("seen_squad")
    fun seenSquad(
        @Body user: MutableMap<String, Any?>
    ):
            Single<SeenSquadResponse>

    /*@Headers("Content-Type: application/json")
    @POST("seen_squad")
    fun unseenSquad(
        @Body user:MutableMap<String, Any?>):
            Single<JsonObject>*/

    @Headers("Content-Type: application/json")
    @POST("reportSquad")
    fun reportSquad(
        @Body user: MutableMap<String, Any?>
    ):
            Single<NormalStatusResponse>

    @Headers("Content-Type: application/json")
    @POST("leaveSquad")
    fun leaveSquad(
        @Body user: MutableMap<String, Any?>
    ):
            Single<NormalStatusResponse>

    @Headers("Content-Type: application/json")
    @POST("saveFcmAccessToken")
    fun saveFcmAccessToken(
        @Body user: MutableMap<String, Any?>
    ):
            Single<NormalStatusResponse>

    /*@Multipart
    @POST("fileUpload")
    fun fileUpload(
        @Part filePart: MultipartBody.Part,
        @Part("bucket") bucket: RequestBody,
        @Part("key") key: RequestBody
    ):
            Single<FileUploadResponse>*/


    @Multipart
    @POST("https://face.neargroup.me/fileUpload")
    fun fileUploadByDagger(
        @Part filePart: MultipartBody.Part,
        @Part("bucket") bucket: RequestBody,
        @Part("key") key: RequestBody
    ): Single<FileUploadResponse>


    /*companion object {

        var unpaired: Boolean = false

        val instance by lazy {
            //create("http://squadly-lb-1423946260.us-west-2.elb.amazonaws.com/")
            create("http://squadly-test.us-west-2.elasticbeanstalk.com/")
        }

        fun upload(): ApiCallInterface {
            return create("https://face.neargroup.me/")
        }


        fun create(baseUrl: String): ApiCallInterface {
            val interceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
                this.level = HttpLoggingInterceptor.Level.BODY
            }

            val client: OkHttpClient = OkHttpClient.Builder().apply {
                this.addInterceptor(interceptor)
                this.addInterceptor {
                    val original = it.request()

                    val builder = original.newBuilder()
                        //.header("User-Agent", "Your-App-Name")
                        .header("Content-Type", "application/json")
                        .method(original.method(), original.body())

                    val user = AppPreferences.getUser()
                    if (user?.authentication != null) {
                        builder.header("Auth-Token", user.authentication!!.signature!!)
                            .header("User-Id", user.userDetails._id)
                        Log.e("Auth userID", user.userDetails._id)
                        Log.e("Auth sign", user.authentication!!.signature!!)
                    }

                    val request = builder.build()

                    val response = it.proceed(request)
                    val code = response.code()
                    if (code == 423 && !unpaired) {
                        unpaired = true
                        AppPreferences.clearSharedPreferences()
                        val context = MyApplication.applicationContext()
                        val intent = Intent(context, UnPairedActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                    }
                    response
                }

            }.build()


            val retrofit = Retrofit.Builder()
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(baseUrl)
                .client(client)
                .build()
            return retrofit.create(ApiCallInterface::class.java)


        }
    }*/

}

