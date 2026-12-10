package de.haw.hamburg.sel.app.repository;

import de.haw.hamburg.sel.app.domain.Note;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repository layer: stores notes. Its job is to save and find notes. It keeps them
 * in memory (no database), so all notes are gone when the application stops.
 */
@Repository
public class NoteRepository {

	private final Map<Long, Note> notes = new ConcurrentHashMap<>();
	private final AtomicLong lastId = new AtomicLong();

	public long nextId() {
		return lastId.incrementAndGet();
	}

	public Note save(Note note) {
		notes.put(note.getId(), note);
		return note;
	}

	public Optional<Note> findById(long id) {
		return Optional.ofNullable(notes.get(id));
	}

	public List<Note> findAll() {
		return new ArrayList<>(notes.values());
	}

}
