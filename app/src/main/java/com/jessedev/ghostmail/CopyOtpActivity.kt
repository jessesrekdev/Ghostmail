package com.jessedev.ghostmail

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast

/** User-initiated notification action. Wait for window focus before writing the clipboard. */
class CopyOtpActivity : Activity() {
    private var handled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setDimAmount(0f)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || handled) return
        handled = true
        val code = intent.getStringExtra("OTP_CODE").orEmpty()
        val age = System.currentTimeMillis() - intent.getLongExtra("OTP_CREATED_AT", 0L)
        if (code.matches(Regex("[0-9]{4,8}")) && age in 0L..900_000L) {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Verification code", code)
            clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
            clipboard.setPrimaryClip(clip)
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, "Code copied", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Code expired. Open the email to view it.", Toast.LENGTH_SHORT).show()
        }
        finish()
        overridePendingTransition(0, 0)
    }
}
