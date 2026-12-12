package com.szakdoga.backend;

import com.szakdoga.backend.auth.model.Quiz;
import com.szakdoga.backend.auth.repositories.QuizRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@SpringBootTest
@AutoConfigureMockMvc
class BackendApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private QuizRepository quizRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void persistsQuizAcrossRepositoryTransactions() {
		String title = "persistence-check-" + UUID.randomUUID();
		Quiz quiz = new Quiz();
		quiz.setTitle(title);
		quiz.setAuthorName("integration-test");
		Quiz saved = quizRepository.save(quiz);

		try {
			Quiz persisted = quizRepository.findById(saved.getId()).orElseThrow();
			assertEquals(title, persisted.getTitle());
			assertEquals("integration-test", persisted.getAuthorName());
		} finally {
			quizRepository.deleteById(saved.getId());
		}
	}

	@Test
	void quizApiRequiresAuthentication() throws Exception {
		mockMvc.perform(get("/api/quizzes"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().exists("X-Request-Id"));
	}

	@Test
	void playerCannotCreateQuiz() throws Exception {
		mockMvc.perform(post("/api/quizzes")
						.with(user("player").roles("PLAYER"))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isForbidden());
	}
}
