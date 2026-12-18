package com.example.htmltochrometest

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var receivedUri: Uri? = null
    private lateinit var status: TextView
    private lateinit var openButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun buildScreen() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val heading = TextView(this).apply {
            text = "HTML to Chrome Test"
            textSize = 23f
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Waiting for an HTML file. Share an .HTM or .HTML file to this app."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 28)
        }

        openButton = Button(this).apply {
            text = "Open received file in Chrome"
            isEnabled = false
            setOnClickListener { openInChrome() }
        }

        val info = TextView(this).apply {
            text = "This app can receive a file only when the sending app passes it to Android. It cannot take control of a file WhatsApp has already opened inside its own viewer."
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        layout.addView(heading)
        layout.addView(status)
        layout.addView(openButton)
        layout.addView(info)
        setContentView(layout)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return

        val uri: Uri? = when (incoming.action) {
            Intent.ACTION_VIEW -> incoming.data
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                (incoming.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri)
                    ?: incoming.clipData?.getItemAt(0)?.uri
            }
            else -> null
        }

        receivedUri = uri
        if (uri != null) {
            val displayName = queryDisplayName(uri) ?: (uri.lastPathSegment ?: "HTML file")
            status.text = "Received: $displayName\n\nType: ${incoming.type ?: "not supplied"}\nURI: $uri"
            openButton.isEnabled = true
        } else {
            status.text = "No file URI received. Share an HTML attachment to this app, or use Android's Open with menu."
            openButton.isEnabled = false
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun openInChrome() {
        val uri = receivedUri ?: return
        val chromeIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "text/html")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newUri(contentResolver, "HTML document", uri)
            setPackage("com.android.chrome")
        }

        try {
            startActivity(chromeIntent)
        } catch (_: ActivityNotFoundException) {
            val chooserIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/html")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                clipData = android.content.ClipData.newUri(contentResolver, "HTML document", uri)
            }
            try {
                startActivity(Intent.createChooser(chooserIntent, "Open HTML file with"))
            } catch (_: Exception) {
                Toast.makeText(this, "No compatible app could open this file.", Toast.LENGTH_LONG).show()
            }
        } catch (_: SecurityException) {
            Toast.makeText(this, "The sender did not grant permission to read this file.", Toast.LENGTH_LONG).show()
        }
    }
}
