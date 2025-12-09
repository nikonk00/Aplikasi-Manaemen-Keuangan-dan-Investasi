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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.gms.common.util.CollectionUtils.listOf
import com.google.firebase.database.*

class LaporanInvestasiFragment : Fragment() {

    private lateinit var pieChart: PieChart
    private lateinit var legendContainer: LinearLayout
    private lateinit var database: FirebaseDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var laporaninvestasiAdapter: LaporanInvestasiAdapter
    private lateinit var portfolioList: MutableList<PortfolioItem>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_laporan_investasi, container, false)

        pieChart = view.findViewById(R.id.iv_chart)
        legendContainer = view.findViewById(R.id.legendContainer)
        recyclerView = view.findViewById(R.id.rvlaporaninvestasi)

        setupPieChart()
        setupRecyclerView()
        database = FirebaseDatabase.getInstance()
        loadPieChartData()
        loadPortfolioData()

        return view
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        portfolioList = mutableListOf()
        laporaninvestasiAdapter = LaporanInvestasiAdapter(portfolioList)
        recyclerView.adapter = laporaninvestasiAdapter
    }

//    private fun loadPortfolioData() {
//        val ref = database.getReference("transaksi portofolio")
//
//        // Data manual untuk perubahan dan persentase
//        val perubahanList = listOf(675000, 160000, 130000, 2500000, 800000)
//        val persentaseList = listOf(15, 16, 13, 25, 20)
//
//        ref.addValueEventListener(object : ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//                portfolioList.clear() // Bersihkan data lama jika ada
//
//                var index = 0 // Indeks untuk data manual
//                for (data in snapshot.children) {
//                    val namaAset = data.child("nama").getValue(String::class.java) ?: ""
//                    val harga = data.child("harga").getValue(String::class.java)?.toDoubleOrNull()?.toInt() ?: 0
//
//                    // Gunakan data perubahan dan persentase manual
//                    val perubahan = if (index < perubahanList.size) perubahanList[index] else 0
//                    val persentase = if (index < persentaseList.size) persentaseList[index] else 0
//
//                    val portfolioItem = PortfolioItem(namaAset, harga, perubahan, persentase)
//                    portfolioList.add(portfolioItem)
//                    index++
//                }
//
//                // Notifikasi ke adapter bahwa data telah berubah
//                laporaninvestasiAdapter.notifyDataSetChanged()
//            }
//
//            override fun onCancelled(error: DatabaseError) {
//                Log.e("Firebase", "Failed to load data: ${error.message}")
//            }
//        })
//    }
    private fun loadPortfolioData() {
        val ref = database.getReference("transaksi portofolio")

        // Data manual untuk perubahan dan persentase
        val perubahanList = listOf(675000, 160000, 130000, 2500000, 800000)
        val persentaseList = listOf(15, 16, 13, 25, 20)

        val cryptoMap = mutableMapOf<String, Double>() // Menyimpan harga BTC dan ETH dari CoinGecko
        var goldPrice = 0.0 // Harga emas dari GoldAPI
        val stockPricesMap = mutableMapOf<String, Int>() // Menyimpan harga saham dari GoAPI

        val apiServiceCrypto = APICientCrypto.createService()
        val apiServiceGold = GoldClient.instance.create(GoldAPIService::class.java)

        // 1. Ambil harga emas dari GoldAPI
        apiServiceGold.getGoldPrice("goldapi-aa05ttsm4s6a0eq-io").enqueue(object : retrofit2.Callback<GoldResponse> {
            override fun onResponse(
                call: retrofit2.Call<GoldResponse>,
                response: retrofit2.Response<GoldResponse>
            ) {
                if (response.isSuccessful) {
                    goldPrice = response.body()?.price_gram_24k ?: 0.0

                    // 2. Ambil harga crypto dari CoinGecko
                    apiServiceCrypto.getCryptoPrices("bitcoin,ethereum", "usd")
                        .enqueue(object : retrofit2.Callback<Map<String, Map<String, Double>>> {
                            override fun onResponse(
                                call: retrofit2.Call<Map<String, Map<String, Double>>>,
                                response: retrofit2.Response<Map<String, Map<String, Double>>>
                            ) {
                                if (response.isSuccessful) {
                                    val prices = response.body()
                                    cryptoMap["BTC"] = prices?.get("bitcoin")?.get("usd") ?: 0.0
                                    cryptoMap["ETH"] = prices?.get("ethereum")?.get("usd") ?: 0.0

                                    // 3. Ambil simbol saham dari Firebase
                                    ref.addListenerForSingleValueEvent(object : ValueEventListener {
                                        override fun onDataChange(snapshot: DataSnapshot) {
                                            val stockSymbols = mutableListOf<String>()

                                            for (data in snapshot.children) {
                                                val namaAset = data.child("nama").getValue(String::class.java)
                                                if (!namaAset.isNullOrBlank() && !isSpecialAsset(namaAset)) {
                                                    stockSymbols.add(namaAset)
                                                }
                                            }

                                            if (stockSymbols.isNotEmpty()) {
                                                fetchStockPricesFromGoAPI(stockSymbols, snapshot, cryptoMap, goldPrice, perubahanList, persentaseList)
                                            } else {
                                                processPortfolioData(snapshot, cryptoMap, goldPrice, stockPricesMap, perubahanList, persentaseList)
                                            }
                                        }

                                        override fun onCancelled(error: DatabaseError) {
                                            Log.e("Firebase", "Failed to load stock symbols: ${error.message}")
                                        }
                                    })
                                }
                            }

                            override fun onFailure(call: retrofit2.Call<Map<String, Map<String, Double>>>, t: Throwable) {
                                Log.e("CoinGecko", "Error fetching crypto prices: ${t.message}")
                            }
                        })
                }
            }

            override fun onFailure(call: retrofit2.Call<GoldResponse>, t: Throwable) {
                Log.e("GoldAPI", "Error fetching gold price: ${t.message}")
            }
        })
    }

    private fun isSpecialAsset(assetName: String): Boolean {
        return assetName.equals("BTC", ignoreCase = true) ||
                assetName.equals("ETH", ignoreCase = true) ||
                assetName.equals("Emas", ignoreCase = true)
    }

    private fun fetchStockPricesFromGoAPI(
        symbols: List<String>,
        snapshot: DataSnapshot,
        cryptoMap: Map<String, Double>,
        goldPrice: Double,
        perubahanList: List<Int>,
        persentaseList: List<Int>
    ) {
        val apiKey = "104812da-5697-572c-76ca-eb2f6dd3"
        val symbolsString = symbols.joinToString(",")

        SahamClient.instance.getStockPrice(apiKey, symbolsString)
            .enqueue(object : retrofit2.Callback<SahamPriceResponse> {
                override fun onResponse(
                    call: retrofit2.Call<SahamPriceResponse>,
                    response: retrofit2.Response<SahamPriceResponse>
                ) {
                    if (response.isSuccessful) {
                        val stockPrices = response.body()?.data?.results?.associateBy { it.symbol }
                        val stockPricesMap = mutableMapOf<String, Int>()

                        stockPrices?.forEach { (symbol, stockItem) ->
                            stockPricesMap[symbol] = stockItem.close.toInt()
                        }

                        processPortfolioData(snapshot, cryptoMap, goldPrice, stockPricesMap, perubahanList, persentaseList)
                    } else {
                        Log.e("GoAPI", "Error fetching stock prices: ${response.message()}")
                    }
                }

                override fun onFailure(call: retrofit2.Call<SahamPriceResponse>, t: Throwable) {
                    Log.e("GoAPI", "Failed to fetch stock prices: ${t.message}")
                }
            })
    }

    private val usdToIdrRate: Double = 16000.0

    private fun processPortfolioData(
        snapshot: DataSnapshot,
        cryptoMap: Map<String, Double>,
        goldPrice: Double,
        stockPrices: Map<String, Int>,
        perubahanList: List<Int>,
        persentaseList: List<Int>
    ) {
        portfolioList.clear()

        for (data in snapshot.children) {
            val namaAset = data.child("nama").getValue(String::class.java) ?: ""
            val jumlah = data.child("jumlah").getValue(String::class.java)?.toDoubleOrNull() ?: 0.0
            val hargaAwal = data.child("harga").getValue(String::class.java)?.toDoubleOrNull() ?: 0.0

            // Tentukan harga saat ini (dikonversi ke IDR jika diperlukan)
            val hargaSaatIni = when {
                namaAset.equals("BTC", ignoreCase = true) -> (cryptoMap["BTC"] ?: 0.0) * usdToIdrRate
                namaAset.equals("ETH", ignoreCase = true) -> (cryptoMap["ETH"] ?: 0.0) * usdToIdrRate
                namaAset.equals("Emas", ignoreCase = true) -> goldPrice * usdToIdrRate
                else -> stockPrices[namaAset]?.toDouble() ?: 0.0
            }

            // Hitung total nilai awal dan total nilai saat ini
            val totalNilaiAwal = jumlah * hargaAwal
            val totalNilaiSaatIni = jumlah * hargaSaatIni

            // Hitung perubahan dan persentase
            val perubahan = (totalNilaiSaatIni - totalNilaiAwal).toInt()
            val persentase = if (totalNilaiAwal > 0) (perubahan.toDouble() / totalNilaiAwal) * 100 else 0.0

            // Debug log
            Log.d("PortfolioData", "Nama Aset: $namaAset, Harga Awal: $hargaAwal, Harga Saat Ini: $hargaSaatIni, Perubahan: $perubahan, Persentase: $persentase")

            // Buat item portofolio
            val portfolioItem = PortfolioItem(namaAset, hargaSaatIni.toInt(), perubahan, persentase.toInt())
            portfolioList.add(portfolioItem)
        }

        // Update RecyclerView
        laporaninvestasiAdapter.notifyDataSetChanged()
    }


    private fun setupPieChart() {
        pieChart.isDrawHoleEnabled = true
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleRadius(55f)
        pieChart.holeRadius = 50f
        pieChart.setUsePercentValues(true)
        pieChart.setEntryLabelColor(Color.TRANSPARENT)
        pieChart.description.isEnabled = false

        val l: Legend = pieChart.legend
        l.isEnabled = false // Menyembunyikan legend bawaan dari chart
    }

    private fun loadPieChartData() {
        val ref = database.getReference("transaksi portofolio")

        // Inisialisasi total untuk setiap kategori
        var totalAsetSaham = 0.0
        var totalAsetCrypto = 0.0
        var totalAsetEmas = 0.0

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (data in snapshot.children) {
                    val jenis = data.child("jenis").getValue(String::class.java) ?: ""
                    val jumlah = data.child("jumlah").getValue(String::class.java)?.toDoubleOrNull() ?: 0.0
                    val harga = data.child("harga").getValue(String::class.java)?.toDoubleOrNull() ?: 0.0

                    val totalAset = jumlah * harga

                    when (jenis) {
                        "Saham" -> totalAsetSaham += totalAset
                        "Crypto" -> totalAsetCrypto += totalAset
                        "Emas" -> totalAsetEmas += totalAset
                    }
                }

                val totalInvestasi = totalAsetSaham + totalAsetCrypto + totalAsetEmas
                val categories = listOf("Saham", "Crypto", "Emas")
                val totalAsetList = listOf(totalAsetSaham, totalAsetCrypto, totalAsetEmas)

                val percentages = totalAsetList.map { aset ->
                    if (totalInvestasi > 0) (aset / totalInvestasi) * 100 else 0.0
                }

                // Isi data untuk PieEntry
                val entries = ArrayList<PieEntry>()
                for (i in categories.indices) {
                    entries.add(PieEntry(percentages[i].toFloat(), categories[i]))
                }

                val dataSet = PieDataSet(entries, "")
                val colors = ColorTemplate.COLORFUL_COLORS.toList()
                dataSet.colors = colors
                dataSet.sliceSpace = 5f
                dataSet.selectionShift = 10f

                val data = PieData(dataSet)
                data.setDrawValues(true)
                data.setValueTextSize(12f)
                data.setValueTextColor(Color.BLACK)
                data.setValueFormatter(PercentFormatter(pieChart))

                pieChart.data = data
                pieChart.invalidate() // Refresh chart

                setCustomLegend(categories, percentages.map { it.toFloat() }, colors)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to load data: ${error.message}")
            }
        })
    }

    private fun setCustomLegend(categories: List<String>, percentages: List<Float>, colors: List<Int>) {
        legendContainer.removeAllViews() // Membersihkan jika ada keterangan sebelumnya

        for (i in categories.indices) {
            // Buat layout horizontal untuk setiap item legend
            val legendItem = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 16, 0, 16) // Tambah jarak antar legend
                }
                setPadding(8, 8, 8, 8) // Tambah padding dalam item
            }

            // Kotak warna untuk item
            val colorBox = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(40, 40).apply {
                    marginEnd = 16 // Jarak antara kotak warna dan teks
                }
                setBackgroundColor(colors[i])
            }

            // Teks untuk nama kategori dan persentase, dibatasi 2 digit desimal
            val legendText = TextView(requireContext()).apply {
                text = "${categories[i]}: ${String.format("%.2f", percentages[i])}%" // Membatasi 2 digit desimal
                textSize = 14f
                setTextColor(Color.BLACK)
            }

            // Tambahkan kotak warna dan teks ke dalam legendItem
            legendItem.addView(colorBox)
            legendItem.addView(legendText)

            // Tambahkan legendItem ke dalam legendContainer
            legendContainer.addView(legendItem)
        }
    }

}
