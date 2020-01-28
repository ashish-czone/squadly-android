package com.czone.squadly.views.activities.starting_screens

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager.*
import android.graphics.Color
import android.graphics.Point
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import com.czone.squadly.R
import com.czone.squadly.adapters.SectionsPagerAdapter
import com.czone.squadly.response_models.AppConstantResponse
import com.czone.squadly.utils.AppConstants.FIREBASE_TOKEN
import com.czone.squadly.utils.AppConstants.IS_MATCH_ID
import com.czone.squadly.utils.AppConstants.NO_MATCH_ID
import com.czone.squadly.utils.AppConstants.OLD_FIREBASE_TOKEN
import com.czone.squadly.utils.setColorFilter
import com.czone.squadly.views.activities.BaseActivity
import com.google.android.material.tabs.TabLayout
import kotlinx.android.synthetic.main.activity_home.*


@Suppress("DEPRECATION")
class HomeActivity : BaseActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        handlingFireStoreUpdate(this@HomeActivity)
        setContentView(R.layout.activity_home)
        if (appPreferences.getState(FIREBASE_TOKEN) != appPreferences.getState(OLD_FIREBASE_TOKEN))
            apiViewModel?.sendFCMTokenToServer(appPreferences.getState(FIREBASE_TOKEN)!!)

        apiViewModel.appConstants()
        apiViewModel.modelResponse.observe(this, Observer { response ->

            if (response.success) {
                val appConstants = response.data as AppConstantResponse
                if (appConstants.forceUpdate!! || appConstants.softUpdate!!) {
                    try {
                        val pInfo: PackageInfo = packageManager.getPackageInfo(packageName, 0)
                        val versionCode =
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode
                            else pInfo.versionCode.toLong()

                        if (appConstants.androidVersionCode > versionCode) {
                            showUpdateDialog(appConstants.forceUpdate!!)
                        }

                    } catch (e: NameNotFoundException) {
                        e.printStackTrace()
                    }
                }
            }

        })


        val sectionsPagerAdapter =
            SectionsPagerAdapter(
                supportFragmentManager
            )
        view_pager.adapter = sectionsPagerAdapter
        view_pager.offscreenPageLimit = 2
        tabs_home.setupWithViewPager(view_pager)
        tabs_home.getTabAt(0)?.setIcon(R.drawable.profile_selector)
        tabs_home.getTabAt(1)?.setIcon(R.drawable.discover_selector)
        tabs_home.getTabAt(2)?.setIcon(R.drawable.squads_selector)

        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        val width = size.x
        val selectedIndex = 1

        val tabIconColor = ContextCompat.getColor(this@HomeActivity, R.color.light_shade)
        val tabSelectedColor = ContextCompat.getColor(this@HomeActivity, R.color.colorAccent)

        for (i in 0..2) {
            val tab = (tabs_home.getChildAt(0) as ViewGroup).getChildAt(i)
            val p = tab.layoutParams as ViewGroup.MarginLayoutParams
            p.setMargins((width * 0.1).toInt(), 0, (width * 0.05).toInt(), 0)
            tab.requestLayout()
            if (i == selectedIndex) tabs_home.getTabAt(i)?.icon?.setColorFilter(tabSelectedColor)
            else tabs_home.getTabAt(i)?.icon?.setColorFilter(tabIconColor)
        }


        view_pager.currentItem = selectedIndex

        tabs_home.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                tab.icon?.setColorFilter(tabSelectedColor)
                when (tab.position) {
                    0 -> fireStoreViewModel?.firebaseAnalytics("Switch_To_Profile")
                    1 -> fireStoreViewModel?.firebaseAnalytics("Switch_To_Home")
                    2 -> fireStoreViewModel?.firebaseAnalytics("Switch_To_Chat")
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
                tab.icon?.setColorFilter(tabIconColor)
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
            }

        })


        /*val tab1 = (tabs_home.getChildAt(0) as ViewGroup).getChildAt(0)
        val p1 = tab1.layoutParams as ViewGroup.MarginLayoutParams
        p1.setMargins((width*0.1).toInt(), 0, (width*0.05).toInt(), 0)
        tab1.requestLayout()

        val tab2 = (tabs_home.getChildAt(0) as ViewGroup).getChildAt(1)
        val p2 = tab2.layoutParams as ViewGroup.MarginLayoutParams
        p2.setMargins((width*0.05).toInt(), 0, (width*0.05).toInt(), 0)
        tab2.requestLayout()

        val tab3 = (tabs_home.getChildAt(0) as ViewGroup).getChildAt(2)
        val p3 = tab3.layoutParams as ViewGroup.MarginLayoutParams
        p3.setMargins((width*0.05).toInt(), 0, (width*0.1).toInt(), 0)
        tab3.requestLayout()

        tabs_home.addOnTabSelectedListener(object :
            TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                view_pager.currentItem = tab.position
                if(tab.position == 0){
                    home_activity_bg.setBackgroundColor(Color.parseColor("#F0F2F4"))
                    tab.setIcon(R.drawable.profile_tab_icon)
                }else if(tab.position == 1){
                    home_activity_bg.setBackgroundColor(Color.parseColor("#F0F2F4"))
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

        })*/

    }

    private fun showUpdateDialog(isForceUpdate: Boolean = false) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_update_app)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.findViewById<Button>(R.id.update_btn).setOnClickListener {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$packageName")
                    )
                )
            } catch (e: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    )
                )
            }
        }

        dialog.findViewById<Button>(R.id.cancel_btn).setOnClickListener {
            dialog.dismiss()
        }

        if (isForceUpdate) dialog.findViewById<Button>(R.id.cancel_btn).visibility = View.GONE

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        if (appPreferences.getUser() != null) {
            fireStoreViewModel?.getCurrentSquads(appPreferences.getUser()?.userDetails?._id!!)
            fireStoreViewModel?.registerWithFireStore(appPreferences.getUser()?.userDetails?._id!!)
        }
        if (appPreferences.getState(IS_MATCH_ID) != NO_MATCH_ID) {
            view_pager.currentItem = 2
        }
    }

    override fun onStop() {
        super.onStop()
        fireStoreViewModel?.isSquadListener?.remove()
        fireStoreViewModel?.squadsListener?.remove()
    }


}