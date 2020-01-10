package com.czone.squadly.view.fragments.report_dialog_fragment

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog
import android.view.View
import android.widget.*
import com.czone.squadly.*
import com.czone.squadly.api.ApiService
import com.czone.squadly.listeners.OnReportSentListener
import com.czone.squadly.utils.AppPreferences
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class ReportDialogFragment(/*private val mContext: HomeFragment? = null*/
    private val onReportSentListener: OnReportSentListener
) : DialogFragment() {

    private lateinit var button1: RadioButton
    private lateinit var button2: RadioButton
    private lateinit var button3: RadioButton
    private lateinit var button4: RadioButton
    private lateinit var reportsquadly: TextView
    var disposable: Disposable? = null
    private var reason: String? = null
    private lateinit var squadId: String
    private lateinit var inputReportReason: EditText

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        squadId = arguments?.getString("squad_id")!!
        val squad_user1 = arguments?.getString("squad_user1")!!
        val squad_user2 = arguments?.getString("squad_user2")!!

        return activity?.let { it ->
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater
            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_report, null)
            reportsquadly = promptView.findViewById(R.id.reportsquadly)
            reportsquadly.text = ("Are you sure you want to report $squad_user1 & $squad_user2?")

            button1 = promptView.findViewById(R.id.radioButtonReport1)
            button2 = promptView.findViewById(R.id.radioButtonReport2)
            button3 = promptView.findViewById(R.id.radioButtonReport3)
            button4 = promptView.findViewById(R.id.radioButtonReport4)
            inputReportReason = promptView.findViewById(R.id.input_reportreason)

            button1.setOnClickListener {
                selectRadio(it, "Sexual Content")
            }
            button2.setOnClickListener {
                selectRadio(it, "Abusive Language")
            }
            button3.setOnClickListener {
                selectRadio(it, "Harasment")
            }
            button4.setOnClickListener {
                selectRadio(it, "Other")
            }

            // Add action buttons
            (promptView.findViewById(R.id.report_cancel_btn) as Button).setOnClickListener {
                dismiss()
            }
            (promptView.findViewById(R.id.report_submit_btn) as Button).setOnClickListener {
                if (reason == "Other") {
                    if (inputReportReason.text.toString() == "") {
                        Toast.makeText(context, "Please enter a reason", Toast.LENGTH_LONG)
                            .show()
                        return@setOnClickListener
                    } else {
                        reason = inputReportReason.text.toString()
                    }

                }
                if (reason == null) {
                    Toast.makeText(context, "Please select a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                }

                reportSquad()

            }
            builder.setView(promptView)
            builder.create()
        } ?: throw IllegalStateException("Activity cannot be null")
    }

    private fun selectRadio(btn: View, reason: String) {
        button1.isChecked = false
        button2.isChecked = false
        button3.isChecked = false
        button4.isChecked = false
        (btn as RadioButton).isChecked = true
        this.reason = reason
    }

    private fun reportSquad() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppPreferences.getUser()
        val reportSquadRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "reported_squad_id" to squadId,
            "report_reason" to reason
        )

        disposable =
            ApiService.instance.reportSquad(reportSquadRequest)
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
            Toast.makeText(context, "Squad has been reported", duration)
                .show()
            dismiss()
            //mContext?.replaceFragment()
            onReportSentListener.onReportSent()
//            var intent = Intent(activity, EditYourProfileActivity::class.java)
//            startActivity(intent)

        } else if (json["success"].asBoolean == false) {
            Log.d("error", json["message"].toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()


        }
    }

    private fun showError(error: String?) {
        Log.e("error", error)

    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}