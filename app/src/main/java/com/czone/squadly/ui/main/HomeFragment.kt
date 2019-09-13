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
import android.graphics.Color
import android.widget.Button
import android.widget.LinearLayout
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.R
import kotlinx.android.synthetic.main.fragment_home.*

/**
 * A placeholder fragment containing a simple view.
 */
class HomeFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val blockMale:LinearLayout = view.findViewById(R.id.block_male);
        val blockFemale:LinearLayout = view.findViewById(R.id.block_female);
        val workProfile: TextView = view.findViewById(R.id.work_profile)

        blockMale.setOnClickListener {
            val txt1 = blockMale.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#333333"));
            val txt2 = blockMale.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#333333"));
            val txt3 = blockFemale.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#C8CDD2"))
            val txt4 = blockFemale.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#C8CDD2"))
            workProfile.setText("Product Designer")
        }
        blockFemale.setOnClickListener {
            val txt1 = blockMale.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#C8CDD2"));
            val txt2 = blockMale.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#C8CDD2"));
            val txt3 = blockFemale.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#333333"))
            val txt4 = blockFemale.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#333333"))
            workProfile.setText("Interior Designer")
        }

        val reportButton:LinearLayout = view.findViewById(R.id.reportButton)
        reportButton.setOnClickListener {
            ReportDialogFragment().show(fragmentManager, "Title")
        }

    }
}