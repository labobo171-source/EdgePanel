package com.edgepanel.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

class WizardActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = intent.getStringExtra("wizard_url") ?: run { finish(); return }
        val uri = android.net.Uri.parse(target)
        val allowed = setOf("wizard.bpb-panel.workers.dev", "edge-panel-wizard.soroush.my.id")
        if (uri.scheme != "https" || uri.host !in allowed) { finish(); return }

        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val bar = TextView(this).apply {
            text = "EdgePanel  •  نصب‌کننده"
            textSize = 16f
            setPadding(18, 16, 18, 16)
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(android.graphics.Color.rgb(13, 25, 45))
        }
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.allowFileAccess = false
        web.settings.allowContentAccess = false
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        layout.addView(bar, LinearLayout.LayoutParams(-1, -2))
        layout.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(layout)
        web.loadUrl(target)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val root = findViewById<android.view.ViewGroup>(android.R.id.content)
        val layout = root.getChildAt(0) as? LinearLayout
        val browser = layout?.getChildAt(1) as? WebView
        if (browser?.canGoBack() == true) { browser.goBack(); return }
        super.onBackPressed()
    }
}
