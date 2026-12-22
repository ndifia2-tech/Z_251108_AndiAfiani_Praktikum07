
package com.veltix.praktikum7

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvMemberSession: TextView

    private lateinit var btnLoad: Button
    private lateinit var btnNext: Button
    private lateinit var btnRegister: Button
    private lateinit var btnLogout: Button

    private lateinit var listFilm: ListView

    private val films = mutableListOf<Film>()

    private var request: Call<ApiResponse<FilmListData>>? = null

    private var offset = 0
    private var total = 0
    private var endReached = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d("MainActivity", "Halaman utama berhasil dibuka")

        // Mengambil data sesi Member
        val sessionManager = SessionManager(this)

        // Menghubungkan komponen XML
        tvMemberSession = findViewById(R.id.tvMemberSession)
        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        btnLoad = findViewById(R.id.btnLoad)
        btnNext = findViewById(R.id.btnNext)
        btnRegister = findViewById(R.id.btnRegister)
        btnLogout = findViewById(R.id.btnLogout)
        listFilm = findViewById(R.id.listFilm)

        // Menampilkan nama Member
        val namaMember = sessionManager.getMemberName()

        tvMemberSession.text =
            "Member: ${namaMember ?: "Tidak diketahui"}"

        // Membuat adapter film
        adapter = FilmAdapter(this, films)
        listFilm.adapter = adapter

        // Klik daftar film untuk membuka detail
        listFilm.setOnItemClickListener { _, _, position, _ ->

            val intent = Intent(
                this,
                DetailActivity::class.java
            )

            intent.putExtra(
                DetailActivity.EXTRA_ID,
                films[position].id
            )

            startActivity(intent)
        }

        // Tombol muat ulang
        btnLoad.setOnClickListener {
            loadFilms(0)
        }

        // Tombol halaman berikutnya
        btnNext.setOnClickListener {
            if (!endReached && offset + LIMIT < total) {
                loadFilms(offset + LIMIT)
            }
        }

        // Tombol registrasi Member
        btnRegister.setOnClickListener {
            val intent = Intent(
                this,
                RegisterActivity::class.java
            )
            startActivity(intent)
        }

        // Tombol Logout Member
        btnLogout.setOnClickListener {

            // Menghapus sesi Member
            sessionManager.clearSession()

            // Kembali ke halaman Login
            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }

        // Memuat data film saat halaman dibuka
        loadFilms(0)
    }

    private fun loadFilms(targetOffset: Int) {

        request?.cancel()

        setLoading(true)
        tvStatus.text = "Memuat data film..."

        val apiCall = ApiClient.filmApi.getFilms(
            LIMIT,
            targetOffset
        )

        request = apiCall

        apiCall.enqueue(object :
            Callback<ApiResponse<FilmListData>> {

            override fun onResponse(
                call: Call<ApiResponse<FilmListData>>,
                response: Response<ApiResponse<FilmListData>>
            ) {

                if (isFinishing || isDestroyed) return

                val payLoad = response.body()?.data

                if (!response.isSuccessful || payLoad == null) {
                    setLoading(false)
                    tvStatus.text =
                        "Gagal memuat daftar (kode ${response.code()})"
                    return
                }

                total = payLoad.total

                if (payLoad.items.isEmpty()) {

                    endReached = true
                    setLoading(false)

                    tvStatus.text = if (films.isEmpty()) {
                        "Belum ada film"
                    } else {
                        "Tidak ada data lagi"
                    }

                    return
                }

                endReached = false
                offset = targetOffset

                films.clear()
                films.addAll(payLoad.items)

                adapter.notifyDataSetChanged()

                val page = offset / LIMIT + 1
                val totalPages = (total + LIMIT - 1) / LIMIT

                tvStatus.text =
                    "Halaman $page dari $totalPages | " +
                            "Menampilkan ${films.size} dari $total film"

                setLoading(false)
            }

            override fun onFailure(
                call: Call<ApiResponse<FilmListData>>,
                t: Throwable
            ) {

                if (call.isCanceled || isFinishing || isDestroyed) {
                    return
                }

                setLoading(false)

                tvStatus.text =
                    "Tidak dapat terhubung ke server"

                Log.e("Film", "Gagal memuat daftar", t)
            }
        })
    }

    private fun setLoading(loading: Boolean) {

        progress.visibility = if (loading) {
            View.VISIBLE
        } else {
            View.GONE
        }

        btnLoad.isEnabled = !loading

        btnNext.isEnabled =
            !loading && !endReached && offset + LIMIT < total
    }

    override fun onDestroy() {
        request?.cancel()
        request = null
        super.onDestroy()
    }

    companion object {
        private const val LIMIT = 20
    }
}
