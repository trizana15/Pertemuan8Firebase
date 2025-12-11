package com.trizana.pertemuan8firebase

import android.R.attr.description
import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.trizana.pertemuan8firebase.databinding.UploadDialogBinding // Asumsi Anda menggunakan layout ini
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {
    // Asumsi layout dialog Anda adalah upload_dialog.xml
    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // --- Setup DatePicker ---
        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()

            val today = Calendar.getInstance()
            today.set(Calendar.HOUR_OF_DAY, 0)
            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)
            today.set(Calendar.MILLISECOND, 0)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    dialogBinding.editTextDeadline.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            // Opsional: Batasi tanggal minimum, agar tidak bisa memilih tanggal yang sudah lewat
            datePickerDialog.datePicker.minDate = today.timeInMillis
            datePickerDialog.show()
        }

        // --- Buat Dialog ---
        MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Tugas Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { dialog, _ ->
                val title = dialogBinding.editTextTitleTask.text.toString().trim()
                val release = dialogBinding.editTextDeadline.text.toString().trim()
                val description = dialogBinding.editTextDescription.text.toString().trim()

                if (title.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Judul dan Deadline wajib diisi.", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(title, release, description)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // FUNGSI UNTUK MENYIMPAN DATA BARU KE FIREBASE
    private fun saveDataToFirebase(title: String, release: String, description: String) {
        val newBook = Book(
            id = null,
            title = title,
            release = release,
            description = description,
            isDone = false // Status awal selalu false (belum selesai)
        )

        // Menggunakan push() untuk membuat child baru dengan ID unik
        booksRef.push().setValue(newBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas '${title}' berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, "Gagal menambahkan: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }
}