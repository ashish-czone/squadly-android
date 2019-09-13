package com.czone.squadly

import android.os.Bundle
import android.support.design.widget.FloatingActionButton
import android.support.design.widget.Snackbar
import android.support.design.widget.TabLayout
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem
import com.czone.squadly.ui.main.SectionsPagerAdapter
import android.graphics.PorterDuff
import android.graphics.Color.parseColor



class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        val sectionsPagerAdapter = SectionsPagerAdapter(this, supportFragmentManager)
        val viewPager: ViewPager = findViewById(R.id.view_pager)
        viewPager.adapter = sectionsPagerAdapter
        viewPager.currentItem = 1
        val tabs: TabLayout = findViewById(R.id.tabs)
        tabs.setupWithViewPager(viewPager)
        tabs.getTabAt(0)?.setIcon(R.drawable.de_profile_tab_icon);
        tabs.getTabAt(1)?.setIcon(R.drawable.home_tab_icon);
        tabs.getTabAt(2)?.setIcon(R.drawable.de_chat_tab_icon);

        tabs.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewPager.currentItem = tab.position
                if(tab.position == 0){
                    tab.setIcon(R.drawable.profile_tab_icon)
                }else if(tab.position == 1){
                    tab.setIcon(R.drawable.home_tab_icon)
                }else if(tab.position == 2){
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