// File: EditBookDialog.kt

package com.trizana.pertemuan8firebase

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

class EditBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference,
    private val oldBook: Book
) {
    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // 1. Isi data lama ke EditText
        dialogBinding.editTextTitleTask.setText(oldBook.title)
        dialogBinding.editTextDeadline.setText(oldBook.release)
        dialogBinding.editTextDescription.setText(oldBook.description)

        // 2. Setup DatePicker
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
                    val dateFormat = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                    dialogBinding.editTextDeadline.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.minDate = today.timeInMillis
            datePickerDialog.show()
        }

        // 3. Buat Dialog
        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val newTitle = dialogBinding.editTextTitleTask.text.toString().trim()
                val newRelease = dialogBinding.editTextDeadline.text.toString().trim()
                val description = dialogBinding.editTextDescription.text.toString().trim()

                if (newTitle.isEmpty() || newRelease.isEmpty()) {
                    Toast.makeText(context, "Judul dan Deadline wajib diisi.", Toast.LENGTH_SHORT).show()
                } else {
                    updateDataToFirebase(newTitle, newRelease, description)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // Fungsi untuk UPDATE data ke Firebase
    private fun updateDataToFirebase(newTitle: String, newRelease: String, description: String) {
        val updates = HashMap<String, Any>()
        updates["title"] = newTitle
        updates["release"] = newRelease
        updates["description"] = description

        oldBook.id?.let { taskId ->
            booksRef.child(taskId).updateChildren(updates)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas '${newTitle}' berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, "Gagal memperbarui: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}