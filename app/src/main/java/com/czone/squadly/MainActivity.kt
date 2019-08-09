package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.widget.Button

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var demoCollectionPagerAdapter: DemoCollectionPagerAdapter

    private lateinit var nextBtn:Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        demoCollectionPagerAdapter = DemoCollectionPagerAdapter(supportFragmentManager)
        viewPager = findViewById(R.id.viewPager)
        viewPager.adapter = demoCollectionPagerAdapter

        nextBtn = findViewById(R.id.next_button)
        nextBtn.setOnClickListener {

            if(viewPager.currentItem == 2){
                startActivity(Intent(this, LoginActivity::class.java))
            }else{
                viewPager.currentItem++
            }

        }


    }


}

// Since this is an object collection, use a FragmentStatePagerAdapter,
// and NOT a FragmentPagerAdapter.
class DemoCollectionPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm) {

    override fun getCount(): Int  = 3

    override fun getItem(i: Int): Fragment {
        var fragment: Fragment;
        if (i == 0) {
            fragment = Intro1Fragment()
        }else if(i ==1) {
            fragment = Intro2Fragment()
        }else if( i ==2) {
            fragment = Intro3Fragment()
        }else{
            fragment = Intro3Fragment()
        }
        return fragment

    }

    override fun getPageTitle(position: Int): CharSequence {
        return "";
    }
}