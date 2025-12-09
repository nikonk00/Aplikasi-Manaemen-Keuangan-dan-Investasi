package com.example.manajemenkeuangandaninvestasi

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class TambahTransaksiPengeluaranFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var etTanggal: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tambah_transaksi_pengeluaran, container, false)

        val tvPemasukan = view.findViewById<TextView>(R.id.tv_pemasukan)

        database = FirebaseDatabase.getInstance().getReference("transaksi pengeluaran")

        etTanggal = view.findViewById(R.id.et_tanggal)
        val etJumlah: EditText = view.findViewById(R.id.et_jumlah)
        val etKeterangan: EditText = view.findViewById(R.id.et_keterangan)
        val btnTambahPengeluaran: Button = view.findViewById(R.id.btn_tambahpeng)
        val etKategori : Spinner = view.findViewById(R.id.et_kategori)

        tvPemasukan.setOnClickListener {
            findNavController().navigate(R.id.action_to_pemasukan)
        }

        etTanggal.setOnClickListener {
            showDatePickerDialog()
        }


        btnTambahPengeluaran.setOnClickListener {
            val tanggal = etTanggal.text.toString().trim()
            val jumlah = etJumlah.text.toString().trim()
            val keterangan = etKeterangan.text.toString().trim()
            val kategori = etKategori.selectedItem.toString().trim()

            if (tanggal.isEmpty() || jumlah.isEmpty() || keterangan.isEmpty() || kategori.isEmpty()) {
                Toast.makeText(requireContext(), "Ada Data Yang Masih Kosong!!", Toast.LENGTH_SHORT).show()
            } else {
                val pengeluaranId = database.push().key ?: return@setOnClickListener
                val pengeluaran = Pengeluaran(tanggal, jumlah, keterangan, kategori)

                database.child(pengeluaranId).setValue(pengeluaran).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(requireContext(), "Transaksi Berhasil Ditambahkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Gagal Menambahkan Transaksi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        // Inisialisasi Spinner
        val kategoriSpinner: Spinner = view.findViewById(R.id.et_kategori)

        // Membuat adapter untuk spinner menggunakan array kategori dari resources
        ArrayAdapter.createFromResource(
            requireContext(), // Mengambil konteks dari fragment
            R.array.kategori_options,
            R.layout.spinner_item
        ).also { adapter ->
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            adapter.setDropDownViewResource(R.layout.spinner_dropdown)
            kategoriSpinner.adapter = adapter
        }

        return view
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                etTanggal.setText(format.format(selectedDate.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
}

data class Pengeluaran(val tanggal: String, val jumlah: String, val keterangan: String, val kategori: String)
