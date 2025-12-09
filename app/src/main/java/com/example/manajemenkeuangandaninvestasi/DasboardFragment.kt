package com.example.manajemenkeuangandaninvestasi

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

import java.text.NumberFormat
import java.util.Locale

class DasboardFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var databasepeng: DatabaseReference
    private lateinit var tvTotalPemasukan: TextView
    private lateinit var tvTotalPengeluaran: TextView
    private lateinit var tvTotalSaldo: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RiwayatAdapter
    private lateinit var pemasukanDatabase: DatabaseReference
    private lateinit var pengeluaranDatabase: DatabaseReference
    private val riwayatList = mutableListOf<Riwayat>()
    private val isPemasukanList = mutableListOf<Boolean>()
    private val tempRiwayatList = mutableListOf<Riwayat>()
    private val tempIsPemasukanList = mutableListOf<Boolean>()


    private var totalPendapatan: Int = 0
    private var totalPengeluaran: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dasboard, container, false)

        tvTotalPemasukan = view.findViewById(R.id.totalpemasukan)
        tvTotalPengeluaran = view.findViewById(R.id.totalpengeluaran)
        tvTotalSaldo = view.findViewById(R.id.totalsaldo) // Tambahkan TextView untuk saldo
        database = FirebaseDatabase.getInstance().getReference("transaksi pemasukan")
        databasepeng = FirebaseDatabase.getInstance().getReference("transaksi pengeluaran")

        getTotalPendapatan()
        getTotalPengeluaran()

        recyclerView = view.findViewById(R.id.list_riwayat)
        recyclerView.layoutManager = LinearLayoutManager(context)

        // Inisialisasi adapter dengan riwayatList dan isPemasukanList kosong
        adapter = RiwayatAdapter(riwayatList, isPemasukanList)
        recyclerView.adapter = adapter

        // Inisialisasi Firebase Database Reference
        pemasukanDatabase = FirebaseDatabase.getInstance().getReference("transaksi pemasukan")
        pengeluaranDatabase = FirebaseDatabase.getInstance().getReference("transaksi pengeluaran")

        // Ambil data dari Firebase
        getPemasukanData()
//        getPengeluaranData()

        return view
    }

    fun parseTanggal(tanggalStr: String): Date? {
        val format = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")) // Format sesuai dengan tanggal di Firebase
        return try {
            format.parse(tanggalStr) // Konversi string menjadi Date
        } catch (e: Exception) {
            null // Kembalikan null jika terjadi error saat parsing
        }
    }


    private fun getTotalPendapatan() {
        database.get().addOnSuccessListener { snapshot ->
            var totalPendapatanLocal = 0

            for (data in snapshot.children) {
                // Coba ambil nilai sebagai String dan konversi ke Int
                val jumlahStr = data.child("jumlah").getValue(String::class.java) ?: "0"
                try {
                    val jumlah = jumlahStr.toInt() // Konversi String ke Int
                    totalPendapatanLocal += jumlah
                } catch (e: NumberFormatException) {
                    Log.e("DataFormatError", "Gagal mengonversi nilai ke Int: $jumlahStr")
                }
            }

            totalPendapatan = totalPendapatanLocal
            // Set total pendapatan ke TextView dengan format rupiah
            tvTotalPemasukan.text = formatRupiah(totalPendapatan)
            Log.d("PendapatanData", "Total Pendapatan: Rp $totalPendapatan")

            // Cek apakah total pengeluaran sudah tersedia dan hitung saldo
            hitungSaldo()
        }.addOnFailureListener { exception ->
            Log.e("FirebaseError", "Error: ${exception.message}")
            Toast.makeText(requireContext(), "Gagal mengambil data pendapatan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getTotalPengeluaran() {
        databasepeng.get().addOnSuccessListener { snapshot ->
            var totalPengeluaranLocal = 0

            for (data in snapshot.children) {
                // Coba ambil nilai sebagai String dan konversi ke Int
                val jumlahStr = data.child("jumlah").getValue(String::class.java) ?: "0"
                try {
                    val jumlah = jumlahStr.toInt() // Konversi String ke Int
                    totalPengeluaranLocal += jumlah
                } catch (e: NumberFormatException) {
                    Log.e("DataFormatError", "Gagal mengonversi nilai ke Int: $jumlahStr")
                }
            }

            totalPengeluaran = totalPengeluaranLocal
            // Set total pengeluaran ke TextView dengan format rupiah
            tvTotalPengeluaran.text = formatRupiah(totalPengeluaran)
            Log.d("PengeluaranData", "Total Pengeluaran: Rp $totalPengeluaran")

            // Cek apakah total pendapatan sudah tersedia dan hitung saldo
            hitungSaldo()
        }.addOnFailureListener { exception ->
            Log.e("FirebaseError", "Error: ${exception.message}")
            Toast.makeText(requireContext(), "Gagal mengambil data pengeluaran", Toast.LENGTH_SHORT).show()
        }
    }

    // Fungsi untuk menghitung dan menampilkan total saldo
    private fun hitungSaldo() {
        // Pastikan kedua nilai pendapatan dan pengeluaran sudah diambil
        if (totalPendapatan != 0 || totalPengeluaran != 0) {
            val totalSaldo = totalPendapatan - totalPengeluaran
            tvTotalSaldo.text = formatRupiah(totalSaldo)
            Log.d("SaldoData", "Total Saldo: Rp $totalSaldo")
        }
    }

    // Fungsi untuk memformat angka ke format rupiah
    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID") // Menggunakan Locale untuk Indonesia
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0 // Menghilangkan angka desimal
        return formatRupiah.format(number).replace("Rp", "Rp. ")
    }

    private fun getPemasukanData() {
        pemasukanDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tempRiwayatList.clear()
                tempIsPemasukanList.clear()

                for (data in snapshot.children) {
                    val riwayat = data.getValue(Riwayat::class.java)
                    if (riwayat != null) {
                        tempRiwayatList.add(riwayat)
                        tempIsPemasukanList.add(true)
                    }
                }

                // Setelah pemasukan, lanjut ambil pengeluaran
                getPengeluaranData()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Gagal mengambil data pemasukan", Toast.LENGTH_SHORT).show()
            }
        })
    }


    // Mengambil data pengeluaran dari Firebase
    private fun getPengeluaranData() {
        pengeluaranDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (data in snapshot.children) {
                    val pengeluaran = data.getValue(Riwayat::class.java)
                    if (pengeluaran != null) {
                        tempRiwayatList.add(pengeluaran)
                        tempIsPemasukanList.add(false)
                    }
                }

                // Gabungkan dan urutkan kedua list berdasarkan tanggal
                val gabungan = tempRiwayatList.zip(tempIsPemasukanList)
                    .sortedByDescending { (riwayat, _) ->
                        parseTanggal(riwayat.tanggal)
                    }

                riwayatList.clear()
                isPemasukanList.clear()

                for ((riwayat, isPemasukan) in gabungan) {
                    riwayatList.add(riwayat)
                    isPemasukanList.add(isPemasukan)
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Gagal mengambil data pengeluaran", Toast.LENGTH_SHORT).show()
            }
        })
    }

}


