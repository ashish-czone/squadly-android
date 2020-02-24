package me.neargroup.squadly.views.activities.account_handling_screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_preferences_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppConstants.LOCATION_REQUEST_CODE
import me.neargroup.squadly.utils.LocationUtil
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity
import java.lang.Exception
import java.util.*
import kotlin.collections.ArrayList

class PreferencesActivity : BaseActivity(), LocationUtil.OnLocationGetListener {

    private var options: ArrayList<String> = ArrayList()

    private var user: UserResponseModel? = null

    /*private lateinit var mFusedLocationClient: FusedLocationProviderClient
    private val locationRequestCode = 1000
    private var wayLatitude = 0.0
    private var wayLongitude = 0.0

    private val locationRequest: LocationRequest = LocationRequest.create()
    private var locationCallback: LocationCallback? = null*/

    private var locationUtil: LocationUtil? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferences_screen)
        user = appPreferences.getUser()
        locationUtil = LocationUtil(this, this)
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

        /* mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)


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
         }*/

        options.add("Double Date (Along with my friend) ")
        options.add("Platonic Friends (Along with my friend) ")
        options.add("Couple Friends (Along with my Spouse/Partner)")
        options.add("Couple Friends with Kids (Along with my Spouse/Partner)")


        var searchingFor: Int?
        if (user != null && user!!.userDetails.isLeader) {
            searchingFor = user!!.userDetails.loginReason!!
            searching_for.text = options[searchingFor - 1]
        } else {
            appPreferences.onPartnerFetched { partner ->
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
                    LOCATION_REQUEST_CODE
                )

            } else {
                // already permission granted
                locationUtil?.assignListenerForCallback()
            }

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
                    locationUtil?.assignListenerForCallback()
                } else {
                    "Permission denied".showToastLong(this)
                }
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

    override fun onResume() {
        super.onResume()
        user = appPreferences.getUser()
        if (user!!.userDetails.isLeader) {
            searching_for.text = options[user!!.userDetails.loginReason!! - 1]
        }

    }

    /* fun onLocationResult(latitude: Double, longitude: Double) {

     }
 */

    private fun showResult(userResponse: UserResponseModel) {
        if (userResponse.success) {
            appPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            userResponse.message?.showToastLong(this)
            fireStoreViewModel.firebaseAnalytics("Location_Success")
        } else if (!userResponse.success) {
            userResponse.message?.showToastLong(this)
            fireStoreViewModel.firebaseAnalytics("Location_Failure")

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }

    override fun onLocationFetched(latitude: Double, longitude: Double) {
        locationUtil?.removeListenerOfCallback()
        val geoCoder = Geocoder(this, Locale.getDefault())
        val addresses: List<Address>

        addresses = geoCoder.getFromLocation(
            latitude,
            longitude,
            1
        ) // Here 1 represent max location result to returned, by documents it recommended 1 to 5

        val address =
            addresses[0].getAddressLine(0)
                ?: "N/A" // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
        val city = addresses[0].locality ?: "N/A"
        val state = addresses[0].adminArea ?: "N/A"
        val country = addresses[0].countryCode ?: "N/A"
        val postalCode = addresses[0].postalCode ?: "0"
        val user = appPreferences.getUser()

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
        apiViewModel.showProgressDialog(this)
        apiViewModel.editProfile(request)
    }

    override fun onError(message: String) {
        message.showToastLong(this)
    }

    override fun noRequest() {
        apiViewModel.hideProgressDialog()
        checkProviderEnabled()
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
                    "We could not access your location!".showToastLong(this@PreferencesActivity)
                }
                .show()
        } else locationUtil?.requestForLocationUpdates()
    }
}
