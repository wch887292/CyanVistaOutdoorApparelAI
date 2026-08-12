package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.ChatMessageDTO;
import com.flyqy.outdoorllm.dto.ChatRequest;
import com.flyqy.outdoorllm.dto.ChatResponse;
import com.flyqy.outdoorllm.dto.SessionVO;

import java.util.List;

public interface ChatService {
    ChatResponse chat(ChatRequest request);
    Long createSession(String title, String category);
    List<ChatMessageDTO> getSessionMessages(Long sessionId);
    List<SessionVO> listSessions();
    void deleteSession(Long sessionId);
}
