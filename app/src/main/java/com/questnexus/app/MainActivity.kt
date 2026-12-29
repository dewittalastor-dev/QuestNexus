package com.questnexus.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 25)
    private val panel = Color.rgb(25, 27, 47)
    private val cyan = Color.rgb(0, 229, 255)
    private val purple = Color.rgb(174, 91, 255)
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private var targetIp = "127.0.0.1"
    private var targetPort = 9000
    private val favorites = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showShell("Home")
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float = 16f, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            setPadding(dp(4), dp(7), dp(4), dp(7))
        }
    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; setTextColor(Color.WHITE); setOnClickListener { action() } }
    private fun input(hintText: String, value: String = "") = EditText(this).apply {
        hint = hintText; setSingleLine(true); setText(value); setTextColor(Color.WHITE)
        setHintTextColor(Color.LTGRAY); setPadding(dp(12), dp(8), dp(12), dp(8))
        setBackgroundColor(panel)
    }
    private fun card(title: String, description: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(8), dp(14), dp(8))
            setBackgroundColor(panel)
        }
        box.addView(text(title, 18f, cyan))
        box.addView(text(description, 14f, Color.LTGRAY))
        val params = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        content.addView(box, params)
    }
    private fun showShell(page: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), dp(8))
        }
        root.addView(text("QUEST NEXUS", 25f, cyan).apply { typeface = Typeface.DEFAULT_BOLD })
        root.addView(text("VRChat companion • Android + Quest", 12f, Color.LTGRAY))
        val nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("Home", "OSC", "Favorites", "Friends", "Worlds", "Settings").forEach { item ->
            nav.addView(Button(this).apply {
                text = item; textSize = 10f; setTextColor(if (item == page) cyan else Color.WHITE)
                setPadding(dp(1), 0, dp(1), 0); setOnClickListener { showShell(item) }
            }, LinearLayout.LayoutParams(0, dp(46), 1f))
        }
        root.addView(nav)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, dp(12)) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        when (page) {
            "Home" -> home()
            "OSC" -> osc()
            "Favorites" -> favoritePage()
            "Friends" -> friends()
            "Worlds" -> worlds()
            else -> settings()
        }
    }
    private fun home() {
        card("Welcome to Quest Nexus", "Your cross-device VRChat companion dashboard.")
        card("Connection status", "OSC target: $targetIp:$targetPort")
        content.addView(button("Configure OSC") { showShell("OSC") })
        card("Quick actions", "Use the tabs to manage OSC, favorites, friends, worlds and settings.")
        card("Compatibility", "Designed for Android phones and Meta Quest 2. Install the same APK on either device.")
        card("VRChat integration", "This starter build provides working OSC transmission. Account-backed friend and world browsing will need authenticated API integration.")
    }
    private fun osc() {
        content.addView(text("OSC CONNECTION", 20f, purple))
        val ip = input("Quest IP address", targetIp); content.addView(ip)
        val port = input("OSC port (usually 9000)", targetPort.toString())
        port.inputType = InputType.TYPE_CLASS_NUMBER; content.addView(port)
        content.addView(button("Save connection") {
            val p = port.text.toString().toIntOrNull()
            if (ip.text.isNullOrBlank() || p == null || p !in 1..65535) toast("Enter a valid IP and port.")
            else { targetIp = ip.text.toString().trim(); targetPort = p; toast("OSC target saved."); showShell("OSC") }
        })
        content.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(12)) })
        content.addView(text("PERMANENT CHATBOX", 17f, cyan))
val message = input("Type your VRChat chatbox message")
content.addView(message)

val handler = android.os.Handler(android.os.Looper.getMainLooper())
var running = false

val status = text("Chatbox: OFF", 14f, Color.LTGRAY)
content.addView(status)

val refresh = object : Runnable {
    override fun run() {
        if (!running) return
        sendOsc("/chatbox/input", message.text.toString(), true)
        handler.postDelayed(this, 3000)
    }
}

content.addView(button("START PERMANENT CHATBOX") {
    if (message.text.isNotBlank() && !running) {
        running = true
        status.text = "Chatbox: ACTIVE"
        refresh.run()
    } else if (message.text.isBlank()) {
        toast("Enter a message first.")
    }
})

