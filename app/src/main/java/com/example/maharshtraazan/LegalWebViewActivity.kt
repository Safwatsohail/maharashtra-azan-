package com.example.maharshtraazan

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class LegalWebViewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_legal_webview)

        val titleText = intent.getStringExtra(EXTRA_TITLE) ?: "Legal"
        val assetPath = intent.getStringExtra(EXTRA_ASSET_PATH) ?: "privacy_policy.html"

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = titleText

        val webView = findViewById<WebView>(R.id.legal_webview)
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = false
        webView.loadUrl("file:///android_asset/$assetPath")
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ASSET_PATH = "extra_asset_path"
    }
}
