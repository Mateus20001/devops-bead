package com.szakdoga.backend.auth.dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizStartResponseDTO {
    Long attemptId;
    List<PlayQuestionDTO> playQuestions;
    private List<SavedAnswerDTO> savedAnswers;
    int score;
}
