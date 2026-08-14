package com.scorpioncombat.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val username = etUsername.text.toString()
            val password = etPassword.text.toString()
            tvStatus.text = "Conectando..."

            Thread {
                try {
                    val body = JSONObject()
                        .put("username", username)
                        .put("password", password)

                    // Endpoint: POST /api/accounts/login/
                    val res = ApiClient.post("/api/accounts/login/", body)

                    runOnUiThread {
                        if (res.code in 200..299) {
                            val json = JSONObject(res.body)
                            // Ajusta estos nombres si tu backend usa otros
                            // (revisa /api/docs/). Comunes: "access"/"refresh".
                            val access = json.optString("access", json.optString("token", ""))
                            val refresh = json.optString("refresh", null)

                            if (access.isNotEmpty()) {
                                Session.save(this, access, refresh)
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                tvStatus.text = "Login OK pero no se encontró 'access' en la respuesta:\n${res.body}"
                            }
                        } else {
                            tvStatus.text = "Error ${res.code}: ${res.body}"
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread { tvStatus.text = "Error de red: ${e.message}" }
                }
            }.start()
        }

        findViewById<Button>(R.id.btnGoRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
