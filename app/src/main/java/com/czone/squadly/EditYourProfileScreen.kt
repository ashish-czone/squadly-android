package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.material.bottomsheet.BottomSheetDialog
import androidx.core.app.NavUtils
import android.util.Log
import android.widget.*
import com.czone.squadly.Models.User
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.JsonObject
import io.reactivex.disposables.Disposable


class EditYourProfileScreen : AppCompatActivity() {

    private lateinit var partner_name: TextView;
    private lateinit var link: ImageView;

    private lateinit var bottomSheetDialog: BottomSheetDialog

    private lateinit var imageSelector:ImageView

    var disposable: Disposable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_your_profile_screen)

        partner_name = findViewById(R.id.partner_name);
        partner_name.setOnClickListener {
            startActivity(Intent(this, ViewProfileOfPartnerScreen::class.java));
        }

        link = findViewById(R.id.link);
        link.setOnClickListener {
            startActivity(Intent(this, UnpairScreen::class.java));
        }

        // using BottomSheetDialog
        val dialogView = layoutInflater.inflate(R.layout.photo_menu_bottomsheet, null)
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(dialogView)


        imageSelector = findViewById(R.id.image_selector)
        imageSelector.setOnClickListener {
            bottomSheetDialog.show()
        }

        val backBtn:LinearLayout = findViewById(R.id.EditProfileBackBtn)
        backBtn.setOnClickListener {

            //NavUtils.navigateUpFromSameTask(this)
            finish()
        }
        editProfile()
    }

    private fun editProfile() {
        val nameTxt:EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val editProfileRequest:MutableMap<String, Any?> = mutableMapOf(
            "name" to nameTxt.text,
            "images" to mutableListOf<String>(
                "W",
                "W"
            ),
            "_id" to user?.userDetails?._id,
            "work" to mutableMapOf(
                "job_profile" to "",
                "company_name" to ""
            ),
            "college_name" to "",
            "about_me" to "",
            "height" to "",
            "age" to ""
        )

        disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun showResult(result: JsonObject){


    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
