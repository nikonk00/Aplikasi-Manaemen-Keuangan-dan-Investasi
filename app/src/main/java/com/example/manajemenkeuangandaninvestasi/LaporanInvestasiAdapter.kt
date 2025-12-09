package com.example.manajemenkeuangandaninvestasi

import android.graphics.Color
import android.graphics.Color.green
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class LaporanInvestasiAdapter(private val portfolioList: List<PortfolioItem>) :
    RecyclerView.Adapter<LaporanInvestasiAdapter.PortfolioViewHolder>() {

    class PortfolioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaAset: TextView = view.findViewById(R.id.tv_namaaset)
        val tvHarga: TextView = view.findViewById(R.id.tv_harga)
        val tvPerubahan: TextView = view.findViewById(R.id.textView20)
        val tvPersentase: TextView = view.findViewById(R.id.textView21)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PortfolioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_investasi, parent, false)
        return PortfolioViewHolder(view)
    }

    override fun onBindViewHolder(holder: PortfolioViewHolder, position: Int) {
        val item = portfolioList[position]

        holder.tvNamaAset.text = item.namaAset
        holder.tvHarga.text = "Rp ${item.harga}"
        holder.tvPerubahan.text = if (item.perubahan >= 0) "+Rp ${item.perubahan}" else "-Rp ${Math.abs(item.perubahan)}"
        holder.tvPersentase.text = "${item.persentase}%"

        // Warna hijau untuk nilai positif, merah untuk negatif
        if (item.persentase >= 0) {
            holder.tvPersentase.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green))
            holder.tvPersentase.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_arrowup, 0, 0, 0)
        } else {
            holder.tvPersentase.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.red))
            holder.tvPersentase.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_arrowdown, 0, 0, 0)
        }
    }

    override fun getItemCount(): Int {
        return portfolioList.size
    }
}

