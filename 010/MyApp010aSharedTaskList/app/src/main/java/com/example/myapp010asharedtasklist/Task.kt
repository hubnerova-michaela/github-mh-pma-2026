package com.example.myapp010asharedtasklist

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Task(
    // id dokumentu z Firestore
    @DocumentId
    val id: String = "",
    val title: String = "",
    val completed: Boolean = false,
    // termín splnění, může být null
    val dueDate: Timestamp? = null
)
