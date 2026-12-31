package com.speakup.oralpractice.repository;

import com.speakup.oralpractice.entity.OralSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OralSessionRepository
        extends JpaRepository<OralSession, String> {

    List<OralSession> findByUserIdOrderByCompletedAtDesc(String userId);
}