package com.example.manajemenkeuangandaninvestasi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.*

class RiwayatAdapter(
    private val riwayatList: List<Riwayat>,
    private val isPemasukanList: List<Boolean>
) : RecyclerView.Adapter<RiwayatAdapter.RiwayatViewHolder>() {

    inner class RiwayatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvKeterangan: TextView = itemView.findViewById(R.id.tv_keterangan)
        val tvTanggal: TextView = itemView.findViewById(R.id.tv_tanggal)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_riwayat, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val riwayat = riwayatList[position]
        val isPemasukan = isPemasukanList[position]

        holder.tvKeterangan.text = riwayat.keterangan
        holder.tvTanggal.text = riwayat.tanggal

        val jumlah = try {
            riwayat.jumlah.toInt()
        } catch (e: Exception) {
            0
        }

        val formattedJumlah = formatRupiah(jumlah)
        val tanda = if (isPemasukan) "+ " else "- "
        holder.tvJumlah.text = "$tanda$formattedJumlah"
    }


    override fun getItemCount(): Int = riwayatList.size

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val format = NumberFormat.getCurrencyInstance(localeID)
        format.maximumFractionDigits = 0
        return format.format(number).replace("Rp", "Rp.")
    }
}
