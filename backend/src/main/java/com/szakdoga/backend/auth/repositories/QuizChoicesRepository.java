package com.szakdoga.backend.auth.repositories;

import com.szakdoga.backend.auth.model.QuizChoices;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizChoicesRepository extends JpaRepository<QuizChoices, Long> {
}
