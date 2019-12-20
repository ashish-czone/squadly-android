package com.czone.squadly.view.fragments.home_host_fragment


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.czone.squadly.R
import com.czone.squadly.view.fragments.home_fragment.HomeFragment
import kotlinx.android.synthetic.main.fragment_home_host.*


/**
 * A simple [Fragment] subclass.
 */
class HomeHostFragment : Fragment() {

    private val fragment: Fragment? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_home_host, container, false)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        HomeFragment.likeBtn = likeBtn
        HomeFragment.unlikeBtn = unlikeBtn
        if (fragment == null) {
            replaceFragment(HomeFragment());
        }
    }


    public fun replaceFragment(fragment: Fragment){
        val transaction = childFragmentManager?.beginTransaction()

        //val fragment = HomeFragment()
        transaction?.setCustomAnimations(R.anim.slide_in_bottom, R.anim.slide_out_top)

        transaction?.replace(R.id.hosted_fragment, fragment)
        //transaction?.addToBackStack(null)
        transaction?.commit()


    }
}
