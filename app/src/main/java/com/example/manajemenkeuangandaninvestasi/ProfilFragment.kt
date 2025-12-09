package com.example.manajemenkeuangandaninvestasi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class ProfilFragment : Fragment() {

    private lateinit var tvNama: TextView
    private lateinit var tvNomor: TextView
    private lateinit var tvJenisKelamin: TextView
    private lateinit var tvTglLahir: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnUbahProfil: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profil, container, false)

        // Inisialisasi View
        tvNama = view.findViewById(R.id.tv_nama)
        tvNomor = view.findViewById(R.id.tv_nomor)
        tvJenisKelamin = view.findViewById(R.id.tv_jeniskelamin)
        tvTglLahir = view.findViewById(R.id.tv_tanggallahir)
        tvEmail = view.findViewById(R.id.tv_email)
        btnUbahProfil = view.findViewById(R.id.button_profil)

        loadDataProfil()

        btnUbahProfil.setOnClickListener {
            findNavController().navigate(R.id.action_to_ubahprofil)
        }

        return view
    }

    private fun loadDataProfil() {
        val sharedPreferences = requireActivity().getSharedPreferences("UserProfile", 0)

        // Ambil data dari SharedPreferences
        val firstName = sharedPreferences.getString("firstName", "Niko")
        val lastName = sharedPreferences.getString("lastName", "Fernanda")
        val phone = sharedPreferences.getString("phone", "No Telepon")
        val gender = sharedPreferences.getString("gender", "Jenis Kelamin")
        val birthDate = sharedPreferences.getString("birthDate", "Tanggal Lahir")
        val email = sharedPreferences.getString("email", "Email") // Ambil email dari SharedPreferences

        // Tampilkan data di TextView
        tvNama.text = "$firstName $lastName"
        tvNomor.text = phone
        tvJenisKelamin.text = gender
        tvTglLahir.text = birthDate
        tvEmail.text = email // Set email ke TextView
    }
}
