package com.example.manajemenkeuangandaninvestasi

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.*

class PortofolioFragment : Fragment() {

    private lateinit var sahamAdapter: PortofolioAdapter
    private lateinit var cryptoAdapter: PortofolioAdapter
    private lateinit var emasAdapter: PortofolioAdapter

    private lateinit var db: DatabaseReference
    private lateinit var tvTotalPortofolio: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_portofolio, container, false)

        db = FirebaseDatabase.getInstance().getReference("transaksi portofolio")

        val tbhtransaksi = view.findViewById<Button>(R.id.button_tambahtransaksi)
        val rvSaham = view.findViewById<RecyclerView>(R.id.rvsaham)
        val rvCrypto = view.findViewById<RecyclerView>(R.id.rvcrypto)
        val rvEmas = view.findViewById<RecyclerView>(R.id.rvemas)
        tvTotalPortofolio = view.findViewById(R.id.tv_total_portofolio)

        sahamAdapter = PortofolioAdapter(mutableListOf(), PortofolioAdapter.TYPE_SAHAM)
        cryptoAdapter = PortofolioAdapter(mutableListOf(), PortofolioAdapter.TYPE_CRYPTO)
        emasAdapter = PortofolioAdapter(mutableListOf(), PortofolioAdapter.TYPE_EMAS)

        rvSaham.adapter = sahamAdapter
        rvCrypto.adapter = cryptoAdapter
        rvEmas.adapter = emasAdapter

        rvSaham.layoutManager = LinearLayoutManager(requireContext())
        rvCrypto.layoutManager = LinearLayoutManager(requireContext())
        rvEmas.layoutManager = LinearLayoutManager(requireContext())

        // Listener klik panjang untuk menghapus item
        sahamAdapter.onItemLongClick = { transaction ->
            showDeleteConfirmationDialog(transaction, sahamAdapter)
        }

        cryptoAdapter.onItemLongClick = { transaction ->
            showDeleteConfirmationDialog(transaction, cryptoAdapter)
        }

        emasAdapter.onItemLongClick = { transaction ->
            showDeleteConfirmationDialog(transaction, emasAdapter)
        }

        // Load Data from Firebase
        loadPortfolioData()

        tbhtransaksi.setOnClickListener {
            findNavController().navigate(R.id.action_to_tambahtransaksiportofolio)
        }

        return view
    }

    private fun loadPortfolioData() {
        db.get().addOnSuccessListener { dataSnapshot ->
            if (dataSnapshot.exists()) {
                Log.d("FirebaseData", "Data exists: ${dataSnapshot.value}")

                val sahamList = mutableListOf<TransaksiPortofolio>()
                val cryptoList = mutableListOf<TransaksiPortofolio>()
                val emasList = mutableListOf<TransaksiPortofolio>()

                for (snapshot in dataSnapshot.children) {
                    val transaction = snapshot.getValue(TransaksiPortofolio::class.java)
                    if (transaction != null) {
                        Log.d("FirebaseData", "Transaction: $transaction")

                        when (transaction.jenis) {
                            "Saham" -> sahamList.add(transaction)
                            "Crypto" -> cryptoList.add(transaction)
                            "Emas" -> emasList.add(transaction)
                            else -> Log.w("Portfolio", "Unknown transaction type: ${transaction.jenis}")
                        }
                    }
                }

                sahamAdapter.updateData(sahamList)
                cryptoAdapter.updateData(cryptoList)
                emasAdapter.updateData(emasList)

                updateTotalPortofolio()
            } else {
                Log.d("FirebaseData", "No data found")
            }
        }.addOnFailureListener { exception ->
            Log.e("Firebase", "Error fetching data", exception)
        }
    }

    private fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        format.maximumFractionDigits = 0
        return format.format(amount).replace("Rp", "Rp. ")
    }

    private fun updateTotalPortofolio() {
        val totalSaham = sahamAdapter.getTotalHoldingValue()
        val totalCrypto = cryptoAdapter.getTotalHoldingValue()
        val totalEmas = emasAdapter.getTotalHoldingValue()

        val totalPortofolio = totalSaham + totalCrypto + totalEmas
        val formattedTotal = formatRupiah(totalPortofolio.toDouble())

        tvTotalPortofolio.text = "$formattedTotal"
    }

    private fun showDeleteConfirmationDialog(
        transaction: TransaksiPortofolio,
        adapter: PortofolioAdapter
    ) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Hapus Investasi")
        builder.setMessage("Apakah Anda yakin ingin menghapus investasi ini?")
        builder.setPositiveButton("Ya") { _, _ ->
            adapter.updateData(adapter.transaksi.filter { it != transaction })
            updateTotalPortofolio()
        }
        builder.setNegativeButton("Tidak", null)
        builder.show()
    }
}
