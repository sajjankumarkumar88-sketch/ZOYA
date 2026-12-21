package com.zoya.assistant

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var tts: TextToSpeech
    private val reqVoice = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
        }
        val title = TextView(this).apply { text = "ZOYA • Voice Assistant"; textSize = 26f }
        status = TextView(this).apply { text = "Tap Speak and say a command."; textSize = 18f; setPadding(0, 24, 0, 24) }
        val speak = Button(this).apply { text = "🎙 Speak"; setOnClickListener { listen() } }
        val help = Button(this).apply { text = "Commands"; setOnClickListener {
            reply("Try: open YouTube, search YouTube for Punjabi songs, search Google for something, open camera, call a number, write email, or send message.")
        } }
        layout.addView(title); layout.addView(status); layout.addView(speak); layout.addView(help)
        setContentView(layout)
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN")
    }

    private fun listen() {
        try {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "ZOYA ko command bolo")
            startActivityForResult(i, reqVoice)
        } catch (_: Exception) { reply("Voice recognition available nahi hai. Internet ya speech service check karo.") }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == reqVoice && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "You: $text"
            handle(text.lowercase(Locale.ROOT))
        }
    }

    private fun handle(cmd: String) {
        when {
            cmd.contains("youtube") && (cmd.contains("search") || cmd.contains("play") || cmd.contains("song")) -> {
                val q = cmd.replace("search", "").replace("play", "").replace("youtube", "").replace("song", "").trim()
                reply("YouTube par search khol rahi hoon.")
                open(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(q.ifBlank { "Punjabi songs" }))))
            }
            cmd.contains("youtube") -> launch("com.google.android.youtube", "YouTube khol rahi hoon.")
            cmd.contains("chrome") || cmd.contains("google") || cmd.contains("search") -> {
                val q = cmd.replace("search", "").replace("google", "").replace("chrome", "").trim()
                reply("Web search khol rahi hoon.")
                open(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q.ifBlank { cmd }))))
            }
            cmd.contains("camera") -> { reply("Camera khol rahi hoon."); open(Intent("android.media.action.IMAGE_CAPTURE")) }
            cmd.contains("call") || cmd.contains("phone") -> {
                val number = cmd.filter { it.isDigit() }
                if (number.isNotBlank()) open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                else open(Intent(Intent.ACTION_DIAL))
                reply("Dialer khol diya. Call karne se pehle number check kar lena.")
            }
            cmd.contains("email") || cmd.contains("mail") -> {
                reply("Email app khol rahi hoon. Review karke send karna.")
                open(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply { putExtra(Intent.EXTRA_SUBJECT, ""); putExtra(Intent.EXTRA_TEXT, "") })
            }
            cmd.contains("message") || cmd.contains("sms") || cmd.contains("msg bhej") || cmd.contains("message bhej") -> {
                val number = cmd.filter { it.isDigit() }
                // Safe message handoff: compose exact recognized text and let the user review/send.
                val body = extractMessageBody(cmd)
                reply(if (body.isNotBlank()) "Message draft ready hai. Screen par recipient aur text check karke Send dabao." else "Messaging app khol rahi hoon. Message bolkar dictate karo ya type karo, phir check karke Send dabao.")
                open(Intent(Intent.ACTION_VIEW, Uri.parse(if (number.isNotBlank()) "smsto:$number" else "smsto:")).apply {
                    if (body.isNotBlank()) putExtra("sms_body", body)
                })
            }
            cmd.contains("whatsapp") -> launch("com.whatsapp", "WhatsApp khol rahi hoon.")
            cmd.contains("settings") -> launch("com.android.settings", "Settings khol rahi hoon.")
            cmd.contains("lock") || cmd.contains("unlock") || cmd.contains("switch off") || cmd.contains("power off") -> reply("Android security ke kaaran main voice se screen unlock ya phone power off nahi kar sakti. Power button aur secure lock use karo.")
            else -> reply("Maine suna: $cmd. Is starter mein is command ka action abhi set nahi hai. AI answers ke liye secure AI backend connect karna hoga.")
        }
    }



    private fun extractMessageBody(command: String): String {
        val markers = listOf("message bhejo", "msg bhejo", "message bhej", "msg bhej", "sms bhej", "send message", "text")
        for (marker in markers) {
            val index = command.indexOf(marker)
            if (index >= 0) {
                val tail = command.substring(index + marker.length).trim()
                // Avoid treating a phone number as message text.
                return tail.replace(Regex("\\b\\d{7,15}\\b"), "").trim()
            }
        }
        return ""
    }
\n    private fun launch(pkg: String, msg: String) {
        reply(msg)
        try { startActivity(packageManager.getLaunchIntentForPackage(pkg) ?: Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(pkg)))) }
        catch (_: Exception) { reply("App nahi mili. Web search khol rahi hoon."); open(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(pkg)))) }
    }
    private fun open(intent: Intent) {
        try { startActivity(intent) } catch (_: Exception) { reply("Is action ke liye compatible app nahi mili.") }
    }
    private fun reply(text: String) {
        status.text = text
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zoya_reply")
    }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }
}
