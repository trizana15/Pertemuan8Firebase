// File: Book.kt
package com.trizana.pertemuan8firebase

data class Book(
    var id: String? = null,
    var title: String? = null,
    var release: String? = null,
    var description: String? = null,
    var isDone: Boolean = false
)