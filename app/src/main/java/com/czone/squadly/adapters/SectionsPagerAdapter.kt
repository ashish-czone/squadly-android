package com.czone.squadly.adapters

import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.czone.squadly.views.fragments.ChatFragment
import com.czone.squadly.views.fragments.home_fragment.HomeFragment
import com.czone.squadly.views.fragments.home_fragment.HomeTryFragment
import com.czone.squadly.views.fragments.ProfileFragment

class SectionsPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        // getItem is called to instantiate the fragment for the given page.
        // Return a PlaceholderFragment (defined as a static inner class below).
        return when (position) {
            0 -> ProfileFragment()
            1 -> HomeTryFragment()
            2 -> ChatFragment()
            else -> HomeFragment()
        }
    }

    override fun getPageTitle(position: Int): CharSequence? {
        //return context.resources.getString(TAB_TITLES[position])
        return null
    }

    override fun getCount(): Int {
        return 3
    }


}