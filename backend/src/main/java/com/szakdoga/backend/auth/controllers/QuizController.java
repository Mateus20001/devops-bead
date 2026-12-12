package com.szakdoga.backend.auth.controllers;

import com.szakdoga.backend.auth.dtos.*;
import com.szakdoga.backend.auth.model.Quiz;
import com.szakdoga.backend.auth.model.QuizAttempt;
import com.szakdoga.backend.auth.model.QuizQuestion;
import com.szakdoga.backend.auth.model.QuizQuestionType;
import com.szakdoga.backend.auth.services.QuizService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/quizzes")
@CrossOrigin(origins = "http://localhost:4200")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    // BÁRKI, aki be van jelentkezve (PLAYER is), láthatja a listát
    @GetMapping
    @PreAuthorize("hasAnyRole('PLAYER', 'ADMIN')")
    public ResponseEntity<List<QuizListDTO>> getAllQuizzes() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // Return 401 if not authenticated
        }

        // Extract principal (user details)
        Object principal = authentication.getPrincipal();

        if (!(principal instanceof UserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Return 403 if principal is not a valid UserDetails instance
        }

        UserDetails userDetails = (UserDetails) principal;
        String userId = userDetails.getUsername();
        return ResponseEntity.ok(quizService.getAllQuizzes(userId));
    }

    // CSAK az ADMIN/AUTHOR hozhat létre kvízt
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Quiz> createQuiz(@RequestBody QuizCreateDTO quizDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // Return 401 if not authenticated
        }

        // Extract principal (user details)
        Object principal = authentication.getPrincipal();

        if (!(principal instanceof UserDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Return 403 if principal is not a valid UserDetails instance
        }

        UserDetails userDetails = (UserDetails) principal;
        String userId = userDetails.getUsername();
        return new ResponseEntity<>(quizService.createQuizShell(quizDto, userId), HttpStatus.CREATED);
    }

    // CSAK az ADMIN adhat hozzá kérdést
    @PostMapping("/{quizId}/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuizQuestion> addQuestionToQuiz(
            @PathVariable Long quizId,
            @RequestBody QuestionAddDTO questionDto) {
        return new ResponseEntity<>(quizService.addQuestionToQuiz(quizId, questionDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLAYER', 'ADMIN')")
    public ResponseEntity<QuizListDTO> getQuizDetails(@PathVariable Long id) {
        QuizListDTO quiz = quizService.getQuizByIdAsDTO(id);
        return ResponseEntity.ok(quiz) ;
    }


    // 4. VÁLASZ ELLENŐRZÉSE
    @PostMapping("/check-answer")
    @PreAuthorize("hasAnyRole('PLAYER', 'ADMIN')")
    public ResponseEntity<AnswerResponseDTO> checkAnswer(@RequestBody AnswerCheckDTO answerDto) {
        boolean isCorrect = quizService.validateAnswer(answerDto);
        return ResponseEntity.ok(new AnswerResponseDTO(isCorrect, isCorrect ? "Helyes válasz!" : "Sajnos nem talált."));
    }
    @GetMapping("/{quizId}/questions")
    @PreAuthorize("hasRole('ADMIN')") // Ezt korábban admin funkciónak kérted
    public ResponseEntity<List<QuizQuestion>> getQuizQuestions(@PathVariable Long quizId) {
        List<QuizQuestion> questions = quizService.getQuestionsByQuizId(quizId);
        return ResponseEntity.ok(questions);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuizListDTO> updateQuiz(@PathVariable Long id, @RequestBody QuizDTO dto) {
        return ResponseEntity.ok(quizService.updateQuiz(id, dto));
    }

    @DeleteMapping("/questions/{questionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long questionId) {
        quizService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    // Egy meglévő kérdés módosítása (opcionális, de hasznos)
    @PutMapping("/questions/{questionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<QuizQuestion> updateQuestion(@PathVariable Long questionId, @RequestBody QuestionAddDTO dto) {
        return ResponseEntity.ok(quizService.updateQuestion(questionId, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteFullQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/play")
    public ResponseEntity<QuizStartResponseDTO> startAndGetQuestions(@PathVariable Long id) {
        // 1. Megszerezzük a bejelentkezett felhasználót
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        // 2. A Service egyetlen hívással elintézi: kérdések lekérése + Attempt mentése
        QuizStartResponseDTO response = quizService.initializePlaySession(id, username);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/attempt/{attemptId}/validate")
    public ResponseEntity<Boolean> validateAndSave(
            @PathVariable Long attemptId,
            @RequestBody AnswerCheckDTO dto) {
        // Ez a metódus validál és ment is (ahogy a szervizben korábban megírtuk)
        return ResponseEntity.ok(quizService.validateAndSaveAnswer(dto, attemptId));
    }

    @PostMapping("/attempt/{attemptId}/finish")
    public ResponseEntity<FinishQuizDTO> finishQuiz(@PathVariable Long attemptId) {
        FinishQuizDTO finishedAttempt = quizService.finishQuizAttempt(attemptId);
        return ResponseEntity.ok(finishedAttempt);
    }
    @GetMapping("/popular")
    public ResponseEntity<List<PopularQuizDTO>> getPopularQuizzes() {
        List<PopularQuizDTO> popularQuizzes = quizService.getTopPopularQuizzes();
        return ResponseEntity.ok(popularQuizzes);
    }

    @GetMapping("/{id}/leaderboard")
    public ResponseEntity<List<QuizLeaderboardDTO>> getLeaderboard(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizLeaderboard(id));
    }
}