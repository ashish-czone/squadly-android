package com.czone.squadly.view.activities.main_activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import android.widget.Button
import com.czone.squadly.view.fragments.intro1_fragment.Intro1Fragment
import com.czone.squadly.view.fragments.intro2_fragment.Intro2Fragment
import com.czone.squadly.view.fragments.intro3_fragment.Intro3Fragment
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.view.activities.login_activity.LoginActivity
import com.czone.squadly.utils.AppState


class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager
    private lateinit var demoCollectionPagerAdapter: DemoCollectionPagerAdapter

    private lateinit var nextBtn:Button

    private  var via:String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        via = intent.getStringExtra("via")

        val user: User? = AppState.create().getUser()

            setContentView(R.layout.activity_main)



            demoCollectionPagerAdapter =
                DemoCollectionPagerAdapter(
                    supportFragmentManager
                )
            viewPager = findViewById(R.id.viewPager)
            viewPager.adapter = demoCollectionPagerAdapter

            nextBtn = findViewById(R.id.next_button)
            nextBtn.setOnClickListener {

                if(viewPager.currentItem == 2){
                    if(via == "helpScreen"){
                        //startActivity(Intent(this, HelpCentreScreen::class.java))
                        finish()
                    }else{
                        startActivity(Intent(this, LoginActivity::class.java))
                    }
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