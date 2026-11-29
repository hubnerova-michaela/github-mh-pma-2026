package com.example.myapp010asharedtasklist

import com.google.firebase.Timestamp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date

private val dueDateFormatter = DateTimeFormatter.ofPattern("d. M. yyyy")

// date picker vrací datum v UTC
fun datePickerSelectionToLocalDate(selection: Long): LocalDate =
    Instant.ofEpochMilli(selection).atZone(ZoneOffset.UTC).toLocalDate()

fun LocalDate.toDatePickerSelection(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

// převod pro uložení do Firestore
fun LocalDate.toTimestamp(): Timestamp =
    Timestamp(Date.from(atStartOfDay(ZoneId.systemDefault()).toInstant()))

fun Timestamp.toLocalDate(): LocalDate =
    toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()

fun LocalDate.formatDueDate(): String = format(dueDateFormatter)

// po termínu a ještě není hotový
fun Task.isOverdue(today: LocalDate = LocalDate.now()): Boolean =
    !completed && dueDate != null && dueDate.toLocalDate().isBefore(today)
