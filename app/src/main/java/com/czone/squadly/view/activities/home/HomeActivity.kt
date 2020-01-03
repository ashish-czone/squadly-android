package com.czone.squadly.view.activities.home

import android.graphics.Color
import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import com.czone.squadly.Adapters.SectionsPagerAdapter
import android.view.ViewGroup
import android.graphics.Point
import com.czone.squadly.R
import com.czone.squadly.utils.AppConstants.firebaseToken
import com.czone.squadly.utils.AppConstants.oldFirebaseToken
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.Utils
import kotlinx.android.synthetic.main.activity_home.*


class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        if(AppPreferences.getState(firebaseToken)!=AppPreferences.getState(oldFirebaseToken))
            Utils.sendFCMTokenToServer(AppPreferences.getState(firebaseToken)!!)
        val sectionsPagerAdapter =
            SectionsPagerAdapter(
                this,
                supportFragmentManager
            )
        val viewPager: ViewPager = findViewById(R.id.view_pager)
        viewPager.adapter = sectionsPagerAdapter
        viewPager.currentItem = 1
        val tabs: TabLayout = findViewById(R.id.tabs)
        tabs.setupWithViewPager(viewPager)
        tabs.getTabAt(0)?.setIcon(R.drawable.de_profile_tab_icon);
        tabs.getTabAt(1)?.setIcon(R.drawable.home_tab_icon);
        tabs.getTabAt(2)?.setIcon(R.drawable.de_chat_tab_icon);


        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        val width = size.x


        val tab1 = (tabs.getChildAt(0) as ViewGroup).getChildAt(0)
        val p1 = tab1.layoutParams as ViewGroup.MarginLayoutParams
        p1.setMargins((width*0.1).toInt(), 0, (width*0.05).toInt(), 0)
        tab1.requestLayout()

        val tab2 = (tabs.getChildAt(0) as ViewGroup).getChildAt(1)
        val p2 = tab2.layoutParams as ViewGroup.MarginLayoutParams
        p2.setMargins((width*0.05).toInt(), 0, (width*0.05).toInt(), 0)
        tab2.requestLayout()

        val tab3 = (tabs.getChildAt(0) as ViewGroup).getChildAt(2)
        val p3 = tab3.layoutParams as ViewGroup.MarginLayoutParams
        p3.setMargins((width*0.05).toInt(), 0, (width*0.1).toInt(), 0)
        tab3.requestLayout()

        tabs.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewPager.currentItem = tab.position
                if(tab.position == 0){
                    home_activity_bg.setBackgroundColor(Color.parseColor("#E5E5E5"))
                    tab.setIcon(R.drawable.profile_tab_icon)
                }else if(tab.position == 1){
                    home_activity_bg.setBackgroundColor(Color.parseColor("#E5E5E5"))
                    tab.setIcon(R.drawable.home_tab_icon)
                }else if(tab.position == 2){
                    home_activity_bg.setBackgroundColor(Color.parseColor("#ffffff"))
                    tab.setIcon(R.drawable.chat_tab_icon)
                }

            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                if(tab.position == 0){
                    tab.setIcon(R.drawable.de_profile_tab_icon)
                }else if(tab.position == 1){
                    tab.setIcon(R.drawable.de_home_tab_icon)
                }else if(tab.position == 2){
                    tab.setIcon(R.drawable.de_chat_tab_icon)
                }
            }

            override fun onTabReselected(tab: TabLayout.Tab) {

            }

        })

    }
}