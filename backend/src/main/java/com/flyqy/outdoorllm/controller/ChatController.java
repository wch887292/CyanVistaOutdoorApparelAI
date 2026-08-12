package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.dto.ApiResponse;
import com.flyqy.outdoorllm.dto.ChatRequest;
import com.flyqy.outdoorllm.dto.ChatResponse;
import com.flyqy.outdoorllm.dto.CreateSessionRequest;
import com.flyqy.outdoorllm.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/send")
    public ApiResponse<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ApiResponse.success(chatService.chat(request));
    }

    @PostMapping("/session")
    public ApiResponse<Long> createSession(@RequestBody CreateSessionRequest req) {
        return ApiResponse.success(chatService.createSession(req.getTitle(), req.getCategory()));
    }

    @GetMapping("/session/{id}/messages")
    public ApiResponse<?> getMessages(@PathVariable Long id) {
        return ApiResponse.success(chatService.getSessionMessages(id));
    }

    @GetMapping("/sessions")
    public ApiResponse<?> listSessions() {
        return ApiResponse.success(chatService.listSessions());
    }

    @DeleteMapping("/session/{id}")
    public ApiResponse<Void> deleteSession(@PathVariable Long id) {
        chatService.deleteSession(id);
        return ApiResponse.success(null);
    }
}
