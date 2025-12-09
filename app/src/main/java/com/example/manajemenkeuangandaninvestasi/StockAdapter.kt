package com.example.manajemenkeuangandaninvestasi
//
//// StockAdapter.kt
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.recyclerview.widget.RecyclerView
//import kotlinx.android.synthetic.main.item_stock.view.*
//
//class StockAdapter(private val stocks: List<Stock>) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {
//
//    // Update harga saham dalam daftar
//    fun updateStockPrice(stockPrice: StockPrice) {
//        stocks.find { it.symbol == "BBRI.JK" }?.currentPrice = stockPrice.c
//        notifyDataSetChanged()
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
//        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_stock, parent, false)
//        return StockViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
//        val stock = stocks[position]
//        holder.bind(stock)
//    }
//
//    override fun getItemCount(): Int = stocks.size
//
//    class StockViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        fun bind(stock: Stock) {
//            itemView.tvNama.text = stock.name
//            itemView.tvHolding.text = "Rp ${stock.holding}"
//            itemView.tvHarga.text = "Rp ${stock.currentPrice}"
//        }
//    }
//}
