package de.haw.hamburg.sel.app.dto;

import de.haw.hamburg.sel.app.domain.Note;

import java.time.Instant;

/**
 * DTO layer: what a client receives for a note. Its job is to decide which data
 * leaves the application, so the domain class is never sent out directly.
 */
public record NoteResponse(long id, String text, Instant createdAt) {

	public static NoteResponse from(Note note) {
		return new NoteResponse(note.getId(), note.getText(), note.getCreatedAt());
	}

}
