package de.haw.hamburg.sel.app.service;

/**
 * Service layer: thrown when a note with the requested id does not exist.
 * The controller layer turns it into a 404 Not Found response.
 */
public class NoteNotFoundException extends RuntimeException {

	public NoteNotFoundException(long id) {
		super("Note " + id + " not found");
	}

}
