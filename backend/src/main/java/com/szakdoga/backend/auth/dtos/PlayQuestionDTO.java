package com.szakdoga.backend.auth.dtos;

import com.szakdoga.backend.auth.model.QuizQuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PlayQuestionDTO {
    Long id;
    String question;
    QuizQuestionType quizQuestionType;
    List<PlayChoiceDTO> choices;
    String imageData;
}
