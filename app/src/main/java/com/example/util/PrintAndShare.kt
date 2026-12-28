package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.model.AppCopy
import com.example.model.CompanyProfile
import com.example.model.UiLang
import java.io.ByteArrayOutputStream

object PrintAndShare {
    fun letterheadHtml(profile: CompanyProfile?, isPro: Boolean): String {
        if (!isPro || profile == null || !profile.hasAnyInfo()) return ""
        val name = escapeHtml(profile.businessName.trim()).ifBlank { AppCopy.t("Licensed Contractor", UiLang.code) }
        val metaParts = listOfNotNull(
            profile.phone.trim().takeIf { it.isNotBlank() }?.let { escapeHtml(it) },
            profile.emailOrWeb.trim().takeIf { it.isNotBlank() }?.let { escapeHtml(it) },
            profile.licenseNumber.trim().takeIf { it.isNotBlank() }?.let { "Lic # ${escapeHtml(it)}" }
        ).joinToString(" &nbsp;·&nbsp; ")
        val tagline = profile.tagline.trim().takeIf { it.isNotBlank() }?.let {
            "<div style='font-size:12px;color:#444;margin-top:2px;font-style:italic;'>${escapeHtml(it)}</div>"
        } ?: ""
        return """
            <div style='border:2px solid #191B1F;border-left:8px solid #E8A33D;padding:10px 14px;margin-bottom:16px;background:#FBF9F5;'>
              <div style='font-size:19px;font-weight:800;color:#191B1F;letter-spacing:0.3px;'>$name</div>
              ${if (metaParts.isNotEmpty()) "<div style='font-size:12.5px;color:#333;margin-top:3px;font-weight:600;'>$metaParts</div>" else ""}
              $tagline
            </div>
        """.trimIndent()
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMsg: String = "Copied") {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, title)
        runCatching {
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "No compatible sharing app available on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(context: Context, url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.trim().filter { it.isDigit() || it == '+' }
        if (clean.isEmpty()) {
            Toast.makeText(context, "Enter a phone number first", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
        }.onFailure {
            copyToClipboard(context, "Phone", phone, "Phone copied: $phone")
        }
    }

    fun openMapsAddress(context: Context, address: String) {
        val clean = address.trim()
        if (clean.isEmpty()) {
            Toast.makeText(context, "Enter a jobsite address first", Toast.LENGTH_SHORT).show()
            return
        }
        val encoded = Uri.encode(clean)
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
        runCatching {
            context.startActivity(geoIntent)
        }.onFailure {
            openUrl(context, "https://www.google.com/maps/search/?api=1&query=$encoded")
        }
    }

    fun sendSms(context: Context, phone: String, message: String, shareFallbackTitle: String = "Send Text Message") {
        val clean = phone.trim().filter { it.isDigit() || it == '+' }
        if (clean.isNotEmpty()) {
            val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean")).apply {
                putExtra("sms_body", message)
            }
            val started = runCatching { context.startActivity(smsIntent) }.isSuccess
            if (started) return
        }
        shareText(context, shareFallbackTitle, message)
    }

    fun bitmapToBase64Png(width: Int = 760, height: Int = 360, drawBlock: (Canvas) -> Unit): String {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(android.graphics.Color.parseColor("#14161A"))
        drawBlock(canvas)
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        bmp.recycle()
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun escapeHtml(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }

    fun qrBitmapToBase64Png(bmp: Bitmap): String {
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun printHtml(context: Context, jobName: String, htmlBody: String) {
        val fullHtml = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: sans-serif; color: #191B1F; background: #fff; margin: 20px; }
                h2 { font-size: 22px; margin-bottom: 4px; }
                h3 { font-size: 16px; margin: 14px 0 6px; }
                .meta { color: #555; font-size: 13px; margin-bottom: 14px; }
                img { width: 100%; border: 1px solid #bbb; border-radius: 6px; background: #14161A; margin-bottom: 8px; }
                table { width: 100%; border-collapse: collapse; font-size: 14px; }
                td { padding: 7px 8px; border-bottom: 1px solid #ccc; }
                td.val { text-align: right; font-weight: 700; }
                .foot { color: #555; font-size: 12px; margin-top: 14px; }
                .item { margin-bottom: 14px; }
                .item-body { white-space: pre-line; font-size: 13.5px; line-height: 1.5; }
              </style>
            </head>
            <body>
              ${AppCopy.t(htmlBody, UiLang.code)}
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context).apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, fullHtml, "text/html", "UTF-8", null)
    }
}
