package com.szakdoga.backend.auth.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_choice_answer")
public class UserChoiceAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = true) // Engedélyezzük a null értéket
    @JoinColumn(name = "user_answer_id", nullable = true)
    @JsonBackReference
    private UserAnswer userAnswer;

    @ManyToOne
    @JoinColumn(name = "choice_id")
    private QuizChoices choice;
}