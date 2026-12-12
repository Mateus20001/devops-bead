package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PopularQuizDTO {
    private Long id;
    private String title;
    private String creatorName;
    private String imageData; // Base64 kódolt kép a slideshow-hoz
    private long uniqueParticipants; // A különböző kitöltők száma
}