
package com.sarkartelecom.worker

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.*
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : Activity() {

    private val workerUid = "lPXNhS2ixzTgGB2z4s7HjBpChhL2"

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase
    private lateinit var status: TextView
    private lateinit var queue: TextView
    private lateinit var email: EditText
    private lateinit var pass: EditText
    private lateinit var login: Button

    private var listener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance(
            "https://stc-phone-worker-default-rtdb.asia-southeast1.firebasedatabase.app"
        )

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(0xFF101522.toInt())
        }

        fun label(t: String) = TextView(this).apply {
            text = t
            textSize = 16f
            setTextColor(-1)
            setPadding(0, 12, 0, 12)
        }

        box.addView(label("SARKAR TELECOM • IMO Worker Test"))

        status = label("Firebase Worker Login")
        box.addView(status)

        email = EditText(this).apply {
            hint = "Worker Email"
            setSingleLine()
        }
        box.addView(email)

        pass = EditText(this).apply {
            hint = "Worker Password"
            inputType = 129
            setSingleLine()
        }
        box.addView(pass)

        login = Button(this).apply {
            text = "Worker Login"
            setOnClickListener {
                status.text = "লগইন হচ্ছে…"

                auth.signInWithEmailAndPassword(
                    email.text.toString().trim(),
                    pass.text.toString()
                ).addOnSuccessListener {
                    if (it.user?.uid == workerUid) {
                        startQueue()
                    } else {
                        auth.signOut()
                        status.text = "এটি Worker অ্যাকাউন্ট নয়"
                    }
                }.addOnFailureListener {
                    status.text = "Login Error: ${it.message}"
                }
            }
        }
        box.addView(login)

        queue = label("Request-এর অপেক্ষায়")
        box.addView(queue)

        box.addView(
            label(
                "TEST VERSION\n" +
                "Firebase Login ও Request পরীক্ষা করা যাবে।\n" +
                "এই সংস্করণে Accessibility বা IMO Automation নেই।"
            )
        )

        setContentView(ScrollView(this).apply {
            addView(box)
        })

        if (auth.currentUser?.uid == workerUid) {
            startQueue()
        }
    }

    private fun startQueue() {
        status.text = "Firebase সংযুক্ত"

        email.visibility = View.GONE
        pass.visibility = View.GONE
        login.visibility = View.GONE

        val ref = db.getReference("workerInbox").child(workerUid)

        listener?.let {
            ref.removeEventListener(it)
        }

        listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val item = snapshot.children.firstOrNull {
                    it.child("status").getValue(String::class.java) == "pending"
                }

                if (item == null) {
                    queue.text = "নতুন Request-এর অপেক্ষায়"
                } else {
                    queue.text =
                        "Request: ${item.key}\n" +
                        "ধরন: ${item.child("type").getValue(String::class.java)}\n" +
                        "ইনপুট: ${item.child("target").getValue(String::class.java)}\n" +
                        "স্ট্যাটাস: Pending"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                status.text = "Firebase: ${error.message}"
            }
        }

        ref.addValueEventListener(listener!!)
    }

    override fun onDestroy() {
        listener?.let {
            db.getReference("workerInbox")
                .child(workerUid)
                .removeEventListener(it)
        }
        super.onDestroy()
    }
}
