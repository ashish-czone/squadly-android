package com.czone.squadly.view.fragments.unmatch_dialog_fragment

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.utils.AppPreferences
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class UnmatchDialogFragment: DialogFragment(){
    private lateinit var unmatchsquad: TextView
    var disposable: Disposable? = null
    var user: UserResponseModel? = null
    private lateinit var bundle: Bundle

    companion object{
        fun getInstance(chat:ChatsModel):UnmatchDialogFragment{
            val fragment = UnmatchDialogFragment()
            val bundle = Bundle().apply {
                this.putString("user1",chat.user1?.first_name)
                this.putString("user2",chat.user2?.first_name)
                this.putString("user1_id",chat.user1?.user_id)
                this.putString("user2_id",chat.user2?.user_id)
                this.putString("match_id",chat.matchId)
            }
            fragment.arguments = bundle
            return fragment
        }
    }

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        bundle = arguments!!
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater

            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_unmatch, null)

            unmatchsquad = promptView.findViewById(R.id.unmatchsquad)
            unmatchsquad.text = ("Are you sure you want to unmatch ${bundle.get("user1")} & ${bundle.get("user2")}?")

            val btnAdd1 = promptView.findViewById(R.id.cancel_btn) as Button

            val btnAdd2 = promptView.findViewById(R.id.report_btn) as Button


            // Add action buttons
            btnAdd1.setOnClickListener {
                dismiss()
            }
            btnAdd2.setOnClickListener {
                leaveSquad()
//                ReportDialogFragment().show(fragmentManager!!, "Title")
            }


            builder.setView(promptView)
            builder.create()



        } ?: throw IllegalStateException("Activity cannot be null")
    }


    private fun leaveSquad() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppPreferences.getUser()


        val leaveSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squadId.toString(),
            "match_id" to bundle.get("match_id"),
            "user1_id" to user?.userDetails?.matchUserId.toString(),
            "user2_id" to bundle.get("user1_id"),
            "user3_id" to bundle.get("user2_id")
        )

        disposable =
            ApiService.instance.leaveSquad(leaveSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, "Unmatched successfully ", duration)
                .show()
            dismiss()
            activity?.finish()
//            mContext?.replaceFragment()
//            var intent = Intent(activity, EditYourProfileActivity::class.java)
//            startActivity(intent)

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()



        }
    }

    private fun showError(error:String?){
        Log.e("error", error!!)

    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}