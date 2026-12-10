package de.haw.hamburg.sel.app.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API test for the controller layer: starts the application and sends HTTP requests
 * to {@code /notes}, then checks status codes and responses as a client sees them.
 */
@SpringBootTest
@AutoConfigureMockMvc
class NoteControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createsNoteAndReturns201WithLocation() throws Exception {
		mockMvc.perform(post("/notes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"text\": \"Hello\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", matchesPattern("/notes/\\d+")))
				.andExpect(jsonPath("$.text").value("Hello"));
	}

	@Test
	void returnsNoteById() throws Exception {
		String location = mockMvc.perform(post("/notes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"text\": \"Read me\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getHeader("Location");

		mockMvc.perform(get(location))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.text").value("Read me"));
	}

	@Test
	void returns404ForUnknownNote() throws Exception {
		mockMvc.perform(get("/notes/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsTooLongTextWith400() throws Exception {
		String text = "a".repeat(501);

		mockMvc.perform(post("/notes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"text\": \"" + text + "\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectsNoteWithBlankText() throws Exception {
		mockMvc.perform(post("/notes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"text\": \"\"}"))
				.andExpect(status().isBadRequest());
	}

}
