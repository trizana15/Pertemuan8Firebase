package com.trizana.pertemuan8firebase

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*
import com.trizana.pertemuan8firebase.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), BookAdapter.OnItemClickListener {

    private lateinit var rvBooks: RecyclerView
    private lateinit var booksRef: DatabaseReference
    private lateinit var binding: ActivityMainBinding

    private val books = mutableListOf<Book>()
    private lateinit var adapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        rvBooks = binding.rvBooks
        rvBooks.layoutManager = LinearLayoutManager(this)

        booksRef = FirebaseDatabase.getInstance().getReference("books")

        // 👉 Adapter dibuat SEKALI
        adapter = BookAdapter(books, this)
        rvBooks.adapter = adapter

        fetchData()
        setupAddButton()
    }

    private fun fetchData() {
        booksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                books.clear()   // 🔥 WAJIB! Bersihkan list sebelum isi baru.

                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    book?.id = data.key
                    if (book != null) {
                        books.add(book)
                    }
                }

                adapter.notifyDataSetChanged() // 🔥 Update ulang tampilan

                // 👇 TAMBAHAN LOGIC VISIBILITY DI SINI
                // Cek jumlah data di list 'books'
                if (books.isNotEmpty()) {
                    // Kalau ada data: Munculin List, Umpetin "No Task"
                    binding.rvBooks.visibility = View.VISIBLE
                    binding.emptyStateLayout.visibility = View.GONE
                } else {
                    // Kalau data kosong: Umpetin List, Munculin "No Task"
                    binding.rvBooks.visibility = View.GONE
                    binding.emptyStateLayout.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun setupAddButton() {
        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, booksRef).show()
        }
    }

    override fun onEditClick(book: Book) {
        EditBookDialog(this, booksRef, book).show()
    }

    override fun onDeleteClick(book: Book) {
        showDeleteConfirmationDialog(book)
    }

    override fun onStatusChange(book: Book, isChecked: Boolean) {
        val updates = mapOf("isDone" to isChecked)

        book.id?.let { id ->
            booksRef.child(id).updateChildren(updates)
        }
        book.isDone = isChecked
        adapter.notifyItemChanged(books.indexOf(book))
    }

    private fun showDeleteConfirmationDialog(book: Book) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Tugas")
            .setMessage("Yakin ingin menghapus tugas '${book.title}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                book.id?.let { id -> booksRef.child(id).removeValue() }
            }
            .show()
    }
}
