package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.UserAnswer;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Arrays;
import java.util.Optional;

import java.util.*;

public interface UserAnswerRepository extends JpaRepository<UserAnswer, Long> {
    boolean existsByQuizAttemptIdAndQuestionId(Long attemptId, Long questionId);

    Optional<UserAnswer> findByQuizAttemptIdAndQuestionId(Long attemptId, Long questionId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_choice_answer WHERE user_answer_id = :userAnswerId", nativeQuery = true)
    void deleteUserChoiceAnswers(Long userAnswerId);

    ArrayList<UserAnswer> findByQuizAttemptId(Long attemptId);
}
