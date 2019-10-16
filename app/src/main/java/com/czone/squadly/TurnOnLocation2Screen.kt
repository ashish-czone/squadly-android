package com.czone.squadly

import android.Manifest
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
import android.widget.TextView
import com.czone.squadly.api.ApiService
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_invite_code_valid.*

class TurnOnLocation2Screen : AppCompatActivity() {

    private lateinit var turn_on_location2_btn: Button;
    private lateinit var mFusedLocationClient: FusedLocationProviderClient;
    private val locationRequestCode = 1000
    private var wayLatitude = 0.0
    private var wayLongitude = 0.0

    private val locationRequest: LocationRequest = LocationRequest.create()
    private var locationCallback: LocationCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location2_screen)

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
                    }
                }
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
        val geocoder: Geocoder
        val addresses: List<Address>
        geocoder = Geocoder(this, Locale.getDefault())

        addresses = geocoder.getFromLocation(
            latitude,
            longitude,
            1
        ) // Here 1 represent max location result to returned, by documents it recommended 1 to 5

        val address =
            addresses[0].getAddressLine(0) // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
        val city = addresses[0].getLocality()
        val state = addresses[0].getAdminArea()
        val country = addresses[0].getCountryName()
        val postalCode = addresses[0].getPostalCode()
        val user = AppState.create().getUser()
        val codeName = intent.getStringExtra("inviteCodeUser")
        val intent = Intent(this, OnboardingCompleteScreen::class.java)
        intent.putExtra("inviteCodeUser", codeName)
        startActivity(intent);


    }



}

