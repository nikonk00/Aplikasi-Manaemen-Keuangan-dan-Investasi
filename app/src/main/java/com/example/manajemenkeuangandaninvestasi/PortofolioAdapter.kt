package com.example.manajemenkeuangandaninvestasi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PortofolioAdapter(
    var transaksi: MutableList<TransaksiPortofolio>,
    private val itemType: Int
) : RecyclerView.Adapter<PortofolioAdapter.PortfolioViewHolder>() {

    companion object {
        const val TYPE_SAHAM = 1
        const val TYPE_CRYPTO = 2
        const val TYPE_EMAS = 3
    }

    // Callback untuk klik panjang
    var onItemLongClick: ((TransaksiPortofolio) -> Unit)? = null

    class PortfolioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nama: TextView = itemView.findViewById(R.id.tv_nama)
        val harga: TextView = itemView.findViewById(R.id.tv_harga)
        val holding: TextView = itemView.findViewById(R.id.tv_holding)
        val jumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PortfolioViewHolder {
        val layout = when (itemType) {
            TYPE_SAHAM -> R.layout.item_saham
            TYPE_CRYPTO -> R.layout.item_crypto
            TYPE_EMAS -> R.layout.item_emas
            else -> R.layout.item_saham
        }
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return PortfolioViewHolder(view)
    }

    override fun onBindViewHolder(holder: PortfolioViewHolder, position: Int) {
        val transaction = transaksi[position]
        val harga = transaction.harga.toDoubleOrNull() ?: 0.0
        val jumlah = transaction.jumlah.toDoubleOrNull() ?: 0.0

        val holdingValue = (jumlah * harga).toInt()
        holder.nama.text = transaction.nama
        holder.harga.text = "Rp ${transaction.harga}"
        holder.holding.text = "Rp $holdingValue"
        holder.jumlah.text = "${transaction.jumlah} ${transaction.nama}"

        // Listener untuk klik panjang
        holder.itemView.setOnLongClickListener {
            onItemLongClick?.invoke(transaction)
            true
        }
    }

    override fun getItemCount(): Int = transaksi.size

    fun updateData(newTransactions: List<TransaksiPortofolio>) {
        transaksi.clear()
        transaksi.addAll(newTransactions)
        notifyDataSetChanged()
    }

    fun getTotalHoldingValue(): Int {
        var total = 0
        for (transaction in transaksi) {
            val harga = transaction.harga.toDoubleOrNull() ?: 0.0
            val jumlah = transaction.jumlah.toDoubleOrNull() ?: 0.0
            val holdingValue = (jumlah * harga).toInt()
            total += holdingValue
        }
        return total
    }
}