content.addView(button("STOP CHATBOX") {
    running = false
    handler.removeCallbacks(refresh)
    sendOsc("/chatbox/input", "", true)
    status.text = "Chatbox: OFF"
})

content.addView(text("FLOAT PARAMETER", 17f, cyan))
        val param = input("Parameter name (e.g. Mood)")
        content.addView(param)
        val valueLabel = text("Value: 0.50")
        content.addView(valueLabel)
        val slider = SeekBar(this).apply { max = 100; progress = 50 }
        slider.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) { valueLabel.text = "Value: %.2f".format(progress / 100f) }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {
                if (param.text.isNullOrBlank()) toast("Enter a parameter name.")
                else sendOsc("/avatar/parameters/${param.text}", slider.progress / 100f)
            }
        })
        content.addView(slider)
        content.addView(text("OSC sends UDP packets. For phone-to-Quest use the headset's LAN IP. On-headset testing can use 127.0.0.1.", 13f, Color.LTGRAY))
    }
    private fun favoritePage() {
        content.addView(text("SAVED FAVORITES", 20f, purple))
        if (favorites.isEmpty()) card("No favorites yet", "Add a label below to create a local favorite.")
        favorites.forEach { card(it, "Saved on this device") }
        val name = input("Avatar or world name")
        content.addView(name)
        content.addView(button("Add favorite") {
            val value = name.text.toString().trim()
            if (value.isNotEmpty()) { favorites.add(value); getPreferences(0).edit().putStringSet("favorites", favorites).apply(); showShell("Favorites") }
        })
        content.addView(button("Clear favorites") { favorites.clear(); getPreferences(0).edit().remove("favorites").apply(); showShell("Favorites") })
    }
    private fun friends() {
        card("VRChat Friends", "Friend browsing is not connected yet. This screen is ready for authenticated VRChat API integration.")
        card("Privacy", "Never enter your VRChat password into an unofficial app. Use an official authentication flow when implemented.")
    }
    private fun worlds() {
        card("World discovery", "World search and details will be connected through the VRChat API in a later integration step.")
        card("Saved worlds", "Use Favorites to keep local names while API browsing is being added.")
    }
    private fun settings() {
        card("App settings", "Quest Nexus 1.0.0 • Android / Meta Quest 2")
        content.addView(button("Reset OSC target") { targetIp = "127.0.0.1"; targetPort = 9000; toast("OSC target reset."); showShell("Settings") })
        card("Network tip", "Phone and Quest must be on the same Wi-Fi network. Allow local network access and enable OSC in VRChat.")
        card("Security", "Credentials are not collected or stored by this starter build.")
    }
    private fun sendOsc(address: String, value: Any, extra: Boolean = false) {
        Thread {
            try {
                val host = InetAddress.getByName(targetIp)
                val packetData = if (value is String) oscStringMessage(address, value, extra) else oscFloatMessage(address, (value as Number).toFloat())
                DatagramSocket().use { it.send(DatagramPacket(packetData, packetData.size, host, targetPort)) }
                runOnUiThread { toast("OSC packet sent.") }
            } catch (e: Exception) {
                runOnUiThread { toast("OSC failed: ${e.message}") }
            }
        }.start()
    }
    private fun oscStringMessage(address: String, value: String, extra: Boolean): ByteArray {
        val out = ArrayList<Byte>()
        fun addString(s: String) {
            val b = (s + "\u0000").toByteArray(Charsets.UTF_8)
            out.addAll(b.toList()); while (out.size % 4 != 0) out.add(0)
        }
        addString(address); addString(if (extra) ",sT" else ",s"); addString(value)
        return out.toByteArray()
    }
    private fun oscFloatMessage(address: String, value: Float): ByteArray {
        val out = ArrayList<Byte>()
        fun addString(s: String) {
            val b = (s + "\u0000").toByteArray(Charsets.UTF_8)
            out.addAll(b.toList()); while (out.size % 4 != 0) out.add(0)
        }
        addString(address); addString(",f")
        val bytes = ByteBuffer.allocate(4).order(ByteOrder.BIG_ENDIAN).putFloat(value).array()
        out.addAll(bytes.toList())
        return out.toByteArray()
    }
    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
