package org.fossify.phone.activities

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import org.fossify.commons.extensions.addBlockedNumber
import org.fossify.commons.extensions.deleteBlockedNumber
import org.fossify.commons.extensions.isDefaultDialer
import org.fossify.commons.extensions.isNumberBlocked

class BlockNumbersActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val numbers = intent.getStringArrayExtra("numbers")?.filter { it.isNotBlank() }.orEmpty()
        when {
            numbers.isEmpty() -> finish()
            !isDefaultDialer() -> done("Set Phone as your default phone app to block numbers")
            else -> confirm(numbers)
        }
    }

    private fun confirm(numbers: List<String>) {
        val unblock = numbers.all { isNumberBlocked(it) }
        val word = if (unblock) "Unblock" else "Block"
        val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val theme = if (night) android.R.style.Theme_DeviceDefault_Dialog_Alert
        else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

        AlertDialog.Builder(this, theme)
            .setTitle("$word these numbers?")
            .setMessage(numbers.joinToString("\n"))
            .setPositiveButton(word) { _, _ ->
                var worked = true
                numbers.forEach {
                    worked = (if (unblock) deleteBlockedNumber(it) else addBlockedNumber(it)) && worked
                }
                done(if (worked) "${word}ed" else "Could not ${word.lowercase()} every number")
            }
            .setNegativeButton("Cancel") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }

    private fun done(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
        finish()
    }
}
