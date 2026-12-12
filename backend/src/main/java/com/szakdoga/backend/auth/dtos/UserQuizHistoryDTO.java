package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserQuizHistoryDTO {
    private Long id;
    private Long quizId;
    private String title;
    private int score;
    private int totalQuestions;
    private LocalDateTime completedAt;
    private List<UserAnswerDTO> answers;
}
