package com.example.manajemenkeuangandaninvestasi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

class UbahProfilFragment : Fragment() {

    private lateinit var firstName: EditText
    private lateinit var lastName: EditText
    private lateinit var noTelp: EditText
    private lateinit var jenisKelamin: Spinner
    private lateinit var tglLahir: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_ubah_profil, container, false)

        firstName = view.findViewById(R.id.first_name)
        lastName = view.findViewById(R.id.et_last_name)
        noTelp = view.findViewById(R.id.et_notelp)
        jenisKelamin = view.findViewById(R.id.et_jeniskel)
        tglLahir = view.findViewById(R.id.et_tgllahir)
        val btnUbahProfil : Button = view.findViewById(R.id.btn_ubahprofil)


        btnUbahProfil.setOnClickListener {
            simpanProfil()
        }

        val jeniskelSpinner: Spinner = view.findViewById(R.id.et_jeniskel)

        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.jenis_kelamin,
            R.layout.spinner_editprofil
        ).also { adapter ->
            adapter.setDropDownViewResource(R.layout.spinner_dropdown)
            jeniskelSpinner.adapter = adapter
        }

        return view
    }

    private fun simpanProfil() {
        // Ambil input dari EditText
        val namaDepan = firstName.text.toString()
        val namaBelakang = lastName.text.toString()
        val nomorTelepon = noTelp.text.toString()
        val gender = jenisKelamin.selectedItem.toString()
        val tanggalLahir = tglLahir.text.toString()

        // Validasi input, pastikan tidak ada yang kosong
        if (namaDepan.isEmpty() || namaBelakang.isEmpty() || nomorTelepon.isEmpty() ||
            gender.isEmpty() || tanggalLahir.isEmpty()
        ) {
            Toast.makeText(requireContext(), "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
        } else {
            // Simpan data (contoh menggunakan SharedPreferences atau Database)
            val sharedPreferences = requireActivity().getSharedPreferences("UserProfile", 0)
            val editor = sharedPreferences.edit()
            editor.putString("firstName", namaDepan)
            editor.putString("lastName", namaBelakang)
            editor.putString("phone", nomorTelepon)
            editor.putString("gender", gender)
            editor.putString("birthDate", tanggalLahir)
            editor.apply()

            Toast.makeText(requireContext(), "Profil berhasil diubah!", Toast.LENGTH_SHORT).show()

        }
    }
}


