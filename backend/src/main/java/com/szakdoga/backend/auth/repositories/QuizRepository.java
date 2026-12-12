package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}
