package com.czone.squadly.ui.main

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.widget.*
import androidx.fragment.app.FragmentTransaction
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.ItsMatchScreen
import com.czone.squadly.Models.Squad
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.squareup.picasso.Picasso
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import kotlinx.android.synthetic.main.custom_dialog.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.profile2_subtext
import kotlinx.android.synthetic.main.fragment_home.profile2_text
import kotlinx.android.synthetic.main.fragment_profile.*
import kotlinx.android.synthetic.main.fragment_profile.profile1_subtext
import kotlinx.android.synthetic.main.fragment_profile.profile1_text
import com.czone.squadly.data.SliderAdapterExample
import com.czone.squadly.data.SquadsAdapter
import com.czone.squadly.utils.VerticalViewPager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.smarteist.autoimageslider.IndicatorAnimations
import com.smarteist.autoimageslider.SliderAnimations
import com.smarteist.autoimageslider.SliderView
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import kotlinx.android.synthetic.main.activity_main.view.*
import kotlinx.android.synthetic.main.activity_select_gender_screen.*
import kotlinx.android.synthetic.main.fragment_home.progressBar_cyclic
import java.lang.Math.*
import kotlinx.android.synthetic.main.fragment_home.education as education1
import kotlinx.android.synthetic.main.fragment_home.location as location1
import kotlinx.android.synthetic.main.fragment_home.profile1_text as profile1_text1
import kotlinx.android.synthetic.main.fragment_home.profile1_subtext as profile1_subtext1
import kotlinx.android.synthetic.main.fragment_home.work_profile as work_profile1

/**
 * A placeholder fragment containing a simple view.
 */
class HomeFragment() : Fragment() {



    var disposable: Disposable? = null
    var user: User? = null
    private lateinit var adapter: SliderAdapterExample
    private lateinit var slider1:androidx.viewpager2.widget.ViewPager2
    private lateinit var slider2: androidx.viewpager2.widget.ViewPager2



    //var squads: List<Squad> = mutableListOf()

