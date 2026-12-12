package com.szakdoga.backend.auth.services;

import com.szakdoga.backend.auth.dtos.*;
import com.szakdoga.backend.auth.model.*;
import com.szakdoga.backend.auth.repositories.*;
import com.szakdoga.backend.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final UserRepository userRepository;
    private final UserChoiceAnswerRepository userChoiceAnswerRepository;
    private final QuizChoicesRepository quizChoicesRepository;

    public QuizService(QuizRepository quizRepository, QuizQuestionRepository questionRepository, QuizAttemptRepository quizAttemptRepository, UserAnswerRepository userAnswerRepository, UserRepository userRepository, UserChoiceAnswerRepository userChoiceAnswerRepository, QuizChoicesRepository quizChoicesRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.userAnswerRepository = userAnswerRepository;
        this.userRepository = userRepository;
        this.userChoiceAnswerRepository = userChoiceAnswerRepository;
        this.quizChoicesRepository = quizChoicesRepository;
    }

    // --- ADMIN FUNKCIÓK ---

    @Transactional
    public Quiz createQuizShell(QuizCreateDTO dto, String userId) {
        Quiz quiz = new Quiz();
        quiz.setTitle(dto.getTitle());
        quiz.setAuthorName(userId);
        quiz.setDescription(dto.getDescription());
        quiz.setImageData(dto.getImageData()); // ÚJ: Kép mentése
        quiz.setUpdatedAt(LocalDateTime.now());
        return quizRepository.save(quiz);
    }

    @Transactional
    public QuizQuestion addQuestionToQuiz(Long quizId, QuestionAddDTO dto) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Kvíz nem található: " + quizId));

        validateQuestionConstraints(dto);

        QuizQuestion newQuestion = new QuizQuestion();
        newQuestion.setQuestion(dto.getQuestion());
        newQuestion.setQuestionType(dto.getQuestionType());
        newQuestion.setImageData(dto.getImageData()); // ÚJ: Kép mentése
        newQuestion.setQuiz(quiz);

        List<QuizChoices> choices = dto.getChoices().stream().map(choiceDto -> {
            QuizChoices choice = new QuizChoices();
            choice.setAnswer(choiceDto.getAnswer());
            if (newQuestion.getQuestionType() == QuizQuestionType.SHORT_ANSWER) {
                choice.setCorrect(true);
            } else {
                choice.setCorrect(choiceDto.isCorrect());
            }
            choice.setQuizQuestion(newQuestion);
            return choice;
        }).collect(Collectors.toList());

        newQuestion.setChoices(choices);
        return questionRepository.save(newQuestion);
    }

    // Validációs logika a kérésekhez
    private void validateQuestionConstraints(QuestionAddDTO dto) {
        if (dto.getQuestionType() == QuizQuestionType.SHORT_ANSWER) {
            if (dto.getChoices().size() != 1) {
                throw new IllegalArgumentException("Rövid válaszos kérdéshez pontosan egy válaszlehetőség kell!");
            }
        }

        if (dto.getQuestionType() == QuizQuestionType.SINGLE_CHOICE) {
            long correctCount = dto.getChoices().stream().filter(ChoiceCreateDTO::isCorrect).count();
            if (correctCount != 1) {
                throw new IllegalArgumentException("Egyválasztós kérdésnél pontosan egy helyes választ kell megadni!");
            }
        }

        if (dto.getQuestionType() == QuizQuestionType.MULTIPLE_CHOICE) {
            boolean hasCorrect = dto.getChoices().stream().anyMatch(ChoiceCreateDTO::isCorrect);
            if (!hasCorrect) {
                throw new IllegalArgumentException("Többválasztós kérdésnél legalább egy helyes válasznak lennie kell!");
            }
        }
    }

    // --- PLAYER ÉS KÖZÖS FUNKCIÓK ---

    @Transactional(readOnly = true)
    public List<QuizListDTO> getAllQuizzes(String currentUsername) {
        return quizRepository.findAll().stream()
                .map(quiz -> {
                    QuizListDTO dto = mapToQuizListDTO(quiz);
                    // Megnézzük, van-e befejezetlen próbálkozása
                    boolean isStarted = quizAttemptRepository
                            .findByQuizIdAndUserUsernameAndCompletedAtIsNull(quiz.getId(), currentUsername)
                            .isPresent();
                    dto.setStarted(isStarted);
                    return dto;
                }).collect(Collectors.toList());
    }

    private QuizListDTO mapToQuizListDTO(Quiz quiz) {
        return QuizListDTO.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                // Ha a User entitásodban 'username' vagy 'fullName' van, azt használd:
                .authorName(quiz.getAuthorName() != null ? quiz.getAuthorName() : "Nincs készítő")
                .imageData(quiz.getImageData())
                .build();
    }

    @Transactional(readOnly = true)
    public QuizListDTO getQuizByIdAsDTO(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Kvíz nem található: " + id));

        return mapToQuizListDTO(quiz);
    }

    @Transactional(readOnly = true)
    public List<QuizQuestion> getQuestionsByQuizId(Long quizId) {
        // Ellenőrizzük, létezik-e a kvíz, hogy ne csak üres listát adjunk vissza hiba esetén
        if (!quizRepository.existsById(quizId)) {
            throw new EntityNotFoundException("Kvíz nem található ezzel az id-val: " + quizId);
        }
        return questionRepository.findByQuizId(quizId);
    }

    @Transactional
    public boolean validateAnswer(AnswerCheckDTO dto) {
        QuizQuestion question = questionRepository.findById(dto.getQuestionId())
                .orElseThrow(() -> new EntityNotFoundException("Kérdés nem található"));

        return switch (question.getQuestionType()) {
            case SHORT_ANSWER -> validateShortAnswer(question, dto.getShortAnswer());
            case SINGLE_CHOICE -> validateSingleChoice(question, dto.getChoiceIds());
            case MULTIPLE_CHOICE -> validateMultipleChoice(question, dto.getChoiceIds());
        };
    }

    private boolean validateShortAnswer(QuizQuestion question, String answer) {
        if (answer == null || question.getChoices().isEmpty()) return false;
        String expected = question.getChoices().get(0).getAnswer();
        return expected.trim().equalsIgnoreCase(answer.trim());
    }

    private boolean validateSingleChoice(QuizQuestion question, List<Long> choiceIds) {
        if (choiceIds == null || choiceIds.size() != 1) return false;
        Long selectedId = choiceIds.get(0);
        return question.getChoices().stream()
                .anyMatch(c -> c.getId().equals(selectedId) && c.isCorrect());
    }

    private boolean validateMultipleChoice(QuizQuestion question, List<Long> selectedIds) {
        if (selectedIds == null) return false;

        // Az összes helyes válasz ID-ja az adatbázisból
        Set<Long> correctIds = question.getChoices().stream()
                .filter(QuizChoices::isCorrect)
                .map(QuizChoices::getId)
                .collect(Collectors.toSet());

        // Akkor helyes, ha a beküldött ID-k pontosan megegyeznek a helyes ID-kkal
        Set<Long> selectedIdSet = new HashSet<>(selectedIds);
        return selectedIdSet.size() == selectedIds.size() && correctIds.equals(selectedIdSet);
    }

    @Transactional
    public void deleteQuiz(Long id) {
        quizRepository.deleteById(id);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    @Transactional
    public QuizListDTO updateQuiz(Long id, QuizDTO dto) throws ResourceNotFoundException {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        quiz.setTitle(dto.getTitle());
        quiz.setDescription(dto.getDescription());
        quiz.setImageData(dto.getImageData()); // ÚJ: Kép frissítése
        Quiz quiz1 = quizRepository.save(quiz);
        QuizListDTO quizListDTO = new QuizListDTO();
        quizListDTO.setId(quiz1.getId());
        quizListDTO.setTitle(quiz1.getTitle());
        quizListDTO.setDescription(quiz1.getDescription());
        quizListDTO.setImageData(quiz1.getImageData());
        return quizListDTO;
    }

    @Transactional
    public QuizQuestion updateQuestion(Long questionId, QuestionAddDTO dto) {
        QuizQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Kérdés nem található: " + questionId));

        validateQuestionConstraints(dto);

        question.setQuestion(dto.getQuestion());
        question.setQuestionType(dto.getQuestionType());
        question.setImageData(dto.getImageData()); // ÚJ: Kép frissítése

        question.getChoices().clear();

        if (dto.getChoices() != null) {
            for (ChoiceCreateDTO cDto : dto.getChoices()) {
                QuizChoices choice = new QuizChoices();
                choice.setAnswer(cDto.getAnswer());
                if (question.getQuestionType() == QuizQuestionType.SHORT_ANSWER) {
                    choice.setCorrect(true);
                } else {
                    choice.setCorrect(cDto.isCorrect());
                }
                choice.setQuizQuestion(question);
                question.getChoices().add(choice);
            }
        }

        return questionRepository.save(question);
    }

    @Transactional(readOnly = true)
    public List<PlayQuestionDTO> getQuestionsForPlay(Long quizId) {
        List<QuizQuestion> questions = questionRepository.findByQuizId(quizId);
        Collections.shuffle(questions);

        return questions.stream().map(q -> {
            List<PlayChoiceDTO> choiceDTOs = List.of();
            // SHORT_ANSWER esetén üres listát küldünk
            if (q.getQuestionType() != QuizQuestionType.SHORT_ANSWER) {
                List<QuizChoices> choices = q.getChoices();
                Collections.shuffle(choices);
                choiceDTOs = choices.stream()
                        .map(c -> new PlayChoiceDTO(c.getId(), c.getAnswer()))
                        .collect(Collectors.toList());
            }
            return new PlayQuestionDTO(q.getId(), q.getQuestion(), q.getQuestionType(), choiceDTOs, q.getImageData());
        }).collect(Collectors.toList());
    }
    // --- JÁTÉK ÉS MENTÉS LOGIKA ---

    @Transactional
    public boolean validateAndSaveAnswer(AnswerCheckDTO dto, Long attemptId) {
        // Ellenőrizzük, van-e már válasz erre a kérdésre ebben a próbálkozásban
        if (userAnswerRepository.findByQuizAttemptIdAndQuestionId(attemptId, dto.getQuestionId()).isPresent()) {
            throw new IllegalStateException("Erre a kérdésre már adtál választ, nem módosíthatod!");
        }

        QuizAttempt attempt = quizAttemptRepository.findById(attemptId).orElseThrow();
        QuizQuestion question = questionRepository.findById(dto.getQuestionId()).orElseThrow();

        // Validáció (marad a régi switch)
        boolean isCorrect = switch (question.getQuestionType()) {
            case SHORT_ANSWER -> validateShortAnswer(question, dto.getShortAnswer());
            case SINGLE_CHOICE -> validateSingleChoice(question, dto.getChoiceIds());
            case MULTIPLE_CHOICE -> validateMultipleChoice(question, dto.getChoiceIds());
        };

        UserAnswer userAnswer = new UserAnswer();
        userAnswer.setQuizAttempt(attempt);
        userAnswer.setQuestion(question);
        userAnswer.setCorrect(isCorrect);
        userAnswer.setAnswer(dto.getShortAnswer());

        UserAnswer savedUserAnswer = userAnswerRepository.save(userAnswer);

        // Választások mentése
        if (dto.getChoiceIds() != null && !dto.getChoiceIds().isEmpty()) {
            List<UserChoiceAnswer> newChoices = dto.getChoiceIds().stream()
                    .map(choiceId -> {
                        UserChoiceAnswer uca = new UserChoiceAnswer();
                        uca.setUserAnswer(savedUserAnswer);
                        uca.setChoice(quizChoicesRepository.findById(choiceId).orElseThrow());
                        return uca;
                    }).collect(Collectors.toList());
            userChoiceAnswerRepository.saveAll(newChoices);
        }

        // Pontszám növelése (mivel nincs felülírás, csak hozzáadunk)
        if (isCorrect) {
            attempt.setTotalScore(attempt.getTotalScore() + 1);
            quizAttemptRepository.save(attempt);
        }

        return isCorrect;
    }

    @Transactional
    public FinishQuizDTO finishQuizAttempt(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new EntityNotFoundException("Attempt not found: " + attemptId));

        if (attempt.getCompletedAt() == null) {
            attempt.setCompletedAt(LocalDateTime.now());
            quizAttemptRepository.saveAndFlush(attempt);
        }

        // Itt a trükk: Kézzel másoljuk át az adatokat a DTO-ba,
        // így nem érintjük a Quiz entitás LOB mezőit a válaszban.
        Quiz quiz = attempt.getQuiz();
        int totalQuestions = quiz.getQuizQuestions().size();
        double percentage = ((double) attempt.getTotalScore() / totalQuestions) * 100;
        List<QuizLeaderboardDTO> leaderboard = getQuizLeaderboard(quiz.getId());

        int rank = 0;
        for (int i = 0; i < leaderboard.size(); i++) {
            if (leaderboard.get(i).getUsername().equals(attempt.getUser().getUsername())) {
                rank = i + 1;
                break;
            }
        }
        return FinishQuizDTO.builder()
                .attemptId(attempt.getId())
                .quizTitle(quiz.getTitle())
                .totalScore(attempt.getTotalScore())
                .totalQuestions(totalQuestions)
                .percentage(Math.round(percentage * 100.0) / 100.0)
                .completedAt(attempt.getCompletedAt())
                .feedbackMessage(getFeedback(percentage))
                .rank(rank)
                .build();
    }

    private String getFeedback(double p) {
        if (p == 100) return "Tökéletes! 🏆";
        if (p >= 80) return "Kiváló munka! ✨";
        if (p >= 50) return "Szép teljesítmény! 👍";
        return "Legközelebb jobban sikerül! 💪";
    }

    @Transactional
    public QuizStartResponseDTO initializePlaySession(Long quizId, String username) {
        List<PlayQuestionDTO> questions = getQuestionsForPlay(quizId);
        Optional<QuizAttempt> existingAttempt = quizAttemptRepository
                .findByQuizIdAndUserUsernameAndCompletedAtIsNull(quizId, username);

        List<SavedAnswerDTO> savedAnswers = new ArrayList<>();
        Long attemptId;
        int score = 0;
        if (existingAttempt.isPresent()) {
            attemptId = existingAttempt.get().getId();
            score = existingAttempt.get().getTotalScore();
            // Összeszedjük az eddigi válaszokat
            savedAnswers = userAnswerRepository.findByQuizAttemptId(attemptId).stream()
                    .map(ua -> new SavedAnswerDTO(
                            ua.getQuestion().getId(),
                            ua.getAnswer(),
                            ua.getSelectedChoices().stream()
                                    .map(c -> c.getChoice().getId())
                                    .collect(Collectors.toList())
                    )).collect(Collectors.toList());
        } else {
            // Új próbálkozás létrehozása (marad a régi kód)
            Quiz quiz = quizRepository.findById(quizId).orElseThrow();
            User user = userRepository.findByUsername(username).orElseThrow();
            QuizAttempt attempt = new QuizAttempt();
            attempt.setQuiz(quiz);
            attempt.setUser(user);
            attempt.setTotalScore(0);
            attemptId = quizAttemptRepository.save(attempt).getId();
        }

        return new QuizStartResponseDTO(attemptId, questions, savedAnswers, score);
    }

    public List<PopularQuizDTO> getTopPopularQuizzes() {
        // 1. Lekérjük az összes kvízt az adatbázisból
        List<Quiz> allQuizzes = quizRepository.findAll();

        return allQuizzes.stream()
                .map(quiz -> {
                    // 2. Kiszámoljuk az egyedi kitöltők számát minden kvízhez
                    long uniqueUsers = quiz.getAttempts().stream()
                            .map(attempt -> attempt.getUser().getUsername())
                            .distinct()
                            .count();

                    // 3. Átalakítjuk DTO-vá
                    return PopularQuizDTO.builder()
                            .id(quiz.getId())
                            .title(quiz.getTitle())
                            .creatorName(quiz.getAuthorName())
                            .imageData(quiz.getImageData())
                            .uniqueParticipants(uniqueUsers)
                            .build();
                })
                // 4. Sorba rendezzük csökkenő sorrendben a kitöltők száma alapján
                .sorted((a, b) -> Long.compare(b.getUniqueParticipants(), a.getUniqueParticipants()))
                // 5. Csak az első 5-öt tartjuk meg
                .limit(5)
                .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<QuizLeaderboardDTO> getQuizLeaderboard(Long quizId) {
        // 1. Ellenőrizzük, létezik-e a kvíz
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Kvíz nem található: " + quizId));

        // 2. Lekérjük az összes befejezett próbálkozást a kvízhez
        // (Ha a Quiz entitásban van getAttempts() kapcsolat, azt használjuk)
        return quiz.getAttempts().stream()
                .filter(attempt -> attempt.getCompletedAt() != null) // Csak a befejezetteket nézzük
                .collect(Collectors.groupingBy(
                        attempt -> attempt.getUser().getUsername(), // Csoportosítás felhasználónév szerint
                        Collectors.maxBy(Comparator.comparingInt(QuizAttempt::getTotalScore)) // Legmagasabb pont kiválasztása
                ))
                .entrySet().stream()
                .map(entry -> QuizLeaderboardDTO.builder()
                        .username(entry.getKey())
                        .topScore(entry.getValue().map(QuizAttempt::getTotalScore).orElse(0))
                        .build())
                // 3. Sorba rendezés: pontszám szerint csökkenő, azon belül név szerint növekvő
                .sorted(Comparator.comparingInt(QuizLeaderboardDTO::getTopScore).reversed()
                        .thenComparing(QuizLeaderboardDTO::getUsername))
                .collect(Collectors.toList());
    }
}