package com.czone.squadly

import android.content.Intent
import android.location.Location
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.czone.squadly.utils.AppState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class TurnOnLocationScreen : AppCompatActivity() {


    private lateinit var turnOnLocationBtn: Button;
    private lateinit var fusedLocationClient: FusedLocationProviderClient;

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location_screen)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)


        turnOnLocationBtn = findViewById<Button>(R.id.turn_on_location_btn);



        turnOnLocationBtn.setOnClickListener {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location : Location? ->
                    AppState.create(applicationContext).saveState("location", location.toString());
                    startActivity(Intent(this, InviteYourFriendScreen::class.java));
                    // Got last known location. In some rare situations this can be null.
                }
        }

//        turnOnLocationBtn = findViewById(R.id.turn_on_location_btn);
//        turnOnLocationBtn.setOnClickListener {
//            startActivity(Intent(this, InviteYourFriendScreen::class.java));
//        }

    }
}
