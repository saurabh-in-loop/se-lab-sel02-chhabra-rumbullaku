package de.haw.hamburg.sel.app.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for the domain layer: checks the rules of {@link Note} on their own,
 * with plain Java and without starting Spring.
 */
class NoteTest {

	@Test
	void acceptsTextUpTo500Characters() {
		String text = "a".repeat(500);

		Note note = new Note(1, text, Instant.now());

		assertEquals(text, note.getText());
	}

	@Test
	void rejectsTextLongerThan500Characters() {
		String text = "a".repeat(501);

		assertThrows(IllegalArgumentException.class, () -> new Note(1, text, Instant.now()));
	}

	@Test
	void rejectsMissingText() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> new Note(1, null, Instant.now()));

		assertEquals("text is required", exception.getMessage());
	}

}
