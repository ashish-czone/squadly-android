package com.czone.squadly.view.activities.preferences_screen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Observer
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.BaseActivity
import com.czone.squadly.view.activities.show_me_screen.ShowMeActivity
import com.google.android.gms.location.*
import kotlinx.android.synthetic.main.activity_preferences_screen.*
import java.util.*
import kotlin.collections.ArrayList

class PreferencesActivity : BaseActivity() {

    private var options: ArrayList<String> = ArrayList()

    var user: UserResponseModel? = null
    private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private val locationRequestCode = 1000
    private var wayLatitude = 0.0
    private var wayLongitude = 0.0

    private val locationRequest: LocationRequest = LocationRequest.create()
    private var locationCallback: LocationCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferences_screen)
        user = AppPreferences.getUser()
        handlingResponse()
        my_location_text.text =
            ("Current Location (${user!!.userDetails.city}, ${user!!.userDetails.country})")
        searching_for.text = ("(${user!!.userDetails.loginReason}")

        show_me.setOnClickListener {
            startActivity(Intent(this, ShowMeActivity::class.java))
        }

        toolbar_preferences.setNavigationOnClickListener {
            onBackPressed()
        }

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)


        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = 20 * 1000
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                if (locationResult == null) {
                    return
                }
                for (location in locationResult.locations) {
                    if (location != null) {
                        wayLatitude = location.latitude
                        wayLongitude = location.longitude
                        Toast.makeText(
                            applicationContext, String.format(
                                Locale.US,
                                "%s -- %s",
                                wayLatitude,
                                wayLongitude
                            ), Toast.LENGTH_SHORT
                        ).show()
                        onLocationResult(wayLatitude, wayLongitude)
                    }
                }
            }
        }

        options.add("Double Date (Along with my friend) ")
        options.add("Platonic Friends (Along with my friend) ")
        options.add("Couple Friends (Along with my Spouse/Partner)")
        options.add("Couple Friends with Kids (Along with my Spouse/Partner)")


        var searchingFor: Int?
        if (user != null && user!!.userDetails.isLeader) {
            searchingFor = user!!.userDetails.loginReason!!
            searching_for.text = options[searchingFor - 1]
        } else {
            AppPreferences.onPartnerFetched { partner ->
                searchingFor = partner.userDetails.loginReason!!
                searching_for.text = options[searchingFor!! - 1]
            }

        }


        location_selector.setOnClickListener {
            // check permission
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // reuqest for permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ),
                    locationRequestCode
                )

            } else {
                // already permission granted
                mFusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
                    if (location != null) {
                        wayLatitude = location.latitude
                        wayLongitude = location.longitude
                        Toast.makeText(
                            this, String.format(
                                Locale.US,
                                "%s -- %s",
                                wayLatitude,
                                wayLongitude
                            ), Toast.LENGTH_SHORT
                        ).show()
                        onLocationResult(wayLatitude, wayLongitude)
                    }
                }
            }

        }
    }

    private fun handlingResponse() {
        baseViewModel?.modelResponse?.observe(this, Observer { response ->
            baseViewModel?.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    override fun onResume() {
        super.onResume()
        user = AppPreferences.getUser()
        if (user!!.userDetails.isLeader) {
            searching_for.text = options[user!!.userDetails.loginReason!! - 1]
        }

    }

    override fun onBackPressed() {
        finish()
    }

    fun onLocationResult(latitude: Double, longitude: Double) {
        mFusedLocationClient.removeLocationUpdates(locationCallback)
        val geoCoder = Geocoder(this, Locale.getDefault())
        val addresses: List<Address>

        addresses = geoCoder.getFromLocation(
            latitude,
            longitude,
            1
        ) // Here 1 represent max location result to returned, by documents it recommended 1 to 5

        val address =
            addresses[0].getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
        val city = addresses[0].locality
        val state = addresses[0].adminArea
        val country = addresses[0].countryCode
        val postalCode = addresses[0].postalCode.toInt()
        val user = AppPreferences.getUser()

        val request: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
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
            "areaCode" to postalCode
        )
        my_location_text.text = ("Current Location (${city}, ${country})")
        baseViewModel?.showProgressDialog(this)
        baseViewModel?.editProfile(request)
    }




    private fun showResult(userResponse: UserResponseModel) {
        if (userResponse.success) {
            AppPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            userResponse.message?.showToastLong(this)
        } else if (!userResponse.success) {
            userResponse.message?.showToastLong(this)
        }
    }

    private fun showError(error: String?) {
        Log.e("error", error!!)
        error.showToastLong(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }
}
