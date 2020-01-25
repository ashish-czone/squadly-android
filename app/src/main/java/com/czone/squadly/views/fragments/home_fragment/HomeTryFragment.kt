package com.czone.squadly.views.fragments.home_fragment


import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.czone.squadly.R
import com.czone.squadly.adapters.SliderAdapter
import com.czone.squadly.databinding.FragmentHomeTryBinding
import com.czone.squadly.listeners.OnReportSentListener
import com.czone.squadly.models.SquadUsersModel
import com.czone.squadly.response_models.SeenSquadResponse
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.response_models.get_squads_response.SquadData
import com.czone.squadly.response_models.get_squads_response.GetSquadsResponse
import com.czone.squadly.response_models.get_squads_response.UserData
import com.czone.squadly.utils.AppConstants.PAUSE_TILL
import com.czone.squadly.utils.AppConstants.PAUSED
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.pauseRemaining
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import com.czone.squadly.views.activities.pair_un_pair_screens.ItsMatchActivity
import com.czone.squadly.views.fragments.BaseFragment
import com.czone.squadly.views.fragments.dialog_fragments.ReportDialogFragment
import kotlinx.android.synthetic.main.fragment_home_try.*
import kotlinx.android.synthetic.main.layout_empty_home.view.*

class HomeTryFragment : BaseFragment() {


