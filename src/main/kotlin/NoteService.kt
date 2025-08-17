package ru.netology.service

import ru.netology.Comment
import ru.netology.Note
import ru.netology.exception.EntityNotFoundException
import ru.netology.exception.EntityDeletedException

class NoteService {
    private val notes = mutableListOf<Note>()
    private val comments = mutableListOf<Comment>()
    private var nextNoteId = 1
    private var nextCommentId = 1

    fun add(note: Note): Note {
        val newNote = note.copy(id = nextNoteId++)
        notes.add(newNote)
        return newNote
    }

    fun get(): List<Note> = notes.filter { !it.isDeleted }

    fun getById(id: Int): Note {
        val note = notes.find { it.id == id } ?: throw EntityNotFoundException("Note with id $id not found")
        if (note.isDeleted) throw EntityDeletedException("Note with id $id is deleted")
        return note
    }

    fun edit(note: Note): Note {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index == -1) throw EntityNotFoundException("Note with id ${note.id} not found")
        if (notes[index].isDeleted) throw EntityDeletedException("Note with id ${note.id} is deleted")

        notes[index] = note.copy()
        return notes[index]
    }

    fun delete(id: Int) {
        val index = notes.indexOfFirst { it.id == id }
        if (index == -1) throw EntityNotFoundException("Note with id $id not found")
        notes[index] = notes[index].copy(isDeleted = true)
        for (i in comments.indices) {
            if (comments[i].noteId == id && !comments[i].isDeleted) {
                comments[i] = comments[i].copy(isDeleted = true)
            }
        }
    }

       fun createComment(noteId: Int, comment: Comment): Comment {
        getById(noteId)

        val newComment = comment.copy(id = nextCommentId++, noteId = noteId)
        comments.add(newComment)
        updateNoteCommentCount(noteId)
        return newComment
    }

    fun getComment(id: Int): Comment {
        val comment = comments.find { it.id == id } ?: throw EntityNotFoundException("Comment with id $id not found")
        if (comment.isDeleted) throw EntityDeletedException("Comment with id $id is deleted")
        return comment
    }

    fun editComment(comment: Comment): Comment {
        val index = comments.indexOfFirst { it.id == comment.id }
        if (index == -1) throw EntityNotFoundException("Comment with id ${comment.id} not found")
        if (comments[index].isDeleted) throw EntityDeletedException("Comment with id ${comment.id} is deleted")
        getById(comments[index].noteId)
        comments[index] = comment.copy()
        return comments[index]
    }

    fun deleteComment(id: Int) {
        val index = comments.indexOfFirst { it.id == id }
        if (index == -1) throw EntityNotFoundException("Comment with id $id not found")
        if (comments[index].isDeleted) throw EntityDeletedException("Comment with id $id is already deleted")

        comments[index] = comments[index].copy(isDeleted = true)
        updateNoteCommentCount(comments[index].noteId)
    }

    fun restoreComment(id: Int) {
        val index = comments.indexOfFirst { it.id == id }
        if (index == -1) throw EntityNotFoundException("Comment with id $id not found")
        if (!comments[index].isDeleted) {
            return
        }
        getById(comments[index].noteId)

        comments[index] = comments[index].copy(isDeleted = false)
        updateNoteCommentCount(comments[index].noteId)
    }

    private fun updateNoteCommentCount(noteId: Int) {
        val noteIndex = notes.indexOfFirst { it.id == noteId }
        if (noteIndex != -1) {
            val newCount = comments.count { it.noteId == noteId && !it.isDeleted }
            notes[noteIndex] = notes[noteIndex].copy(commentsCount = newCount)
        }
    }

    // Для тестирования и очистки
    fun clear() {
        notes.clear()
        comments.clear()
        nextNoteId = 1
        nextCommentId = 1
    }
}