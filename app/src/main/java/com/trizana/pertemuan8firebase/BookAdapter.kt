package com.trizana.pertemuan8firebase

import android.graphics.Paint
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class BookAdapter(
    private val books: List<Book>,
    private val itemClickListener: OnItemClickListener
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    interface OnItemClickListener {
        fun onEditClick(book: Book)
        fun onDeleteClick(book: Book)
        fun onStatusChange(book: Book, isChecked: Boolean)
    }

    // 👇 1. Perhatikan class ViewHolder ini
    inner class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val tvTitleTask: TextView = itemView.findViewById(R.id.tvTitleTask)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvRelease: TextView = itemView.findViewById(R.id.tvRelease)
        val iconDelete: ImageView = itemView.findViewById(R.id.iconDelete)
        val cbIsDone: CheckBox = itemView.findViewById(R.id.cbIsDone)

        // 🔥 KUNCI RAHASIA: Simpan settingan asli teks pas pertama kali lahir
        // Ini bakal nyimpen kondisi "bersih" (tanpa coretan) selamanya.
        val originalFlags: Int = tvTitleTask.paintFlags
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun getItemCount(): Int = books.size

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]

        // Set Text Data
        holder.tvTitleTask.text = book.title
        holder.tvDescription.text = book.description
        holder.tvRelease.text = book.release

        // Hide description if empty
        holder.tvDescription.visibility =
            if (book.description.isNullOrBlank()) View.GONE else View.VISIBLE

        // 👇 2. MATIKAN listener dulu biar gak error pas setting checkbox
        holder.cbIsDone.setOnCheckedChangeListener(null)

        // Baru set status centangnya
        holder.cbIsDone.isChecked = book.isDone

        // Siapin warna
        val context = holder.itemView.context
        val grayText = ContextCompat.getColor(context, R.color.gray)
        val blackText = ContextCompat.getColor(context, android.R.color.black)
        val doneBg = ContextCompat.getColor(context, R.color.light_gray)
        val normalBg = ContextCompat.getColor(context, android.R.color.white)

        // 👇 3. LOGIC CORET-CORETAN YANG BENAR
        if (book.isDone) {
            // == KONDISI SELESAI (CORET) ==

            // Pake 'originalFlags' lalu tambahin 'STRIKE_THRU'
            holder.tvTitleTask.paintFlags = holder.originalFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvDescription.paintFlags = holder.originalFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvRelease.paintFlags = holder.originalFlags or Paint.STRIKE_THRU_TEXT_FLAG

            // Ubah warna jadi abu & font biasa
            holder.tvTitleTask.setTextColor(grayText)
            holder.tvDescription.setTextColor(grayText)
            holder.tvRelease.setTextColor(grayText)
            holder.tvTitleTask.setTypeface(null, Typeface.NORMAL)
            holder.cardView.setCardBackgroundColor(doneBg)

        } else {
            // == KONDISI BELUM SELESAI (BERSIH) ==

            // Balikin ke 'originalFlags' (settingan pabrik yang bersih)
            holder.tvTitleTask.paintFlags = holder.originalFlags
            holder.tvDescription.paintFlags = holder.originalFlags
            holder.tvRelease.paintFlags = holder.originalFlags

            // Balikin warna item jadi tajem lagi
            holder.tvTitleTask.setTextColor(blackText)
            holder.tvDescription.setTextColor(grayText)
            holder.tvRelease.setTextColor(blackText)

            // Balikin jadi BOLD
            holder.tvTitleTask.setTypeface(null, Typeface.BOLD)
            holder.cardView.setCardBackgroundColor(normalBg)
        }

        // 👇 4. PASANG LISTENER LAGI (Pake setOnClickListener lebih aman)
        holder.cbIsDone.setOnClickListener {
            val isChecked = holder.cbIsDone.isChecked
            itemClickListener.onStatusChange(book, isChecked)
        }

        holder.itemView.setOnClickListener {
            itemClickListener.onEditClick(book)
        }

        holder.iconDelete.setOnClickListener {
            itemClickListener.onDeleteClick(book)
        }
    }
}