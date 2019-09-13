package com.czone.squadly.ui.main

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.support.v7.app.AlertDialog
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import com.czone.squadly.R

class ReportDialogFragment: DialogFragment(){

    private lateinit var button1: RadioButton;
    private lateinit var button2: RadioButton;
    private lateinit var button3: RadioButton;
    private lateinit var button4: RadioButton;

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {


        return activity?.let {
            val builder = AlertDialog.Builder(it)
            // Get the layout inflater
            val inflater = requireActivity().layoutInflater;
            // Inflate and set the layout for the dialog
            // Pass null as the parent view because its going in the dialog layout
            val promptView = inflater.inflate(R.layout.dialog_report, null)

            button1 = promptView.findViewById(R.id.radioButtonReport1)
            button2 = promptView.findViewById(R.id.radioButtonReport2)
            button3 = promptView.findViewById(R.id.radioButtonReport3)
            button4 = promptView.findViewById(R.id.radioButtonReport4)

            button1.setOnClickListener {
                selectRadio(it)
            }
            button2.setOnClickListener {
                selectRadio(it)
            }
            button3.setOnClickListener {
                selectRadio(it)
            }
            button4.setOnClickListener {
                selectRadio(it)
            }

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

    fun selectRadio(btn: View){
        button1.isChecked = false
        button2.isChecked = false
        button3.isChecked = false
        button4.isChecked = false
        (btn as RadioButton).isChecked = true
    }
}