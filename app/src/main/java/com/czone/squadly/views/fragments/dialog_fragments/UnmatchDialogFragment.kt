package com.czone.squadly.views.fragments.dialog_fragments

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.response_models.NormalStatusResponse
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.views.activities.ConversationActivity
import io.reactivex.Observer
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class UnmatchDialogFragment : DialogFragment() {

    private lateinit var promptView: View
    private lateinit var unmatchsquad: TextView
    private var disposable: Disposable? = null
    private lateinit var bundle: Bundle
    private lateinit var conversationActivity : ConversationActivity

    companion object {
        fun getInstance(chat: ChatsModel): UnmatchDialogFragment {
            val fragment =
                UnmatchDialogFragment()
            val bundle = Bundle().apply {
                this.putString("user1", chat.user1?.first_name)
                this.putString("user2", chat.user2?.first_name)
                this.putString("user1_id", chat.user1?.user_id)
                this.putString("user2_id", chat.user2?.user_id)
                this.putString("match_id", chat.matchId)
            }
            fragment.arguments = bundle
            return fragment
        }
    }

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        bundle = arguments!!
        conversationActivity = activity as ConversationActivity
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater

            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            promptView = inflater.inflate(R.layout.dialog_unmatch, null)

            unmatchsquad = promptView.findViewById(R.id.unmatchsquad)
            unmatchsquad.text =
                ("Are you sure you want to unmatch ${bundle.get("user1")} & ${bundle.get("user2")}?")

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


        val leaveSquadRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squadId.toString(),
            "match_id" to bundle.get("match_id"),
            "user1_id" to user?.userDetails?.matchUserId.toString(),
            "user2_id" to bundle.get("user1_id"),
            "user3_id" to bundle.get("user2_id")
        )

        val progressBar = promptView.findViewById<ProgressBar>(R.id.pb_dialog)
        val buttonsLayout = promptView.findViewById<LinearLayout>(R.id.dialog_buttons)
        ApiService.instance.leaveSquad(leaveSquadRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(object : Observer<NormalStatusResponse> {
                override fun onError(e: Throwable) {
                    Log.e("error", e.message!!)
                    e.message?.showToastLong(conversationActivity)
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
                    buttonsLayout.visibility = View.VISIBLE
                    progressBar.visibility = View.GONE
                    // particular messages for responses should be sent from api
                    t.message?.showToastLong(conversationActivity)
                    if (t.success) {
                        dismiss()
                        conversationActivity.finish()
                    }
                }

            }
            )
    }

    override fun onDestroy() {
        super.onDestroy()
        disposable?.dispose()
    }
}