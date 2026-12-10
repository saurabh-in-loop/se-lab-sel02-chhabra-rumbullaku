package de.haw.hamburg.sel.app.controller;

import de.haw.hamburg.sel.app.domain.Note;
import de.haw.hamburg.sel.app.dto.CreateNoteRequest;
import de.haw.hamburg.sel.app.dto.NoteResponse;
import de.haw.hamburg.sel.app.service.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Controller layer: the HTTP endpoints for {@code /notes}. Its job is HTTP only —
 * URIs, methods and status codes. It translates between requests and the service.
 */
@RestController
@RequestMapping("/notes")
public class NoteController {

	private final NoteService noteService;

	public NoteController(NoteService noteService) {
		this.noteService = noteService;
	}

	@PostMapping
	public ResponseEntity<NoteResponse> create(@RequestBody CreateNoteRequest request) {
		Note note = noteService.create(request.text());
		URI location = URI.create("/notes/" + note.getId());
		return ResponseEntity.created(location).body(NoteResponse.from(note));
	}

	@GetMapping("/{id}")
	public NoteResponse get(@PathVariable long id) {
		return NoteResponse.from(noteService.get(id));
	}

	@GetMapping
	public List<NoteResponse> getAll() {
		return noteService.getAll().stream()
				.map(NoteResponse::from)
				.toList();
	}

}
