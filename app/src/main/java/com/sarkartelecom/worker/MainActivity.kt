package com.sarkartelecom.worker

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val workerUid = "lPXNhS2ixzTgGB2z4s7HjBpChhL2"
    private val databaseUrl = "https://stc-phone-worker-default-rtdb.asia-southeast1.firebasedatabase.app"
    // Add the Firebase Web API key from Firebase Console > Project settings > General.
    private val apiKey = "AIzaSyCBJ0QiaecVxOI9M-5Q8Xf_ak7acRjjRsM"
    private var idToken: String? = null
    private lateinit var status: TextView
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var requestView: TextView
    private lateinit var loginButton: Button
    @Volatile private var polling = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(Color.rgb(16, 21, 34))
        }
        fun label(value: String) = TextView(this).apply {
            text = value; textSize = 16f; setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 12)
        }
        layout.addView(label("SARKAR TELECOM • IMO WORKER"))
        status = label("Firebase Worker Login")
        layout.addView(status)
        email = EditText(this).apply { hint = "Worker email"; setSingleLine() }
        password = EditText(this).apply { hint = "Worker password"; inputType = 129; setSingleLine() }
        layout.addView(email); layout.addView(password)
        loginButton = Button(this).apply {
            text = "Worker Login"
            setOnClickListener { login() }
        }
        layout.addView(loginButton)
        requestView = label("Request-এর অপেক্ষায়")
        layout.addView(requestView)
        layout.addView(label("এই Test build Firebase login ও pending request পড়ার জন্য। IMO-তে স্বয়ংক্রিয়ভাবে ক্লিক/সার্চ করে না।"))
        setContentView(ScrollView(this).apply { addView(layout) })
        if (apiKey.startsWith("REPLACE_")) status.text = "প্রথমে MainActivity.kt-তে Firebase Web API key বসাতে হবে।"
    }

    private fun login() {
        if (apiKey.startsWith("REPLACE_")) {
            status.text = "Firebase Web API key বসানো হয়নি। README দেখুন।"; return
        }
        val body = JSONObject().put("email", email.text.toString().trim())
            .put("password", password.text.toString()).put("returnSecureToken", true)
        status.text = "লগইন হচ্ছে…"
        thread {
            try {
                val result = request("https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey", "POST", body.toString())
                val token = result.optString("idToken")
                val uid = result.optString("localId")
                if (token.isBlank()) throw Exception(result.optString("error", "Login failed"))
                if (uid != workerUid) throw Exception("এই অ্যাকাউন্টটি নির্ধারিত Worker UID নয়।")
                idToken = token
                runOnUiThread {
                    status.text = "Firebase সংযুক্ত • Worker অনুমোদিত"
                    email.visibility = View.GONE; password.visibility = View.GONE; loginButton.visibility = View.GONE
                }
                pollRequests()
            } catch (e: Exception) {
                runOnUiThread { status.text = "Login Error: ${e.message}" }
            }
        }
    }

    private fun pollRequests() {
        if (polling) return
        polling = true
        thread {
            while (polling && idToken != null) {
                try {
                    val url = "$databaseUrl/workerInbox/$workerUid.json?auth=$idToken"
                    val data = request(url, "GET", null)
                    val keys = data.keys()
                    var found = false
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val item = data.optJSONObject(key) ?: continue
                        if (item.optString("status") == "pending") {
                            val summary = "Request ID: $key\nধরন: ${item.optString("type")}\nইনপুট: ${item.optString("target")}\nস্ট্যাটাস: Pending"
                            runOnUiThread { requestView.text = summary }
                            found = true; break
                        }
                    }
                    if (!found) runOnUiThread { requestView.text = "নতুন Request-এর অপেক্ষায়" }
                } catch (e: Exception) {
                    runOnUiThread { status.text = "Firebase: ${e.message}" }
                }
                Thread.sleep(5000)
            }
        }
    }

    private fun request(address: String, method: String, body: String?): JSONObject {
        val conn = URL(address).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 15000; conn.readTimeout = 15000
        if (body != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        val text = stream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val json = JSONObject(text)
        if (json.has("error")) throw Exception(json.optString("error"))
        return json
    }

    override fun onDestroy() {
        polling = false
        super.onDestroy()
    }
}
