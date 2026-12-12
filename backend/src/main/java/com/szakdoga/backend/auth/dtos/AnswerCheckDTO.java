package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class AnswerCheckDTO {
    Long questionId;
    List<Long> choiceIds;// Lista a többválasztós kérdésekhez
    String shortAnswer;
}
