package com.flyqy.outdoorllm.repository;

import com.flyqy.outdoorllm.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
}
