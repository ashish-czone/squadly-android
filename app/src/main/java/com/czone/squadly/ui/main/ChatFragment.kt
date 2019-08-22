package com.czone.squadly.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.support.v4.app.Fragment
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.widget.LinearLayout
import com.czone.squadly.ConversationScreen
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.R

/**
 * A placeholder fragment containing a simple view.
 */
class ChatFragment : Fragment() {

    private lateinit var conversation: LinearLayout;


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_chat, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        conversation = view.findViewById(R.id.conversation);
        conversation.setOnClickListener {
            startActivity(Intent(activity, ConversationScreen::class.java));
        }

        val linearLayout:LinearLayout = view.findViewById(R.id.test_clip);
        linearLayout.clipToOutline = true
    }


}