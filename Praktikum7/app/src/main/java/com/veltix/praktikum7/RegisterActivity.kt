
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
import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etKonfirmasiPassword: EditText

    private lateinit var btnRegister: Button
    private lateinit var btnKembali: Button
    private lateinit var progressRegister: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Menghubungkan komponen XML
        etNama = findViewById(R.id.etNama)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etKonfirmasiPassword =
            findViewById(R.id.etKonfirmasiPassword)

        btnRegister = findViewById(R.id.btnRegister)
        btnKembali = findViewById(R.id.btnKembali)
        progressRegister = findViewById(R.id.progressRegister)

        // Tombol registrasi
        btnRegister.setOnClickListener {
            daftarMember()
        }

        // Tombol kembali
        btnKembali.setOnClickListener {
            finish()
        }
    }

    private fun daftarMember() {

        val nama = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val konfirmasi = etKonfirmasiPassword.text.toString()

        // Validasi semua kolom
        if (nama.isEmpty() ||
            email.isEmpty() ||
            password.isEmpty() ||
            konfirmasi.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Semua kolom harus diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Validasi format email
        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()
        ) {
            etEmail.error = "Format email tidak valid"
            return
        }

        // Validasi password
        if (password != konfirmasi) {
            etKonfirmasiPassword.error =
                "Password tidak sama"
            return
        }

        // Mengambil Owner Service Token
        val token = BuildConfig.OWNER_SERVICE_TOKEN

        if (token.isBlank() ||
            !token.startsWith("rhsvc_")
        ) {
            Toast.makeText(
                this,
                "Service Token Owner belum benar",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Membuat data registrasi
        val request = RegisterRequest(
            name = nama,
            email = email,
            password = password,
            passwordConfirmation = konfirmasi,
            serviceToken = token
        )

        // Menampilkan loading
        progressRegister.visibility = View.VISIBLE
        btnRegister.isEnabled = false

        // Mengirim data registrasi ke API
        AuthApiClient.api.registerMember(request)
            .enqueue(object : Callback<JsonObject> {

                override fun onResponse(
                    call: Call<JsonObject>,
                    response: Response<JsonObject>
                ) {

                    progressRegister.visibility = View.GONE
                    btnRegister.isEnabled = true

                    if (response.isSuccessful) {

                        Log.d(
                            "REGISTER",
                            "Registrasi Member berhasil"
                        )

                        // Pesan registrasi berhasil
                        Toast.makeText(
                            this@RegisterActivity,
                            "Registrasi Member berhasil. Silakan Login.",
                            Toast.LENGTH_LONG
                        ).show()

                        // Membersihkan formulir
                        etNama.text.clear()
                        etEmail.text.clear()
                        etPassword.text.clear()
                        etKonfirmasiPassword.text.clear()

                        // Membuka halaman Login Member
                        val intent = Intent(
                            this@RegisterActivity,
                            LoginActivity::class.java
                        )

                        startActivity(intent)
                        finish()

                    } else {

                        // Mengambil pesan kesalahan server
                        val errorBody =
                            response.errorBody()?.string()

                        Log.e(
                            "REGISTER_ERROR",
                            errorBody ?: "Tidak ada detail error"
                        )

                        Toast.makeText(
                            this@RegisterActivity,
                            "Registrasi gagal: HTTP ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<JsonObject>,
                    t: Throwable
                ) {

                    progressRegister.visibility = View.GONE
                    btnRegister.isEnabled = true

                    Log.e(
                        "REGISTER_ERROR",
                        "Koneksi gagal",
                        t
                    )

                    Toast.makeText(
                        this@RegisterActivity,
                        "Koneksi gagal: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}
