package de.haw.hamburg.sel.app.domain;

import java.time.Instant;

/**
 * Domain layer: a note. Its job is to hold the business rules for notes,
 * so a {@code Note} object can never be in an invalid state.
 */
public class Note {

	private static final int MAX_TEXT_LENGTH = 500;

	private final long id;
	private final String text;
	private final Instant createdAt;

	public Note(long id, String text, Instant createdAt) {
		if (text == null) {
			throw new IllegalArgumentException("text is required");
		}
		if (text.length() > MAX_TEXT_LENGTH) {
			throw new IllegalArgumentException("Text must not be longer than " + MAX_TEXT_LENGTH + " characters");
		}
		this.id = id;
		this.text = text;
		this.createdAt = createdAt;
	}

	public long getId() {
		return id;
	}

	public String getText() {
		return text;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
