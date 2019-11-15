package com.czone.squadly.ui.main

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class UnmatchDialogFragment: DialogFragment(){
    private lateinit var unmatchsquad: TextView
    var disposable: Disposable? = null
    var user: User? = null
    lateinit var squad_id:String

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        squad_id = arguments?.getString("squad_id")!!
        var squad_user1 = arguments?.getString("squad_user1")!!
        var squad_user2 = arguments?.getString("squad_user2")!!
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater;

            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_unmatch, null)

            unmatchsquad = promptView.findViewById(R.id.unmatchsquad)
            unmatchsquad.text = "Are you sure you want to unmatch $squad_user1 & $squad_user2?"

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
        val user = AppState.create().getUser();
        val user_data1= AppState.create().getUser();
        val leaveSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "match_id" to user?.userDetails?.match_user_id,
            "user1_id" to user?.partner?.userDetails?._id.toString(),
            "user2_id" to "",
            "user3_id" to ""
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
            Toast.makeText(context, "Unmatch successfully ", duration)
                .show()
            dismiss()
//            mContext?.replaceFragment()
//            var intent = Intent(activity, EditYourProfileScreen::class.java)
//            startActivity(intent);

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()



        }
    }

    private fun showError(error:String?){
        Log.e("error", error)

    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}