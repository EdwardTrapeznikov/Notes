package ru.netology

import java.time.LocalDateTime

data class Comment(
    val id: Int = 0,
    val noteId: Int,
    val text: String,
    val date: LocalDateTime = LocalDateTime.now(),
    val isDeleted: Boolean = false
)