    private var user: UserResponseModel? = null
    private var squads: List<SquadData?>? = mutableListOf()
    private var currentIndex: Int = 0
    private lateinit var homeActivity: HomeActivity
    private lateinit var binding: FragmentHomeTryBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_home_try, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        hideSquadLayout()
        homeActivity = activity as HomeActivity
        handlingUpdatedData()
        handlingResponse()
        showShimmer()
        user = appPreferences.getUser()
        fireStoreViewModel.getCurrentStatus(user?.userDetails?._id)
    }

    private fun handlingResponse() {

        apiViewModel.modelResponse.observe(viewLifecycleOwner, Observer { response ->
            hideShimmer()
            if (response.success) {
                when (response.data) {
                    is GetSquadsResponse -> showResult(response.data as GetSquadsResponse)
                    is UserResponseModel -> showResumeResult(response.data as UserResponseModel)
                    is SeenSquadResponse -> handlingSquadResponse(response.data as SeenSquadResponse)
                }
            } else if (response.error) {
                when (response.data) {
                    is GetSquadsResponse -> showResult(response.data as GetSquadsResponse)
                    is SeenSquadResponse -> handlingSquadResponse(response.data as SeenSquadResponse)
                    else -> response.errorMessage?.showToastLong(homeActivity)
                }
            }

        })
    }

    /*private fun seenResult(json: JsonObject) {
        like_btn.isEnabled = true
        unlike_btn.isEnabled = true
        report_button.isEnabled = true
        share_button.isEnabled = true
        hideShimmer()
        if (json["success"].asBoolean) {
            if (json["is_squad_group"].asBoolean) {
                val intent = Intent(context, ItsMatchActivity::class.java)
                ItsMatchActivity.squad = squads?.get(currentIndex)!!
                ItsMatchActivity.roomId = json["match_id"].asString
                startActivity(intent)
            }
            //replaceFragment()
            setNewData()
            Log.d("info", user.toString())
        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()
        }
    }

    private fun seenError(error: String?) {
        hideShimmer()
        like_btn.isEnabled = true
        unlike_btn.isEnabled = true
        report_button.isEnabled = true
        share_button.isEnabled = true
        Log.e("error", error!!)
    }

    private fun unseenResult(json: JsonObject) {
        like_btn.isEnabled = true
        unlike_btn.isEnabled = true
        report_button.isEnabled = true
        share_button.isEnabled = true
        hideShimmer()
        if (json["success"].asBoolean) {
            //replaceFragment()
            setNewData()
            Log.d("info", user.toString())

        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()
        }
    }

    private fun unseenError(error: String?) {
        like_btn.isEnabled = true
        unlike_btn.isEnabled = true
        report_button.isEnabled = true
        share_button.isEnabled = true
        hideShimmer()
        Log.e("error", error!!)
    }*/

    private fun handlingSquadResponse(seenSquadResponse: SeenSquadResponse) {
        like_btn.isEnabled = true
        unlike_btn.isEnabled = true
        report_button.isEnabled = true
        share_button.isEnabled = true
        if (seenSquadResponse.success) {
            if (seenSquadResponse.isSquadGroup != null && seenSquadResponse.isSquadGroup!!) {
                val intent = Intent(context, ItsMatchActivity::class.java)
                val bundle = Bundle()
                val user1 = squads?.get(currentIndex)?.userData1?.userDetails
                val user2 = squads?.get(currentIndex)?.userData2?.userDetails
                bundle.apply {
                    putString("user1_id", user1?.id)
                    putString("user2_id", user2?.id)
                    putString("user1_gender", user1?.gender)
                    putString("user2_gender", user2?.gender)
                    putString("match_id", seenSquadResponse.matchId!!)
                }
                intent.putExtras(bundle)
                startActivity(intent)
            }
            setNewData()
            Log.d("info", user.toString())
        } else {
            Log.d("error", seenSquadResponse.message)
            seenSquadResponse.message.showToastLong(homeActivity)
        }

    }

    private fun initViewsIfNotPaused() {
        val width = Resources.getSystem().displayMetrics.widthPixels
        val height = width / 5
        layout_names.layoutParams.height = height - 1
        layout_names.layoutParams.width = width - 5

        user = appPreferences.getUser()!!

        like_btn.setOnClickListener {
            if (squads?.isEmpty()!!) {
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            like_btn.isEnabled = false
            unlike_btn.isEnabled = false
            report_button.isEnabled = false
            share_button.isEnabled = false
            like_background.setBackgroundResource(R.drawable.ic_like)
            like_background.visibility = View.VISIBLE
            seenSquad()
            showShimmer()
        }

        empty_home.swipe_to_refresh.setOnRefreshListener {
            getNextSquads()
            empty_home.visibility = View.GONE
            empty_home.swipe_to_refresh.isRefreshing = false
        }

        unlike_btn.setOnClickListener {
            if (squads?.isEmpty()!!) {
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            like_btn.isEnabled = false
            unlike_btn.isEnabled = false
            report_button.isEnabled = false
            share_button.isEnabled = false
            unlike_background.setBackgroundResource(R.drawable.ic_dislike)
            unlike_background.visibility = View.VISIBLE
            unSeenSquad()
            showShimmer()
        }

        block_user1.setOnClickListener {
            onUser1ImageClick()
        }

        block_user2.setOnClickListener {
            onUser2ImageClick()
        }


        report_button.setOnClickListener {
            if (squads?.isEmpty()!!) {
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            val reportFragment =
                ReportDialogFragment(object : OnReportSentListener {
                    override fun onReportSent() {
                        setNewData()
                    }

                })

            val bundle = Bundle()
            bundle.putString("squad_id", squads?.get(currentIndex)?._id)
            bundle.putString("squad_user1", squads?.get(currentIndex)?.userData1?.userDetails?.name)
            bundle.putString("squad_user2", squads?.get(currentIndex)?.userData2?.userDetails?.name)
            reportFragment.arguments = bundle
            reportFragment.show(homeActivity.supportFragmentManager, "Title")

        }

        share_button.setOnClickListener {
            if (squads?.isEmpty()!!) {
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Find ${squads?.get(currentIndex)?.userData1?.userDetails?.name} & ${squads?.get(
                        currentIndex
                    )?.userData2?.userDetails?.name} or other nice people to hang out with on Squadly.\n" +
                            "Download here: <link>"
                )
                type = "text/plain"
            }

            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }

        getNextSquads()
        Log.i("HomeFragment", currentIndex.toString())
    }

    private fun handlingUpdatedData() {
        fireStoreViewModel.isPaused.observe(viewLifecycleOwner, Observer {
            hideShimmer()
            if (it[PAUSED] as Boolean) {
                Log.i("is_boarded", "if account paused")
                paused_account.visibility = View.VISIBLE
                empty_home.visibility = View.GONE
                hideSquadLayout()
                val tsLong = System.currentTimeMillis() / 1000
                val timeToResume = it[PAUSE_TILL] as Long
                val remainingTimeInSecs = timeToResume - tsLong
                if (remainingTimeInSecs < 2678400) // less then 31 days
                {
                    val hrs = remainingTimeInSecs.pauseRemaining()
                    paused_acnt_sub.text =
                        ("Your profile won’t be visible to people around you for the next $hrs")
                } else
                    paused_acnt_sub.text =
                        ("Your profile won’t be visible to people around you for the next indefinite hours.")

                empty_home.visibility = View.GONE
                if (user?.userDetails?.isLeader!!) {
                    resume_account_btn.visibility = View.VISIBLE
                    resume_account_btn.setOnClickListener {
                        resumeAccount()
                    }
                    if_not_leader.visibility = View.GONE
                } else {
                    resume_account_btn.visibility = View.GONE
                    if_not_leader.visibility = View.VISIBLE
                }
            } else {
                Log.i("is_boarded", "if account not paused")
                paused_account.visibility = View.GONE
                resume_account_btn.setOnClickListener(null)
                initViewsIfNotPaused()
            }
        })
    }

    private fun hideSquadLayout() {
        squads_container.visibility = View.GONE
        like_btn.hide()
        unlike_btn.hide()
    }

    private fun showSquadLayout() {
        squads_container.visibility = View.VISIBLE
        like_btn.show()
        unlike_btn.show()
    }

    private fun showShimmer() {
        binding.layoutShimmer.shimmerHome.visibility = View.VISIBLE
        binding.layoutShimmer.shimmerHome.startShimmerAnimation()
    }

    private fun hideShimmer() {
        binding.layoutShimmer.shimmerHome.visibility = View.GONE
        binding.layoutShimmer.shimmerHome.stopShimmerAnimation()
        like_background.visibility = View.GONE
        unlike_background.visibility = View.GONE
    }

    private fun getNextSquads() {
        if (squads?.isEmpty()!! || currentIndex >= squads?.size!!) {
            currentIndex = 0
            showShimmer()

            val request: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?._id
            )
            apiViewModel.getSquads(request)
        } else {
            showSquad()
        }

    }

    private fun showResult(result: GetSquadsResponse) {
        hideShimmer()

        if (result.success!!) {
//            val listType = object : TypeToken<List<Squad>>() {}.type
            squads = result.data
            empty_home.visibility = View.GONE
            showSquad()

        } else if (!result.success!!) {
            empty_home.visibility = View.VISIBLE
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, result.message, duration)
                .show()
        }

        //ApiService.authUser = user

    }

    /*private fun showError(error: String?) {
          hideShimmer()
          empty_home.visibility = View.VISIBLE
          Log.e("error", error!!)
          error.showToastLong(homeActivity)
      }*/

    private fun showSquad() {

        if (squads?.count() == 0) {
            hideSquadLayout()
            empty_home.visibility = View.VISIBLE
            return
        } else {
            showSquadLayout()
        }

        val squad = squads?.get(currentIndex)

//        Picasso.get().load("https://s3-us-west-2.amazonaws.com/ng-image/ng/profile/profile_2130699300289688").into(profile1_pic)
        //Picasso.get().load(squad.user1!!.userDetails.profile_pic).into(profile1_pic)
        //Utils.showProfilePic(self_pic, squad.user1!!.userDetails.profile_pic, squad.user1!!.userDetails.gender)

        val adapter =
            SliderAdapter(
                squad?.userData1?.userDetails?.images,
                this.onUser1ImageClick,
                squad?.userData1?.userDetails?.gender!!,
                squad.userData1?.userDetails?.createdAt!!
            )


        user1_slider.adapter = adapter
        if (squad.userData1?.userDetails?.images?.size!! > 1) {

            for (i in 0 until user1_slider_indicator.childCount) {
                if (i < squad.userData1?.userDetails?.images?.size!!) {
                    user1_slider_indicator.getChildAt(i).visibility = View.VISIBLE
                } else {
                    user1_slider_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            val lastImage =
                (user1_slider_indicator.getChildAt(squad.userData1?.userDetails?.images?.size!! - 1) as ImageView)
            val lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0)
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            user1_slider_indicator.visibility = View.VISIBLE

        }


        user1_slider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until squad.userData1?.userDetails?.images?.size!!) {
                    if (i == position) {
                        (user1_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    } else {
                        (user1_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })

        //profile1_text.text = squad.userData1?userDetails.name
        //profile1_subtext.text = ("${squad.userData1?userDetails.age}, ${squad.userData1?userDetails.gender?.capFirst()}")

        /*Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(profile2_pic)
        Picasso.get().load(squad.user2!!.userDetails.profile_pic).into(profile2_pic)
        Utils.showProfilePic(partner_pic, squad.user2!!.userDetails.profile_pic, squad.user2!!.userDetails.gender)*/

        //profile2_text.text = squad.user2.userDetails.name
        //profile2_subtext.text = ("${squad.user2.userDetails.age}, ${squad.user2.userDetails.gender?.capFirst()}")

        if (squad.userData2?.userDetails?.images?.count()!! > 1) {

            for (i in 0 until user2_slider_indicator.childCount) {
                if (i < squad.userData2?.userDetails?.images?.count()!!) {
                    user2_slider_indicator.getChildAt(i).visibility = View.VISIBLE
                } else {
                    user2_slider_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            val lastImage =
                (user2_slider_indicator.getChildAt(squad.userData2?.userDetails?.images?.count()!! - 1) as ImageView)
            val lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0)
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            user2_slider_indicator.visibility = View.VISIBLE
        }
        val adapter2 =
            SliderAdapter(
                squad.userData2?.userDetails?.images,
                this.onUser2ImageClick,
                squad.userData2?.userDetails?.gender!!,
                squad.userData2?.userDetails?.createdAt!!
            )
        user2_slider.adapter = adapter2

        user2_slider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until squad.userData2?.userDetails?.images?.count()!!) {
                    if (i == position) {
                        (user2_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    } else {
                        (user2_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })

        showUser(squad, squad.userData1!!)
    }

    private fun seenSquad() {
        if (squads?.isEmpty()!! || currentIndex > (squads?.count()!! - 1)) {
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()
            return
        }
        //val nameTxt: EditText = findViewById(R.id.input_name)
        //val user = appPreferences.getUser()
        val seenSquadRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squadId.toString(),
            "squad_id" to squads?.get(currentIndex)?._id,
            "action" to "LIKE"
        )
        apiViewModel.seenSquad(seenSquadRequest)
        /*compositeDisposable.add(
            ApiService.instance.seenSquad(seenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> seenResult(result) },
                    { error -> seenError(error.message) }
                ))*/
    }


    private fun setNewData() {
        currentIndex++
        getNextSquads()
    }

    private fun unSeenSquad() {
        if (squads?.isEmpty()!!) {
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        //val user = appPreferences.getUser()
        val unseenSquadRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squadId.toString(),
            "squad_id" to squads?.get(currentIndex)?._id,
            "action" to "PASS"
        )

        apiViewModel.seenSquad(unseenSquadRequest)
        /*compositeDisposable.add(
            ApiService.instance.seenSquad(unseenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> unseenResult(result) },
                    { error -> unseenError(error.message) }
                ))*/
    }


    val onUser1ImageClick: () -> Unit = {
        if (squads?.isEmpty()!!) {
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()

        } else {
            val txt1 = block_user1.getChildAt(0) as TextView
            txt1.setTextColor(Color.parseColor("#333333"))
            val txt2 = block_user1.getChildAt(1) as TextView
            txt2.setTextColor(Color.parseColor("#333333"))
            val txt3 = block_user2.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#C8CDD2"))
            val txt4 = block_user2.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#C8CDD2"))
            showUser(squads?.get(currentIndex), squads?.get(currentIndex)?.userData1!!)
        }

    }

    val onUser2ImageClick: () -> Unit = {
        if (squads?.isEmpty()!!) {
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()

        } else {
            val txt1 = block_user1.getChildAt(0) as TextView
            txt1.setTextColor(Color.parseColor("#C8CDD2"))
            val txt2 = block_user1.getChildAt(1) as TextView
            txt2.setTextColor(Color.parseColor("#C8CDD2"))
            val txt3 = block_user2.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#333333"))
            val txt4 = block_user2.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#333333"))
            showUser(squads?.get(currentIndex), squads?.get(currentIndex)?.userData2!!)
        }

    }

    private fun showUser(squad: SquadData?, squadUser: UserData) {
        binding.squadUsers = SquadUsersModel(squad?.userData1!!, squad.userData2!!, squadUser)
        binding.invalidateAll()
        /*if (squadUser.userDetails.work?.job_profile == null || squadUser.userDetails.work?.job_profile == "") {
            home_work_profile.visibility = View.GONE
            iv_work.visibility = View.GONE
        } else {
            home_work_profile.visibility = View.VISIBLE
            iv_work.visibility = View.VISIBLE
        }*/
        //home_work_profile.text = squadUser.userDetails.work?.job_profile
        /*if (squadUser.userDetails.college?.college_name == null || squadUser.userDetails.college?.college_name == "") {
            home_education.visibility = View.GONE
            iv_education.visibility = View.GONE
        } else {
            home_education.visibility = View.VISIBLE
            iv_education.visibility = View.VISIBLE
        }*/
        //home_education.text = squadUser.userDetails.college?.college_name
        home_location.text = (Utils.calculateDistance(
            squadUser.userDetails?.location?.coordinates?.get(1)!!,
            squadUser.userDetails?.location?.coordinates?.get(0)!!,
            user?.userDetails?.location!!.coordinates[1],
            user?.userDetails?.location!!.coordinates[0]
        ).toString() + " Kms away")

        // profile_description.text = squadUser.userDetails.about_me
    }

    override fun onDestroyView() {
        super.onDestroyView()
        apiViewModel.clearDisposables()
    }

    private fun resumeAccount() {
        val pauseAccountRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "time_sec" to -1
        )
        showShimmer()
        apiViewModel.pauseAccount(pauseAccountRequest)
        /*compositeDisposable.add(
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResumeResult(result) },
                    { error -> showResumeError(error.message) }
                ))*/
    }

    private fun showResumeResult(response: UserResponseModel) {
        if (response.success) {
            appPreferences.saveUser(response)
            Log.d("info", user.toString())
            paused_account.visibility = View.GONE
            "Account Resumed".showToastLong(homeActivity)
            initViewsIfNotPaused()
        } else if (!response.success) {
            Log.d("error", response.message!!)
            response.message?.showToastLong(homeActivity)
        }
    }

    /* private fun showResumeError(error: String?) {
         Log.e("error", error!!)
     }*/

}
