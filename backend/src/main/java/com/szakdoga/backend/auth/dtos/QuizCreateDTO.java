package com.szakdoga.backend.auth.dtos;

import lombok.Data;

@Data
public class QuizCreateDTO {

    private String title;
    private String description;

    private String imageData;
}
