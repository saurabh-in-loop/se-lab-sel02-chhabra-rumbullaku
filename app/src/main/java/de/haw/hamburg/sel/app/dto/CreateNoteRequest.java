package de.haw.hamburg.sel.app.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO layer: what a client sends to create a note. Its job is to describe the
 * request body and to check the input format before it reaches the domain.
 */
public record CreateNoteRequest(@NotBlank String text) {
}
