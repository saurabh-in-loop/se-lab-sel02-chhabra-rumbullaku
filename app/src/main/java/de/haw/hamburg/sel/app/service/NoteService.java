package de.haw.hamburg.sel.app.service;

import de.haw.hamburg.sel.app.domain.Note;
import de.haw.hamburg.sel.app.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Service layer: the use cases for notes. Its job is to coordinate the domain and
 * the repository. It holds no business rules itself — those live in {@link Note}.
 */
@Service
public class NoteService {

	private final NoteRepository noteRepository;

	public NoteService(NoteRepository noteRepository) {
		this.noteRepository = noteRepository;
	}

	public Note create(String text) {
		Note note = new Note(noteRepository.nextId(), text, Instant.now());
		return noteRepository.save(note);
	}

	public Note get(long id) {
		return noteRepository.findById(id)
				.orElseThrow(() -> new NoteNotFoundException(id));
	}

	public List<Note> getAll() {
		return noteRepository.findAll();
	}

}
