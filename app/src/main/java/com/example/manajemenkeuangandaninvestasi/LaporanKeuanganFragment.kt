package com.example.manajemenkeuangandaninvestasi

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.firebase.database.*

class LaporanKeuanganFragment : Fragment() {

    private lateinit var pieChart1: PieChart
    private lateinit var legendContainer1: LinearLayout
    private lateinit var pieChart2: PieChart
    private lateinit var legendContainer2: LinearLayout

    private lateinit var database: FirebaseDatabase
    private var totalPemasukan = 0f
    private var totalPengeluaran = 0f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_laporan_keuangan, container, false)

        database = FirebaseDatabase.getInstance()

        // Donut Chart 1
        pieChart1 = view.findViewById(R.id.donutChart)
        legendContainer1 = view.findViewById(R.id.legendContainer)
        setupPieChart(pieChart1)
        loadFirebaseDataForChart1()

        // Donut Chart 2 (tidak diubah)
        pieChart2 = view.findViewById(R.id.donutChart2)
        legendContainer2 = view.findViewById(R.id.legendContainer2)
        setupPieChart(pieChart2)
        loadPieChartData2()

        val tvInvestasi: TextView = view.findViewById(R.id.tv_investasi)
        tvInvestasi.setOnClickListener {
            findNavController().navigate(R.id.action_to_laporaninvestasi)
        }

        return view
    }

    private fun setupPieChart(pieChart: PieChart) {
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleRadius(55f)
        pieChart.holeRadius = 50f
        pieChart.setUsePercentValues(true)
        pieChart.setEntryLabelColor(Color.TRANSPARENT)
        pieChart.description.isEnabled = false

        val l: Legend = pieChart.legend
        l.isEnabled = false
    }

    private fun loadFirebaseDataForChart1() {
        val pemasukanRef = database.getReference("transaksi pemasukan")
        val pengeluaranRef = database.getReference("transaksi pengeluaran")

        pemasukanRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (data in snapshot.children) {
                    val jumlahStr = data.child("jumlah").getValue(String::class.java) ?: "0"
                    val jumlah = jumlahStr.toFloatOrNull() ?: 0f  // Konversi String ke Float
                    totalPemasukan += jumlah
                }
                // Setelah pemasukan selesai, lanjutkan ke pengeluaran
                loadPengeluaranData(pengeluaranRef)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to load pemasukan: ${error.message}")
            }
        })
    }

    private fun loadPengeluaranData(pengeluaranRef: DatabaseReference) {
        pengeluaranRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (data in snapshot.children) {
                    val jumlahStr = data.child("jumlah").getValue(String::class.java) ?: "0"
                    val jumlah = jumlahStr.toFloatOrNull() ?: 0f  // Konversi String ke Float
                    totalPengeluaran += jumlah
                }
                // Setelah kedua data selesai diambil, hitung dan tampilkan chart
                updatePieChart1()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to load pengeluaran: ${error.message}")
            }
        })
    }


    private fun updatePieChart1() {
        val totalTabungan = totalPemasukan - totalPengeluaran

        val categories = listOf("Pemasukan", "Pengeluaran", "Tabungan")
        val percentages = listOf(totalPemasukan, totalPengeluaran, totalTabungan)

        // Hitung total untuk menghitung persentase
        val total = totalPemasukan + totalPengeluaran + totalTabungan

        val entries = ArrayList<PieEntry>()
        for (i in categories.indices) {
            val percentage = if (total > 0) (percentages[i] / total) * 100 else 0f // Menghindari pembagian dengan 0
            entries.add(PieEntry(percentage, categories[i]))
        }

        val dataSet = PieDataSet(entries, "")
        val colors = ColorTemplate.MATERIAL_COLORS.toList()
        dataSet.colors = colors
        dataSet.sliceSpace = 5f
        dataSet.selectionShift = 10f

        val data = PieData(dataSet)
        data.setDrawValues(true)
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.BLACK)
        data.setValueFormatter(PercentFormatter(pieChart1))

        pieChart1.data = data
        pieChart1.invalidate()

        // Menampilkan legend dengan persentase
        setCustomLegend(legendContainer1, categories, percentages.map { (it / total) * 100 }, colors)
    }

    private fun loadPieChartData2() {
        val pengeluaranRef = database.getReference("transaksi pengeluaran")

        pengeluaranRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var totalKebutuhan = 0f
                var totalKeinginan = 0f
                var totalInvestasi = 0f

                // Menghitung total pengeluaran berdasarkan kategori
                for (data in snapshot.children) {
                    val jumlahStr = data.child("jumlah").getValue(String::class.java) ?: "0"
                    val jumlah = jumlahStr.toFloatOrNull() ?: 0f  // Konversi String ke Float

                    // Ambil kategori
                    val kategori = data.child("kategori").getValue(String::class.java) ?: ""

                    when (kategori) {
                        "Kebutuhan" -> totalKebutuhan += jumlah
                        "Keinginan" -> totalKeinginan += jumlah
                        "Investasi" -> totalInvestasi += jumlah
                    }
                }

                // Hitung total pengeluaran untuk persentase
                val totalPengeluaran = totalKebutuhan + totalKeinginan + totalInvestasi

                // Persiapkan data untuk pie chart
                val categories = listOf("Kebutuhan", "Keinginan", "Investasi")
                val percentages = listOf(totalKebutuhan, totalKeinginan, totalInvestasi)

                // Hitung persentase berdasarkan total
                val entries = ArrayList<PieEntry>()
                for (i in categories.indices) {
                    val percentage = if (totalPengeluaran > 0) (percentages[i] / totalPengeluaran) * 100 else 0f // Menghindari pembagian dengan 0
                    entries.add(PieEntry(percentage, categories[i]))
                }

                // Buat dan tampilkan PieChart
                val dataSet = PieDataSet(entries, "")
                val colors = ColorTemplate.COLORFUL_COLORS.toList()
                dataSet.colors = colors
                dataSet.sliceSpace = 5f
                dataSet.selectionShift = 10f

                val data = PieData(dataSet)
                data.setDrawValues(true)
                data.setValueTextSize(12f)
                data.setValueTextColor(Color.BLACK)
                data.setValueFormatter(PercentFormatter(pieChart2))

                pieChart2.data = data
                pieChart2.invalidate()

                // Tampilkan legend dengan persentase
                setCustomLegend(legendContainer2, categories, percentages.map { (it / totalPengeluaran) * 100 }, colors)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to load pengeluaran: ${error.message}")
            }
        })
    }


    private fun setCustomLegend(
        legendContainer: LinearLayout,
        categories: List<String>,
        percentages: List<Float>,
        colors: List<Int>
    ) {
        legendContainer.removeAllViews()
        for (i in categories.indices) {
            val legendItem = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 8, 0, 8)
            }

            val colorBox = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(40, 40).apply { marginEnd = 16 }
                setBackgroundColor(colors[i])
            }

            // Tampilkan persentase di legend
            val legendText = TextView(requireContext()).apply {
                val percentageText = String.format("%.2f%%", percentages[i]) // Format persentase dengan 2 desimal
                text = "${categories[i]}: $percentageText"
                textSize = 16f
                setTextColor(Color.BLACK)
            }

            legendItem.addView(colorBox)
            legendItem.addView(legendText)
            legendContainer.addView(legendItem)
        }
    }
}
