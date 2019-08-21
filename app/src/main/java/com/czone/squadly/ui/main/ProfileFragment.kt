package com.czone.squadly.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.support.v4.app.Fragment
import android.content.Intent
import android.widget.LinearLayout
import com.czone.squadly.*

/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : Fragment() {

    private lateinit var edit_your_profile: LinearLayout;
    private lateinit var preferences: LinearLayout;
    private lateinit var settings: LinearLayout;
    private lateinit var help_centre: LinearLayout;
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_profile, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        edit_your_profile = view.findViewById(R.id.edit_your_profile);
        edit_your_profile.setOnClickListener {
            startActivity(Intent(activity, EditYourProfileScreen::class.java));
        }

        preferences = view.findViewById(R.id.preferences);
        preferences.setOnClickListener {
            startActivity(Intent(activity, PreferencesScreen::class.java));
        }

        settings = view.findViewById(R.id.settings);
        settings.setOnClickListener {
            startActivity(Intent(activity, SettingsScreen::class.java));
        }

        help_centre = view.findViewById(R.id.help_centre);
        help_centre.setOnClickListener {
            startActivity(Intent(activity, HelpCentreScreen::class.java));
        }

        partner_account = view.findViewById(R.id.partner_account);
        partner_account.setOnClickListener {
            startActivity(Intent(activity, ViewProfileOfPartnerScreen::class.java));
        }

        self_account = view.findViewById(R.id.self_account);
        self_account.setOnClickListener {
            startActivity(Intent(activity, ViewProfileOfPartnerScreen::class.java));
        }
    }


}