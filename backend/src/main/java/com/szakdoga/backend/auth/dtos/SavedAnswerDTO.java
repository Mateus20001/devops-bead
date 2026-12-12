package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SavedAnswerDTO {
    private Long questionId;
    private String shortAnswer;
    private List<Long> selectedChoiceIds;
}