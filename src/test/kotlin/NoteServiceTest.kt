// NoteServiceTest.kt
package ru.netology.service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import ru.netology.Comment
import ru.netology.Note
import ru.netology.exception.EntityDeletedException
import ru.netology.exception.EntityNotFoundException


class NoteServiceTest {

    private lateinit var service: NoteService

    @BeforeEach
    fun setUp() {
        service = NoteService()
    }

    // --- Note Tests ---

    @Test
    fun `add should create a note with incremented id`() {
        val note = Note(title = "Test Note", text = "Test Text")

        val addedNote = service.add(note)

        assertEquals(1, addedNote.id)
        assertEquals("Test Note", addedNote.title)
        assertFalse(addedNote.isDeleted)
    }

    @Test
    fun `get should return only non-deleted notes`() {
        val note1 = service.add(Note(title = "Note 1", text = "Text 1"))
        val note2 = service.add(Note(title = "Note 2", text = "Text 2"))
        service.delete(note1.id)

        val notes = service.get()

        assertEquals(1, notes.size)
        assertEquals(note2.id, notes[0].id)
    }

    @Test
    fun `getById should return existing non-deleted note`() {
        val note = service.add(Note(title = "Test Note", text = "Test Text"))

        val retrievedNote = service.getById(note.id)

        assertEquals(note.id, retrievedNote.id)
        assertEquals("Test Note", retrievedNote.title)
    }

    @Test
    fun `getById should throw EntityNotFoundException for non-existing note`() {
        assertThrows<EntityNotFoundException> {
            service.getById(999)
        }
    }

    @Test
    fun `getById should throw EntityDeletedException for deleted note`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        service.delete(note.id)

        assertThrows<EntityDeletedException> {
            service.getById(note.id)
        }
    }

    @Test
    fun `edit should update an existing non-deleted note`() {
        val originalNote = service.add(Note(title = "Original", text = "Original text"))
        val updatedNote = originalNote.copy(title = "Updated", text = "Updated text")

        val result = service.edit(updatedNote)

        assertEquals("Updated", result.title)
        assertEquals("Updated text", result.text)
    }

    @Test
    fun `edit should throw EntityNotFoundException for non-existing note`() {
        val note = Note(id = 999, title = "Title", text = "Text")

        assertThrows<EntityNotFoundException> {
            service.edit(note)
        }
    }

    @Test
    fun `edit should throw EntityDeletedException for deleted note`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        service.delete(note.id)
        val updatedNote = note.copy(title = "Updated")

        assertThrows<EntityDeletedException> {
            service.edit(updatedNote)
        }
    }

    @Test
    fun `delete should mark note as deleted`() {
        val note = service.add(Note(title = "Note", text = "Text"))

        service.delete(note.id)

        assertThrows<EntityDeletedException> {
            service.getById(note.id)
        }
    }

    @Test
    fun `delete should throw EntityNotFoundException for non-existing note`() {
        assertThrows<EntityNotFoundException> {
            service.delete(999)
        }
    }

    // --- Comment Tests ---

    @Test
    fun `createComment should add comment to existing non-deleted note`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = Comment(text = "A comment", noteId = note.id)

        val addedComment = service.createComment(note.id, comment)

        assertNotNull(addedComment)
        assertEquals(1, addedComment.id)
        assertEquals(note.id, addedComment.noteId)
        assertEquals("A comment", addedComment.text)
        assertFalse(addedComment.isDeleted)
    }

    @Test
    fun `createComment should throw EntityNotFoundException for non-existing note`() {
        val comment = Comment(text = "Orphan comment", noteId = 999)

        assertThrows<EntityNotFoundException> {
            service.createComment(999, comment)
        }
    }

    @Test
    fun `createComment should throw EntityDeletedException for deleted note`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        service.delete(note.id)
        val comment = Comment(text = "Comment on deleted note", noteId = note.id)

        assertThrows<EntityDeletedException> {
            service.createComment(note.id, comment)
        }
    }

    @Test
    fun `getComment should return existing non-deleted comment`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = service.createComment(note.id, Comment(text = "Test comment", noteId = note.id))

        val retrievedComment = service.getComment(comment.id)

        assertEquals(comment.id, retrievedComment.id)
        assertEquals("Test comment", retrievedComment.text)
    }

    @Test
    fun `getComment should throw EntityNotFoundException for non-existing comment`() {
        assertThrows<EntityNotFoundException> {
            service.getComment(999)
        }
    }

    @Test
    fun `getComment should throw EntityDeletedException for deleted comment`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = service.createComment(note.id, Comment(text = "Comment", noteId = note.id))
        service.deleteComment(comment.id)

        assertThrows<EntityDeletedException> {
            service.getComment(comment.id)
        }
    }

    @Test
    fun `editComment should update an existing non-deleted comment`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val originalComment = service.createComment(note.id, Comment(text = "Original comment", noteId = note.id))
        val updatedComment = originalComment.copy(text = "Updated comment")

        val result = service.editComment(updatedComment)

        assertEquals("Updated comment", result.text)
    }

    @Test
    fun `editComment should throw EntityNotFoundException for non-existing comment`() {
        val comment = Comment(id = 999, noteId = 1, text = "Text")

        assertThrows<EntityNotFoundException> {
            service.editComment(comment)
        }
    }

    @Test
    fun `editComment should throw EntityDeletedException for deleted comment`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = service.createComment(note.id, Comment(text = "Comment", noteId = note.id))
        service.deleteComment(comment.id)
        val updatedComment = comment.copy(text = "Updated")

        assertThrows<EntityDeletedException> {
            service.editComment(updatedComment)
        }
    }

    @Test
    fun `deleteComment should mark comment as deleted`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = service.createComment(note.id, Comment(text = "Comment", noteId = note.id))

        service.deleteComment(comment.id)

        assertThrows<EntityDeletedException> {
            service.getComment(comment.id)
        }
    }

    @Test
    fun `deleteComment should throw EntityNotFoundException for non-existing comment`() {
        assertThrows<EntityNotFoundException> {
            service.deleteComment(999)
        }
    }

    @Test
    fun `restoreComment should restore a deleted comment`() {
        val note = service.add(Note(title = "Note", text = "Text"))
        val comment = service.createComment(note.id, Comment(text = "Comment", noteId = note.id))
        service.deleteComment(comment.id)

        service.restoreComment(comment.id)

        val restoredComment = service.getComment(comment.id)
        assertFalse(restoredComment.isDeleted)
        assertEquals("Comment", restoredComment.text)
    }

    @Test
    fun `restoreComment should throw EntityNotFoundException for non-existing comment`() {
        assertThrows<EntityNotFoundException> {
            service.restoreComment(999)
        }
    }
}