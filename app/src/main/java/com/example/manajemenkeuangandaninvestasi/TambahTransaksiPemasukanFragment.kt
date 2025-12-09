package com.example.manajemenkeuangandaninvestasi

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahTransaksiPemasukanFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var etTanggal: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tambah_transaksi_pemasukan, container, false)

        database = FirebaseDatabase.getInstance().getReference("transaksi pemasukan")

        etTanggal = view.findViewById(R.id.et_tanggal)
        val etJumlah: EditText = view.findViewById(R.id.et_jumlah)
        val etKeterangan: EditText = view.findViewById(R.id.et_keterangan)
        val btnTambahPemasukan: Button = view.findViewById(R.id.button_tambahpem)
        val tvPengeluaran: TextView = view.findViewById(R.id.tv_pengeluaran)

        tvPengeluaran.setOnClickListener {
            findNavController().navigate(R.id.action_to_pengeluaran)
        }

        etTanggal.setOnClickListener {
            showDatePickerDialog()
        }

        btnTambahPemasukan.setOnClickListener {
            val tanggal = etTanggal.text.toString().trim()
            val jumlah = etJumlah.text.toString().trim()
            val keterangan = etKeterangan.text.toString().trim()

            if (tanggal.isEmpty() || jumlah.isEmpty() || keterangan.isEmpty()) {
                Toast.makeText(requireContext(), "Ada Data Yang Masih Kosong!!", Toast.LENGTH_SHORT).show()
            } else {
                val pemasukanId = database.push().key ?: return@setOnClickListener
                val pemasukan = Pemasukan(tanggal, jumlah, keterangan)

                database.child(pemasukanId).setValue(pemasukan).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(requireContext(), "Transaksi Berhasil Ditambahkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Gagal Menambahkan Transaksi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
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

data class Pemasukan(val tanggal: String, val jumlah: String, val keterangan: String)
