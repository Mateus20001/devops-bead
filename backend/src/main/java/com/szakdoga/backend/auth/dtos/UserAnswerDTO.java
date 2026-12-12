package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAnswerDTO {
    private String questionText;
    private String userAnswer;
    private String correctAnswer;
    private boolean isCorrect;
}
