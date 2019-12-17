package com.czone.squadly

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.core.app.ActivityCompat
import com.czone.squadly.utils.AppState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import android.widget.Toast
import androidx.annotation.NonNull
import java.util.*
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import android.location.Geocoder
import android.location.LocationManager
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_invite_code_valid.*
import java.io.IOException
import java.lang.Exception

class TurnOnLocation2Screen : AppCompatActivity() {

    private lateinit var turn_on_location2_btn: Button;
    private lateinit var mFusedLocationClient: FusedLocationProviderClient;
    private val locationRequestCode = 1000
    private var wayLatitude = 0.0
    private var wayLongitude = 0.0

    private val locationRequest: LocationRequest = LocationRequest.create()
    private var locationCallback: LocationCallback? = null
    var disposable: Disposable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location2_screen)

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)


        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = 20 * 1000
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                if (locationResult == null) {
                    Toast.makeText(applicationContext,"We could not fetch your location at this time, please try later!",Toast.LENGTH_SHORT).show()
                    return
                }
                for (location in locationResult.locations) {
                    if (location != null) {
                        wayLatitude = location.latitude
                        wayLongitude = location.longitude
                        Toast.makeText(applicationContext, String.format(
                            Locale.US,
                            "%s -- %s",
                            wayLatitude,
                            wayLongitude
                        ), Toast.LENGTH_SHORT).show()
                        onLocationResult(wayLatitude, wayLongitude)
                    }
                }
            }
        }


        turn_on_location2_btn = findViewById(R.id.turn_on_location2_btn);


        turn_on_location2_btn.setOnClickListener {
//            startActivity(Intent(this, OnboardingCompleteScreen::class.java));
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
                        Toast.makeText(this, String.format(
                            Locale.US,
                            "%s -- %s",
                            wayLatitude,
                            wayLongitude
                        ), Toast.LENGTH_SHORT).show()
                        onLocationResult(wayLatitude, wayLongitude)
                    }else{
                        checkProviderEnabled()
                    }
                }
            }

        }
    }

    fun checkProviderEnabled(){
        var lm: LocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager;
        var gps_enabled = false;
        var network_enabled = false;

        try {
            gps_enabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch(ex: Exception) {}

        try {
            network_enabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch(ex: Exception) {}

        if(!gps_enabled && !network_enabled) {
            // notify user
            AlertDialog.Builder(this)
                .setMessage("Your GPS is off, Please enable it so that we can fetch your location")
                .setPositiveButton("Enable GPS"){ dialog, which ->


                    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));

                }
                .setNegativeButton("Cancel"){ dialog,which ->
                    Toast.makeText(applicationContext,"We could not access your location!",Toast.LENGTH_SHORT).show()
                }
                .show();
        }else{
            mFusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1000 -> {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mFusedLocationClient.getLastLocation().addOnSuccessListener(this, { location ->
                        if (location != null) {
                            wayLatitude = location.getLatitude()
                            wayLongitude = location.getLongitude()

                            Toast.makeText(this, String.format(
                                Locale.US,
                                "%s -- %s",
                                wayLatitude,
                                wayLongitude
                            ), Toast.LENGTH_SHORT).show()
                            onLocationResult(wayLatitude, wayLongitude)
                        }
                    })
                } else {
                    Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun onLocationResult(latitude: Double, longitude: Double){
        mFusedLocationClient.removeLocationUpdates(locationCallback)
        val geocoder: Geocoder
        var addresses: List<Address> = emptyList()
        geocoder = Geocoder(this, Locale.getDefault())

        var errorMessage = ""

        try {
            addresses = geocoder.getFromLocation(
                latitude,
                longitude,
                // In this sample, we get just a single address.
                1)
        } catch (ioException: IOException) {
            // Catch network or other I/O problems.
            errorMessage = "service_not_available"
            Log.e("TAG", errorMessage, ioException)
        } catch (illegalArgumentException: IllegalArgumentException) {
            // Catch invalid latitude or longitude values.
            errorMessage = "invalid lat long"
            Log.e("TAG", "$errorMessage. Latitude = latitude , " +
                    "Longitude =  longitude", illegalArgumentException)
        }// Here 1 represent max location result to returned, by documents it recommended 1 to 5
        if(addresses.isEmpty()){
            if (errorMessage.isEmpty()) {
                errorMessage = "no address found"
                Log.e("TAG", errorMessage)
            }
            Toast.makeText(applicationContext, errorMessage, Toast.LENGTH_SHORT).show()
        }else{
            val address =
                addresses[0].getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
            val city = addresses[0].getLocality()
            val state = addresses[0].getAdminArea()
            val country = addresses[0].countryCode
            val postalCode = addresses[0].postalCode.toInt()
            val user = AppState.create().getUser()
//        val codeName = intent.getStringExtra("inviteCodeUser")
//        val intent = Intent(this, OnboardingCompleteScreen::class.java)
//        intent.putExtra("inviteCodeUser", codeName)
//        startActivity(intent);
//        val user = AppState.create().getUser()

            val request:MutableMap<String, Any?> = mutableMapOf(
                "_id" to user!!.userDetails._id.toString(),
                //"login_reason" to user.userDetails.login_reason,
                "age" to user.userDetails.age,
                "gender" to user.userDetails.gender,
                "location" to mutableMapOf(
                    "type" to "Point",
                    "coordinates" to mutableListOf<Double>(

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
            onboarding(request)
        }



    }
    private fun onboarding(request: MutableMap<String, Any?>) {

        disposable =
            ApiService.instance.onboarding(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }
    private fun showResult(json: JsonObject){
        if(json["success"].asBoolean == true){
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            val codeName = intent.getStringExtra("inviteCodeUser")
//            startActivity(Intent(this, OnboardingCompleteScreen::class.java));
            val intent = Intent(this, OnboardingCompleteScreen::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)
            startActivity(intent);
            Log.d("info", user.toString())
        }else{
            Toast.makeText(applicationContext, json["error"].toString(), Toast.LENGTH_SHORT)
                .show()
        }

    }

    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }



}

