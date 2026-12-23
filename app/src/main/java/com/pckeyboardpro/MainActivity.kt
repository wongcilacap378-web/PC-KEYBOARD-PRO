package com.pckeyboardpro

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 36, 28, 28) }
        root.addView(TextView(this).apply { text = "PC KEYBOARD PRO\\n\\n1. Aktifkan keyboard di pengaturan Android.\\n2. Pilih PC Keyboard Pro sebagai metode masukan.\\n3. Buka WhatsApp atau aplikasi lain, lalu pilih keyboard ini."; textSize = 18f })
        root.addView(Button(this).apply { text = "1. Aktifkan PC Keyboard Pro"; setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) } })
        root.addView(Button(this).apply { text = "2. Pilih keyboard untuk dicoba"; setOnClickListener { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() } })
        setContentView(root)
    }
}
