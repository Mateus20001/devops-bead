package com.szakdoga.backend.auth.model;



import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "quiz_attempt_id")
    @JsonBackReference
    private QuizAttempt quizAttempt;

    @ManyToOne
    @JoinColumn(name = "quiz_question_id")
    private QuizQuestion question;

    @Column(name = "answer")
    private String answer; // SHORT_ANSWER esetén ide kerül a szöveg

    private boolean isCorrect;

    @OneToMany(mappedBy = "userAnswer", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<UserChoiceAnswer> selectedChoices = new ArrayList<>();
}