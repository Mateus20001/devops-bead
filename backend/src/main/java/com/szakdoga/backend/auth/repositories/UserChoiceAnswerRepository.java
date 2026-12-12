package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.UserChoiceAnswer;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserChoiceAnswerRepository extends JpaRepository<UserChoiceAnswer, Long> {
    @Modifying
    @Transactional
    void deleteByUserAnswerId(Long userAnswerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserChoiceAnswer uca WHERE uca.userAnswer IS NULL")
    void deleteOrphanedAnswers();
}
