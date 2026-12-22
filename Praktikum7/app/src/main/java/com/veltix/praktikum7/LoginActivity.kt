package com.veltix.praktikum7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmailLogin: EditText
    private lateinit var etPasswordLogin: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnKembaliLogin: Button

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        etEmailLogin = findViewById(R.id.etEmailLogin)
        etPasswordLogin = findViewById(R.id.etPasswordLogin)
        btnLogin = findViewById(R.id.btnLogin)
        btnKembaliLogin = findViewById(R.id.btnKembaliLogin)

        btnLogin.setOnClickListener {
            loginMember()
        }

        btnKembaliLogin.setOnClickListener {
            finish()
        }
    }

    private fun loginMember() {
        val email = etEmailLogin.text.toString().trim()
        val password = etPasswordLogin.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                this,
                "Email dan password harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnLogin.isEnabled = false

        AuthApiClient.api.loginMember(
            LoginRequest(
                email = email,
                password = password
            )
        ).enqueue(object : Callback<com.google.gson.JsonObject> {

            override fun onResponse(
                call: Call<com.google.gson.JsonObject>,
                response: Response<com.google.gson.JsonObject>
            ) {
                btnLogin.isEnabled = true

                if (response.isSuccessful) {
                    val hasil = response.body()

                    if (hasil == null) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Respons login dari server kosong",
                            Toast.LENGTH_LONG
                        ).show()
                        return
                    }

                    Log.d("LOGIN_RESPONSE", hasil.toString())

                    val memberToken = cariNilaiJson(
                        hasil,
                        listOf(
                            "member_token",
                            "access_token",
                            "token"
                        )
                    )

                    if (memberToken.isNullOrBlank()) {
                        Toast.makeText(
                            this@LoginActivity,
                            "Login diterima server, tetapi token belum ditemukan. Periksa Logcat.",
                            Toast.LENGTH_LONG
                        ).show()
                        return
                    }

                    val namaMember = cariNilaiJson(
                        hasil,
                        listOf("member_name", "name")
                    ) ?: email

                    sessionManager.saveSession(
                        namaMember,
                        memberToken
                    )

                    Toast.makeText(
                        this@LoginActivity,
                        "Login berhasil. Selamat datang, $namaMember",
                        Toast.LENGTH_LONG
                    ).show()

                    val intent = Intent(
                        this@LoginActivity,
                        MainActivity::class.java
                    )

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()

                } else {
                    val pesanError = response.errorBody()?.string()

                    Log.e(
                        "LOGIN_ERROR",
                        pesanError ?: "Tidak ada detail error"
                    )

                    Toast.makeText(
                        this@LoginActivity,
                        "Login gagal: HTTP ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<com.google.gson.JsonObject>,
                t: Throwable
            ) {
                btnLogin.isEnabled = true

                Log.e("LOGIN_ERROR", "Koneksi gagal", t)

                Toast.makeText(
                    this@LoginActivity,
                    "Koneksi gagal: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun cariNilaiJson(
        element: JsonElement?,
        namaKunci: List<String>
    ): String? {
        if (element == null || element.isJsonNull) {
            return null
        }

        if (element.isJsonObject) {
            val objek = element.asJsonObject

            for (kunci in namaKunci) {
                val nilai = objek.get(kunci)

                if (nilai != null &&
                    nilai.isJsonPrimitive &&
                    nilai.asJsonPrimitive.isString
                ) {
                    return nilai.asString
                }
            }

            for ((_, nilai) in objek.entrySet()) {
                val hasil = cariNilaiJson(nilai, namaKunci)
                if (!hasil.isNullOrBlank()) {
                    return hasil
                }
            }
        }

        if (element.isJsonArray) {
            for (nilai in element.asJsonArray) {
                val hasil = cariNilaiJson(nilai, namaKunci)
                if (!hasil.isNullOrBlank()) {
                    return hasil
                }
            }
        }

        return null
    }
}
