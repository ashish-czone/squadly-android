package com.czone.squadly.ui.main

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.appcompat.app.AlertDialog
import android.widget.Button
import com.czone.squadly.R

class UnmatchDialogFragment: DialogFragment(){

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater;

            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_unmatch, null)

            val btnAdd1 = promptView.findViewById(R.id.cancel_btn) as Button

            val btnAdd2 = promptView.findViewById(R.id.report_btn) as Button


            // Add action buttons
            btnAdd1.setOnClickListener {
                dismiss()
            }
            btnAdd2.setOnClickListener {
                dismiss()
                ReportDialogFragment().show(fragmentManager!!, "Title")
            }


            builder.setView(promptView)
            builder.create()



        } ?: throw IllegalStateException("Activity cannot be null")
    }
}