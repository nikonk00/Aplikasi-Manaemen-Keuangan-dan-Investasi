package com.example.manajemenkeuangandaninvestasi

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class tambahTransaksiPortofolioFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var etTanggal: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tambah_transaksi_portofolio, container, false)

        database = FirebaseDatabase.getInstance().getReference("transaksi portofolio")

        etTanggal = view.findViewById(R.id.et_tanggal)
        val etJenis: Spinner = view.findViewById(R.id.et_jenis)
        val etNama: Spinner = view.findViewById(R.id.et_nama)
        val etHarga: EditText = view.findViewById(R.id.et_harga)
        val etJumlah: EditText = view.findViewById(R.id.et_jumlah)
        val btnTambahPortofolio: Button = view.findViewById(R.id.btn_tambahpor)

        etTanggal.setOnClickListener {
            showDatePickerDialog()
        }

        btnTambahPortofolio.setOnClickListener {
            val tanggal = etTanggal.text.toString().trim()
            val jenis = etJenis.selectedItem.toString().trim()
            val nama = etNama.selectedItem.toString().trim()
            val harga = etHarga.text.toString().trim()
            val jumlah = etJumlah.text.toString().trim()

            if (tanggal.isEmpty() || jenis.isEmpty() || nama.isEmpty() || harga.isEmpty() || jumlah.isEmpty()) {
                Toast.makeText(requireContext(), "Ada Data Yang Masih Kosong!!", Toast.LENGTH_SHORT).show()
            } else {
                val portofolioId = database.push().key ?: return@setOnClickListener
                val portofolio = Portofolio(tanggal, jenis, nama, harga, jumlah)

                database.child(portofolioId).setValue(portofolio).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(requireContext(), "Transaksi Berhasil Ditambahkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Gagal Menambahkan Transaksi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        val jenisSpinner: Spinner = view.findViewById(R.id.et_jenis)
        val namaAsetSpinner: Spinner = view.findViewById(R.id.et_nama)

        // Adapter untuk Spinner jenis investasi
        val jenisAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.jenis_options,
            R.layout.spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(R.layout.spinner_dropdown)
        }
        jenisSpinner.adapter = jenisAdapter

        // Listener untuk perubahan jenis investasi
        jenisSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedJenis = parent.getItemAtPosition(position).toString()

                // Tentukan array aset berdasarkan jenis investasi
                val asetArrayId = when (selectedJenis) {
                    "Saham" -> R.array.saham_options
                    "Crypto" -> R.array.crypto_options
                    "Emas" -> R.array.emas_options
                    else -> R.array.saham_options
                }

                // Adapter untuk Spinner nama aset
                val asetAdapter = ArrayAdapter.createFromResource(
                    requireContext(),
                    asetArrayId,
                    R.layout.spinner_item
                ).also { adapter ->
                    adapter.setDropDownViewResource(R.layout.spinner_dropdown)
                }
                namaAsetSpinner.adapter = asetAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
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

data class Portofolio(val tanggal: String, val jenis: String, val nama: String, val harga: String, val jumlah: String)
