package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FinishQuizDTO {
    private Long attemptId;
    private String quizTitle;
    private int totalScore;         // Helyes válaszok száma
    private int totalQuestions;     // Összes kérdés száma
    private double percentage;      // Százalék (pl. 85.5)
    private LocalDateTime completedAt;
    private String feedbackMessage; // Dinamikus szöveg a százalék alapján
    private int rank;
}