package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
        // Spring Data JPA automatikusan generálja a lekérdezést a név alapján
        List<QuizQuestion> findByQuizId(Long quizId);


}
