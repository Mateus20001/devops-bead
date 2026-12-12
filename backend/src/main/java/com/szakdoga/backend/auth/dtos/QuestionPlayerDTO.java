package com.szakdoga.backend.auth.dtos;

import com.szakdoga.backend.auth.model.QuizQuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
@AllArgsConstructor
@Data
public class QuestionPlayerDTO {
    long id;
    String question;
    QuizQuestionType questionType;
    List<ChoicePlayerDTO> choices;
    String imageData;
}


