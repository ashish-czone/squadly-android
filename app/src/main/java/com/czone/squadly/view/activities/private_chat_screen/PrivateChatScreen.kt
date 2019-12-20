package com.czone.squadly.view.activities.private_chat_screen

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import com.czone.squadly.R
import com.czone.squadly.view.fragments.clear_chat_dialog_fragment.ClearChatDialogFragment
import com.czone.squadly.view.fragments.unmatch_dialog_fragment.UnmatchDialogFragment

class PrivateChatScreen : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_private_chat_screen)

        setSupportActionBar(findViewById(R.id.toolbar))

        supportActionBar?.title = "Allan & Joanna"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //supportActionBar?.setDisplayOptions()

    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.conversation_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle item selection
        return when (item.itemId) {
            R.id.action_clear_chat -> {
                //newGame()
                ClearChatDialogFragment()
                    .show(supportFragmentManager, "Title")
                true
            }
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment()
                    .show(supportFragmentManager, "Title")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
