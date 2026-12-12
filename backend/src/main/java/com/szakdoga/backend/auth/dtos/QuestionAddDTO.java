package com.szakdoga.backend.auth.dtos;

import com.szakdoga.backend.auth.model.QuizQuestionType;
import lombok.Data;

import java.util.List;

@Data
public class QuestionAddDTO {
    String question;
    QuizQuestionType questionType;
    List<ChoiceCreateDTO> choices;

    private String imageData;
}
