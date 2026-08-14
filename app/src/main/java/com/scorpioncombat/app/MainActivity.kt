package com.scorpioncombat.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val token = Session.getAccess(this)
        if (token == null) {
            // No hay sesión: de vuelta al login.
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        tvResult = findViewById(R.id.tvResult)

        // GET /accounts/me/ -> perfil del usuario logueado
        findViewById<Button>(R.id.btnPerfil).setOnClickListener {
            call("/accounts/me/", token)
        }

        // GET /gyms/ -> catálogo de gyms (nombre de path ajustable si difiere)
        findViewById<Button>(R.id.btnGyms).setOnClickListener {
            call("/gyms/", token)
        }

        // GET /notifications/ -> listado de avisos (nombre de path ajustable si difiere)
        findViewById<Button>(R.id.btnNotifs).setOnClickListener {
            call("/notifications/", token)
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Session.clear(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /** Llama a un endpoint GET autenticado y muestra el JSON formateado. */
    private fun call(path: String, token: String) {
        tvResult.text = "Cargando $path ..."
        Thread {
            try {
                val res = ApiClient.get(path, token)
                val pretty = try {
                    if (res.body.trim().startsWith("[")) {
                        JSONArray(res.body).toString(2)
                    } else {
                        JSONObject(res.body).toString(2)
                    }
                } catch (e: Exception) {
                    res.body
                }
                runOnUiThread {
                    tvResult.text = "GET $path -> ${res.code}\n\n$pretty"
                }
            } catch (e: Exception) {
                runOnUiThread { tvResult.text = "Error de red en $path: ${e.message}" }
            }
        }.start()
    }
}
