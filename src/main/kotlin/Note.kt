package ru.netology

import java.time.LocalDateTime

data class Note(
    val id: Int = 0,
    val ownerId: Int = 0,
    val title: String,
    val text: String,
    val date: LocalDateTime = LocalDateTime.now(),
    val commentsCount: Int = 0,
    val isDeleted: Boolean = false
)