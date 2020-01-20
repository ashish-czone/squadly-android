package com.czone.squadly.views.fragments.dialog_fragments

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
import com.czone.squadly.response_models.NormalStatusResponse
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class ReportDialogFragment(/*private val mContext: HomeFragment? = null*/
    private val onReportSentListener: OnReportSentListener
) : DialogFragment() {

    private lateinit var promptView: View
    private lateinit var button1: RadioButton
    private lateinit var button2: RadioButton
    private lateinit var button3: RadioButton
    private lateinit var button4: RadioButton
    private lateinit var reportsquadly: TextView
    private var disposable: Disposable? = null
    private var reason: String? = null
    private lateinit var squadId: String
    private lateinit var inputReportReason: EditText
    private lateinit var homeActivity: HomeActivity

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        squadId = arguments?.getString("squad_id")!!
        val squadUser1 = arguments?.getString("squad_user1")!!
        val squadUser2 = arguments?.getString("squad_user2")!!
        homeActivity = activity as HomeActivity

        return activity?.let { it ->
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater
            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            promptView = inflater.inflate(R.layout.dialog_report, null)
            reportsquadly = promptView.findViewById(R.id.reportsquadly)
            reportsquadly.text = ("Are you sure you want to report $squadUser1 & $squadUser2?")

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
            "self_squad_id" to user?.userDetails?.squadId.toString(),
            "reported_squad_id" to squadId,
            "report_reason" to reason
        )

        val progressBar = promptView.findViewById<ProgressBar>(R.id.pb_dialog)
        val buttonsLayout = promptView.findViewById<LinearLayout>(R.id.dialog_buttons)
        ApiService.instance.reportSquad(reportSquadRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<NormalStatusResponse> {
                override fun onError(e: Throwable) {
                    Log.e("error", e.message!!)
                    e.message?.showToastLong(homeActivity)
                    buttonsLayout.visibility = View.VISIBLE
                    progressBar.visibility = View.GONE
                }

                override fun onComplete() {
                    Log.d("completed", "reported")
                    disposable?.dispose()
                }

                override fun onSubscribe(d: Disposable) {
                    disposable = d
                    buttonsLayout.visibility = View.GONE
                    progressBar.visibility = View.VISIBLE
                }

                override fun onNext(t: NormalStatusResponse) {
                    t.message?.showToastLong(homeActivity)
                    buttonsLayout.visibility = View.VISIBLE
                    progressBar.visibility = View.GONE
                    if (t.success) {
                        onReportSentListener.onReportSent()
                        dismiss()
                    }
                }

            })
    }

    override fun onDestroy() {
        super.onDestroy()
        disposable?.dispose()
    }
}