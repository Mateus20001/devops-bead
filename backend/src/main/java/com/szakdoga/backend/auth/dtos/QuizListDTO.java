package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuizListDTO {
    private Long id;
    private String title;
    private String description;
    private String authorName;
    private String imageData; // Base64 kódolt kép
    private boolean started;
}