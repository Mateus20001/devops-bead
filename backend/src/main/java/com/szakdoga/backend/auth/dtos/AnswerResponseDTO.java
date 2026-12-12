package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class AnswerResponseDTO {
    boolean correct;
    String message;
}
