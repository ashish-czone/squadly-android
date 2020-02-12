package me.neargroup.squadly.views.activities.starting_screens

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import kotlinx.android.synthetic.main.activity_main.*
import me.neargroup.squadly.R
import me.neargroup.squadly.views.fragments.IntroFragment
import me.neargroup.squadly.views.activities.login_steps_screens.LoginActivity


class MainActivity : AppCompatActivity() {

    private lateinit var demoCollectionPagerAdapter: DemoCollectionPagerAdapter

    private var via: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        via = intent.getStringExtra("via")

        //val user: User? = AppState.create().getUser()

        demoCollectionPagerAdapter =
            DemoCollectionPagerAdapter(
                supportFragmentManager
            )

            viewPager.adapter = demoCollectionPagerAdapter

            next_button.setOnClickListener {

                if (viewPager.currentItem == 2) {
                    if (via == "helpScreen") {
                        //startActivity(Intent(this, HelpCentreActivity::class.java))
                        finish()
                    } else {
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        finish()
                    }
                } else {
                    viewPager.currentItem++
                }

        }


    }


    // Since this is an object collection, use a FragmentStatePagerAdapter,
    // and NOT a FragmentPagerAdapter.
    // behavior only current fragment will be resumed
    inner class DemoCollectionPagerAdapter(fm: FragmentManager) :
        FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getCount(): Int = 3

        override fun getItem(i: Int) = IntroFragment.newInstance(i + 1)

        override fun getPageTitle(position: Int) = ""
    }
}

