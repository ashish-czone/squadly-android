package com.czone.squadly.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.support.v4.app.Fragment
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.widget.Button
import android.widget.LinearLayout
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.EnterInviteCodeScreen
import com.czone.squadly.R

/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : Fragment() {

    private lateinit var edit_your_profile: LinearLayout;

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
    }


}