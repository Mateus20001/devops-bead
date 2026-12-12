package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.QuizAttempt;
import com.szakdoga.backend.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    Optional<QuizAttempt> findByQuizIdAndUserUsernameAndCompletedAtIsNull(Long quizId, String username);


    List<QuizAttempt> findAllByUserOrderByCompletedAtDesc(User user);
}
