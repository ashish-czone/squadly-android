package com.czone.squadly

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toolbar
import com.czone.squadly.ui.main.ClearChatDialogFragment
import com.czone.squadly.ui.main.UnmatchDialogFragment

class ConversationScreen : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversation_screen)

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
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_clear_chat -> {
                //newGame()
                ClearChatDialogFragment().show(supportFragmentManager, "Title")
                true
            }
            R.id.action_unmatch -> {
                //showHelp()
                UnmatchDialogFragment().show(supportFragmentManager, "Title")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