    companion object{
        lateinit var likeBtn: FloatingActionButton
        lateinit var unlikeBtn: FloatingActionButton
        private var squads: List<Squad> = mutableListOf()
        var currentIndex: Int = 0
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        user = AppState.create().getUser()





//        var sliderView: SliderView = view.findViewById(R.id.imageSlider);
//
//            var adapter:SliderAdapterExample = SliderAdapterExample(context);
//
//            sliderView.setSliderAdapter(adapter);
//
//            sliderView.setIndicatorAnimation(IndicatorAnimations.WORM); //set indicator animation by using SliderLayout.IndicatorAnimations. :WORM or THIN_WORM or COLOR or DROP or FILL or NONE or SCALE or SCALE_DOWN or SLIDE and SWAP!!
//            sliderView.setSliderTransformAnimation(SliderAnimations.SIMPLETRANSFORMATION);
//            sliderView.setAutoCycleDirection(SliderView.AUTO_CYCLE_DIRECTION_BACK_AND_FORTH);
//            sliderView.setIndicatorSelectedColor(Color.WHITE);
//            sliderView.setIndicatorUnselectedColor(Color.GRAY);
//            sliderView.setScrollTimeInSec(4); //set scroll delay in seconds :
//            sliderView.startAutoCycle();



        resume_account_btn.setOnClickListener {
            resumeAccount()
        }

        likeBtn.setOnClickListener {
            if(squads.isEmpty()){
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            likeBtn.isEnabled = false
            unlikeBtn.isEnabled = false
            likebackground.setBackgroundResource(R.drawable.liked)
            likebackground.visibility = View.VISIBLE
            seenSquad()
            progressBar_cyclic.visibility = View.VISIBLE
        }

        unlikeBtn.setOnClickListener {
            if(squads.isEmpty()){
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            likeBtn.isEnabled = false
            unlikeBtn.isEnabled = false
            unlikebackground.setBackgroundResource(R.drawable.disliked)
            unlikebackground.visibility = View.VISIBLE
            uneenSquad()
            progressBar_cyclic.visibility = View.VISIBLE
        }

        block_user1.setOnClickListener {
            onUser1ImageClick();
        }

        block_user2.setOnClickListener {
            onUser2ImageClick()
        }

        val reportButton:LinearLayout = view.findViewById(R.id.reportButton)
        reportButton.setOnClickListener {
            if(squads.isEmpty()){
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            val reportFragment = ReportDialogFragment(this)

            val bundle = Bundle()
            bundle.putString("squad_id", squads[currentIndex]._id.oid)
            bundle.putString("squad_user1", squads[currentIndex].user1.userDetails.name)
            bundle.putString("squad_user2", squads[currentIndex].user2.userDetails.name)
            reportFragment.arguments = bundle
            reportFragment.show(fragmentManager!!, "Title")

        }



        shareButton.setOnClickListener {
            if(squads.isEmpty()){
                Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Find ${squads[currentIndex].user1.userDetails.name} & ${squads[currentIndex].user2.userDetails.name} or other nice people to hang out with on Squadly.\n" +
                        "Download here: <link>")
                type = "text/plain"
            }

            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }


        var tsLong = System.currentTimeMillis()/1000;

        if(user!!.userDetails.pause != null){
            val pauseTime = user!!.userDetails.pause?.get("time")!!
            if(pauseTime > tsLong){
                squads_container.visibility = View.GONE
                paused_account.visibility = View.VISIBLE

                likeBtn.hide()
                unlikeBtn.hide()
            }else{
                getNextSquads()
            }
        }else{
            getNextSquads()
        }

        Log.i("HomeFragment", currentIndex.toString())


    }


    private fun resumeAccount() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        user = AppState.create().getUser();
        val pauseAccountRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "time_sec" to "-1"
        )

        disposable =
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResumeResult(result) },
                    { error -> showResumeError(error.message) }
                )
    }

    private fun showResumeResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, "Account Resumed", duration)
                .show()
            paused_account.visibility = View.GONE
            squads_container.visibility = View.VISIBLE
            likeBtn.show()
            unlikeBtn.show()
            getNextSquads()



        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()


        }
    }

    private fun showResumeError(error:String?){
        Log.e("error", error)
    }

    private fun showResult(result: JsonObject){
        if(progressBar_cyclic != null){
            progressBar_cyclic.visibility = View.GONE
        }

        if(result["success"].asBoolean == true){
            val listType = object : TypeToken<List<Squad>>() { }.type
            squads = Gson().fromJson(result["data"], listType)

            showSquad()

        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }


    private fun getNextSquads(){
        if(squads.isEmpty() || currentIndex >= squads.size){
            currentIndex = 0
            progressBar_cyclic.visibility = View.VISIBLE
            val request:MutableMap<String, Any?> = mutableMapOf(

                "_id" to user?.userDetails?._id.toString()
            )
            disposable =
                ApiService.instance.getSquad(request)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                        { result -> showResult(result) },
                        { error -> showError(error.message) }
                    )
        }else{
            showSquad()
        }

    }

    private fun showSquad(){

        if(squads.count() == 0){
            squads_container.visibility = View.GONE
            likeBtn.hide()
            unlikeBtn.hide()
            empty_home.visibility = View.VISIBLE
            return
        }else{
            squads_container.visibility = View.VISIBLE
            likeBtn.show()
            unlikeBtn.show()

        }

        val squad = squads[currentIndex]
//        Picasso.get().load("https://s3-us-west-2.amazonaws.com/ng-image/ng/profile/profile_2130699300289688").into(profile1_pic);
        //Picasso.get().load(squad.user1!!.userDetails.profile_pic).into(profile1_pic);
        //Utils.showProfilePic(self_pic, squad.user1!!.userDetails.profile_pic, squad.user1!!.userDetails.gender)
        if(squad.user1!!.userDetails.images.count() > 1){

            for (i in 0 until user1_slider_indicator.childCount){
                if( i < squad.user1!!.userDetails.images.count()){
                    user1_slider_indicator.getChildAt(i).visibility = View.VISIBLE
                }else{
                    user1_slider_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            var lastImage = (user1_slider_indicator.getChildAt(squad.user1!!.userDetails.images.count() - 1) as ImageView)
            var lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0);
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            user1_slider_indicator.visibility = View.VISIBLE
        }
        var adapter:SliderAdapterExample = SliderAdapterExample(context, squad.user1!!.userDetails.images, this.onUser1ImageClick, squad.user1!!.userDetails.gender!!);

        user1_slider.adapter = adapter
        user1_slider.registerOnPageChangeCallback(object: ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until squad.user1!!.userDetails.images.count()){
                    if( i == position ){
                        (user1_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    }else{
                        (user1_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })

        profile1_text.text = squad.user1.userDetails.name
        profile1_subtext.text = "${squad.user1.userDetails.age}, ${squad.user1.userDetails.gender}"
//        Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(profile2_pic);
        //Picasso.get().load(squad.user2!!.userDetails.profile_pic).into(profile2_pic);
        //Utils.showProfilePic(partner_pic, squad.user2!!.userDetails.profile_pic, squad.user2!!.userDetails.gender)
        profile2_text.text = squad.user2.userDetails.name
        profile2_subtext.text = "${squad.user2.userDetails.age}, ${squad.user2.userDetails.gender}"
        if(squad.user2!!.userDetails.images.count() > 1){

            for (i in 0 until user2_slider_indicator.childCount){
                if( i < squad.user2!!.userDetails.images.count()){
                    user2_slider_indicator.getChildAt(i).visibility = View.VISIBLE
                }else{
                    user2_slider_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            var lastImage = (user2_slider_indicator.getChildAt(squad.user2!!.userDetails.images.count() - 1) as ImageView)
            var lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0);
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            user2_slider_indicator.visibility = View.VISIBLE
        }
        var adapter2:SliderAdapterExample = SliderAdapterExample(context, squad.user2!!.userDetails.images, this.onUser2ImageClick, squad.user2!!.userDetails.gender!!);
        user2_slider.adapter = adapter2

        user2_slider.registerOnPageChangeCallback(object: ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until squad.user2!!.userDetails.images.count()){
                    if( i == position ){
                        (user2_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    }else{
                        (user2_slider_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })

        showUser(squad.user1)
    }

    val onUser1ImageClick: () -> Unit = {
        if(squads.isEmpty()){
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()

        }else{
            val txt1 = block_user1.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#333333"));
            val txt2 = block_user1.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#333333"));
            val txt3 = block_user2.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#C8CDD2"))
            val txt4 = block_user2.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#C8CDD2"))
            showUser(squads[currentIndex].user1)
        }

    }

    val onUser2ImageClick: () -> Unit = {
        if(squads.isEmpty()){
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()

        }else{
            val txt1 = block_user1.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#C8CDD2"));
            val txt2 = block_user1.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#C8CDD2"));
            val txt3 = block_user2.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#333333"))
            val txt4 = block_user2.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#333333"))
            showUser(squads[currentIndex].user2)
        }

    }

    private fun showUser(squadUser: User){
        if(squadUser.userDetails.work?.job_profile == null || squadUser.userDetails.work?.job_profile == ""){
            home_work_profile_wrapper.visibility = View.GONE
        }else{
            home_work_profile_wrapper.visibility = View.VISIBLE
        }
        work_profile.text = squadUser.userDetails.work?.job_profile
        if(squadUser.userDetails.college?.college_name == null || squadUser.userDetails.college?.college_name == ""){
            home_education_wrapper.visibility = View.GONE
        }else{
            home_education_wrapper.visibility = View.VISIBLE
        }
        education.text = squadUser.userDetails.college?.college_name
        if(squadUser.userDetails.location1 != null && user!!.userDetails.location1 != null){
            location.text = Utils.calculateDistance(
                squadUser.userDetails.location1.coordinates[1],
                squadUser.userDetails.location1.coordinates[0],
                user!!.userDetails.location1.coordinates[1],
                user!!.userDetails.location1.coordinates[0]
            ).toString() + " Kms away"
        }else{
            location.text = "0 Kms away"
        }

        profile_description.text = squadUser.userDetails.about_me
    }
    
    private fun showError(error:String?){
        if(progressBar_cyclic != null){
            progressBar_cyclic.visibility = View.GONE
        }
        Log.e("error", error)
    }

     private fun seenSquad() {
        if(squads.isEmpty()){
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val seenSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "squad_id" to squads[currentIndex]._id.oid,
            "action" to "LIKE"
        )

        disposable =
            ApiService.instance.seenSquad(seenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> seenResult(result) },
                    { error -> seenError(error.message) }
                )
    }

    private fun seenResult(json: JsonObject) {
        likeBtn.isEnabled = true
        unlikeBtn.isEnabled = true
        progressBar_cyclic.visibility = View.GONE
        if (json["success"].asBoolean == true) {
            if(json["is_squad_group"].asBoolean == true){
                var intent = Intent(context, ItsMatchScreen::class.java)
                ItsMatchScreen.squad = squads[currentIndex]
                ItsMatchScreen.roomId = json["match_id"].asString
                startActivity(intent)
            }
            replaceFragment()
            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()



        }
    }

    private fun seenError(error:String?){
        likeBtn.isEnabled = true
        unlikeBtn.isEnabled = true
        Log.e("error", error)
    }

    private fun uneenSquad() {
        if(squads.isEmpty()){
            Toast.makeText(context, "No squads yet!", Toast.LENGTH_SHORT)
                .show()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val unseenSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "squad_id" to squads[currentIndex]._id.oid,
            "action" to "PASS"
        )

        disposable =
            ApiService.instance.unseenSquad(unseenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> unseenResult(result) },
                    { error -> unseenError(error.message) }
                )
    }

    private fun unseenResult(json: JsonObject) {
        likeBtn.isEnabled = true
        unlikeBtn.isEnabled = true
        progressBar_cyclic.visibility = View.GONE
        if (json["success"].asBoolean == true) {
            replaceFragment()
            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()
        }
    }

    private fun unseenError(error:String?){
        likeBtn.isEnabled = true
        unlikeBtn.isEnabled = true
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

    public fun replaceFragment(){

        //transaction?.addToBackStack(null)
        currentIndex++
        val host = parentFragment as HomeHostFragment
        host.replaceFragment(HomeFragment())
    }




}


