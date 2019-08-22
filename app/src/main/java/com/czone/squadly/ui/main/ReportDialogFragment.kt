package com.czone.squadly.ui.main

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AlertDialog
import android.view.View
import android.widget.Button
import com.czone.squadly.R



class ReportDialogFragment: DialogFragment(){

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater;

            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_report, null)

            val btnAdd1 = promptView.findViewById(R.id.report_cancel_btn) as Button

            val btnAdd2 = promptView.findViewById(R.id.report_submit_btn) as Button


                // Add action buttons
                btnAdd1.setOnClickListener {
                    dismiss()
                }
                btnAdd2.setOnClickListener {
                    dismiss()
                }


            builder.setView(promptView)
            builder.create()



        } ?: throw IllegalStateException("Activity cannot be null")
    }
}