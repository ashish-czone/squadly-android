package com.czone.squadly.utils

import android.app.Activity
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.*

class LocationUtil(
    private val activity: Activity,
    private val onLocationGetListener: OnLocationGetListener
) {

    private val mFusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(activity)
    }
    private var wayLatitude = 0.0
    private var wayLongitude = 0.0

    private val locationRequest: LocationRequest = LocationRequest.create()
    private var locationCallback: LocationCallback? = null

    init {
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        locationRequest.interval = 20 * 1000
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                if (locationResult == null) {
                    onLocationGetListener.onError("Cannot able to fetch your location due to GPS or Connectivity issue")
                    return
                }
                for (location in locationResult.locations) {
                    if (location != null) {
                        wayLatitude = location.latitude
                        wayLongitude = location.longitude
                        Log.d("locations", "$wayLatitude $wayLongitude")
                        onLocationGetListener.onLocationFetched(wayLatitude, wayLongitude)
                    }
                }
            }
        }
    }

    // listener to fetch last location
    fun assignListenerForCallback() {
        mFusedLocationClient.lastLocation.addOnSuccessListener(activity) { location ->
            if (location != null) {
                wayLatitude = location.latitude
                wayLongitude = location.longitude
                Log.d("locations", "$wayLatitude $wayLongitude")
                onLocationGetListener.onLocationFetched(wayLatitude, wayLongitude)
            }
            else onLocationGetListener.noRequest()
        }
    }

    // if all requests are permitted and location is not updating then request again for location updates
    fun requestForLocationUpdates(){
        mFusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    // remove all callbacks
    fun removeListenerOfCallback(){
        mFusedLocationClient.removeLocationUpdates(locationCallback)
    }

    interface OnLocationGetListener {

        fun onLocationFetched(latitude: Double, longitude: Double)

        fun onError(message:String)

        fun noRequest()
    }
}