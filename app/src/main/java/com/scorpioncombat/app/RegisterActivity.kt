package com.scorpioncombat.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            tvStatus.text = "Enviando..."

            Thread {
                try {
                    val body = JSONObject()
                        .put("username", etUsername.text.toString())
                        .put("email", etEmail.text.toString())
                        .put("password", etPassword.text.toString())

                    // OJO: el README del backend NO documenta el path exacto de
                    // registro. "/accounts/register/" es la suposición más
                    // probable dado que login/me viven bajo /accounts/.
                    // Verifica el path real en http://localhost:8000/api/docs/
                    // y cámbialo aquí si hace falta.
                    val res = ApiClient.post("/accounts/register/", body)

                    runOnUiThread {
                        if (res.code in 200..299) {
                            tvStatus.setTextColor(0xFF2E7D32.toInt())
                            tvStatus.text = "Cuenta creada. Ya puedes iniciar sesión."
                        } else {
                            tvStatus.setTextColor(0xFFCC0000.toInt())
                            tvStatus.text = "Error ${res.code}: ${res.body}"
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread { tvStatus.text = "Error de red: ${e.message}" }
                }
            }.start()
        }
    }
}
