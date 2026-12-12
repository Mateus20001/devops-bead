package com.szakdoga.backend.auth.services;

import com.szakdoga.backend.auth.dtos.AnswerCheckDTO;
import com.szakdoga.backend.auth.model.QuizChoices;
import com.szakdoga.backend.auth.model.QuizQuestion;
import com.szakdoga.backend.auth.model.QuizQuestionType;
import com.szakdoga.backend.auth.repositories.*;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {
    @Mock private QuizRepository quizRepository;
    @Mock private QuizQuestionRepository questionRepository;
    @Mock private QuizAttemptRepository quizAttemptRepository;
    @Mock private UserAnswerRepository userAnswerRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserChoiceAnswerRepository userChoiceAnswerRepository;
    @Mock private QuizChoicesRepository quizChoicesRepository;

    private QuizService quizService;

    @BeforeEach
    void setUp() {
        quizService = new QuizService(quizRepository, questionRepository, quizAttemptRepository,
                userAnswerRepository, userRepository, userChoiceAnswerRepository, quizChoicesRepository);
    }

    @Test
    void validatesShortAnswersIgnoringCaseAndSurroundingWhitespace() {
        QuizQuestion question = question(QuizQuestionType.SHORT_ANSWER,
                choice(1L, "Spring Boot", true));
        when(questionRepository.findById(7L)).thenReturn(Optional.of(question));

        assertTrue(quizService.validateAnswer(new AnswerCheckDTO(7L, null, "  spring boot ")));
    }

    @Test
    void rejectsSingleChoicePayloadWithMoreThanOneSelection() {
        QuizQuestion question = question(QuizQuestionType.SINGLE_CHOICE,
                choice(1L, "correct", true), choice(2L, "incorrect", false));
        when(questionRepository.findById(7L)).thenReturn(Optional.of(question));

        assertFalse(quizService.validateAnswer(new AnswerCheckDTO(7L, List.of(1L, 2L), null)));
    }

    @Test
    void rejectsDuplicateIdsInMultipleChoicePayload() {
        QuizQuestion question = question(QuizQuestionType.MULTIPLE_CHOICE,
                choice(1L, "correct", true), choice(2L, "incorrect", false));
        when(questionRepository.findById(7L)).thenReturn(Optional.of(question));

        assertFalse(quizService.validateAnswer(new AnswerCheckDTO(7L, List.of(1L, 1L), null)));
    }

    @Test
    void rejectsUnknownQuestion() {
        when(questionRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> quizService.validateAnswer(new AnswerCheckDTO(7L, null, "answer")));
    }

    private QuizQuestion question(QuizQuestionType type, QuizChoices... choices) {
        QuizQuestion question = new QuizQuestion();
        question.setQuestionType(type);
        question.setChoices(List.of(choices));
        return question;
    }

    private QuizChoices choice(Long id, String answer, boolean correct) {
        QuizChoices choice = new QuizChoices();
        choice.setId(id);
        choice.setAnswer(answer);
        choice.setCorrect(correct);
        return choice;
    }
}
