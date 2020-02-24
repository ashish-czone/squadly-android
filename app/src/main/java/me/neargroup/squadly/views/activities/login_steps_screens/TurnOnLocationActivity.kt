package me.neargroup.squadly.views.activities.login_steps_screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.os.Bundle
import androidx.core.app.ActivityCompat
import android.widget.Toast
import androidx.lifecycle.Observer
import android.location.Geocoder
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import androidx.appcompat.app.AlertDialog
import kotlinx.android.synthetic.main.activity_turn_on_location_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppConstants.LOCATION_REQUEST_CODE
import me.neargroup.squadly.utils.LocationUtil
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity
import java.io.IOException
import java.lang.Exception
import java.util.*

class TurnOnLocationActivity : BaseActivity(), LocationUtil.OnLocationGetListener {

    private var locationUtil: LocationUtil? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location_screen)
        locationUtil = LocationUtil(this, this)
        handlingResponse()

        /*locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = 20 * 1000
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                if (locationResult == null) {
                    "Cannot able to fetch your location due to GPS or Connectivity issue".showToastLong(this@TurnOnLocationActivity)
                    return
                }
                for (location in locationResult.locations) {
                    if (location != null) {
                        wayLatitude = location.latitude
                        wayLongitude = location.longitude
                        onLocationResult(wayLatitude, wayLongitude)
                    }
                }
            }
        }*/

        turn_on_location_btn.setOnClickListener {
            //            startActivity(Intent(this, OnboardingCompleteScreen::class.java))
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // request for permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    LOCATION_REQUEST_CODE
                )

            } else {
                // already permission granted

                // get last location
                apiViewModel.showProgressDialog(this)
                locationUtil?.assignListenerForCallback()
            }

        }
    }

    private fun handlingResponse() {
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun checkProviderEnabled() {
        val lm: LocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var gpsEnabled = false
        var networkEnabled = false

        try {
            gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (ex: Exception) {
        }

        try {
            networkEnabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (ex: Exception) {
        }

        if (!gpsEnabled && !networkEnabled) {
            // notify user
            AlertDialog.Builder(this)
                .setMessage("Your GPS is off, Please enable it so that we can fetch your location")
                .setPositiveButton("Enable GPS") { _, _ ->
                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                }
                .setNegativeButton("Cancel") { _, _ ->
                    "We could not access your location!".showToastLong(this@TurnOnLocationActivity)
                }
                .show()
        } else {
            apiViewModel.showProgressDialog(this)
            locationUtil?.requestForLocationUpdates()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_REQUEST_CODE -> {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    apiViewModel.showProgressDialog(this)
                    locationUtil?.assignListenerForCallback()
                } else {
                    "Permission denied".showToastLong(this)
                }
            }
        }
    }

    /* private fun onLocationResult(latitude: Double, longitude: Double) {

     }*/

    /*private fun onboarding(request: MutableMap<String, Any?>) {

        disposable =
            ApiService.instance.onboarding(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }*/

    private fun showResult(userResponse: UserResponseModel) {
        if (userResponse.success) {
            appPreferences.saveUser(userResponse)
            val codeName = intent.getStringExtra("inviteCodeUser")
//            startActivity(Intent(this, OnboardingCompleteScreen::class.java))
            val intent = Intent(this, InviteYourFriendActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)
            startActivity(intent)
            Log.d("info", userResponse.toString())
        } else {
            Toast.makeText(applicationContext, userResponse.error, Toast.LENGTH_SHORT)
                .show()
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }

    override fun onLocationFetched(latitude: Double, longitude: Double) {
        // remove location updates
        locationUtil?.removeListenerOfCallback()
        var addresses: List<Address> = emptyList()
        val geoCoder = Geocoder(this, Locale.getDefault())

        var errorMessage = ""
        try {
            addresses = geoCoder.getFromLocation(
                latitude,
                longitude,
                // In this sample, we get just a single address.
                1
            )
        } catch (ioException: IOException) {
            // Catch network or other I/O problems.
            errorMessage = "service_not_available"
            Log.e("TAG", errorMessage, ioException)
        } catch (illegalArgumentException: IllegalArgumentException) {
            // Catch invalid latitude or longitude values.
            errorMessage = "invalid lat long"
            Log.e(
                "TAG", "$errorMessage. Latitude = latitude , " +
                        "Longitude =  longitude", illegalArgumentException
            )
        }// Here 1 represent max location result to returned, by documents it recommended 1 to 5
        if (addresses.isEmpty()) {
            if (errorMessage.isEmpty()) {
                errorMessage = "no address found"
                Log.e("TAG", errorMessage)
            }
            errorMessage.showToastLong(this)
        } else {
            val address =
                addresses[0].getAddressLine(0)
                    ?: "N/A" // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            val city = addresses[0].locality ?: "N/A"
            val state = addresses[0].adminArea ?: "N/A"
            val country = addresses[0].countryCode ?: "N/A"
            val postalCode = addresses[0].postalCode ?: "0"
            val user = appPreferences.getUser()

//        val codeName = intent.getStringExtra("inviteCodeUser")
//        val intent = Intent(this, OnboardingCompleteScreen::class.java)
//        intent.putExtra("inviteCodeUser", codeName)
//        startActivity(intent)
//        val user = appPreferences.getUser()

            apiViewModel.showProgressDialog(this)
            val request: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user!!.userDetails._id,
                "login_reason" to user.userDetails.loginReason,
                "age" to user.userDetails.age,
                "gender" to user.userDetails.gender,
                "location" to mutableMapOf(
                    "type" to "Point",
                    "coordinates" to mutableListOf(
                        longitude,
                        latitude
                    )
                ),
                "address" to address,
                "city" to city,
                "state" to state,
                "country" to country,
                "areaCode" to postalCode.toInt()
            )
            apiViewModel.onBoarding(request)
        }
    }

    override fun onError(message: String) {
        apiViewModel.hideProgressDialog()
        message.showToastLong(this)
    }

    override fun noRequest() {
        apiViewModel.hideProgressDialog()
        checkProviderEnabled()
    }


}

