package com.enterprise.rag.controller;

import com.enterprise.rag.dto.RagChatRequest;
import com.enterprise.rag.service.rag.RagChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor

public class RagChatController {

    private final RagChatService ragChatService;

    private final ThreadPoolTaskExecutor ragChatStreamExecutor;

    @PostMapping("/chat")
    public Map<String, Object> chat(@Valid @RequestBody RagChatRequest request) {
        String answer = ragChatService.chat(request.getKnowledgeBaseId(), request.getQuestion());
        return success("问答成功", answer);
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody RagChatRequest request) {
        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean closed = new AtomicBoolean(false);

        emitter.onCompletion(() -> closed.set(true));
        emitter.onTimeout(() -> {
            closed.set(true);
            emitter.complete();
        });
        emitter.onError(ex -> closed.set(true));

        ragChatStreamExecutor.execute(() -> {
            try {
                ragChatService.chatStream(
                        request.getKnowledgeBaseId(),
                        request.getQuestion(),
                        token -> {
                            if (closed.get()) {
                                return;
                            }
                            try {
                                emitter.send(SseEmitter.event().data(token));
                            } catch (IOException | IllegalStateException ex) {
                                closed.set(true);
                                throw new IllegalStateException("客户端连接已断开", ex);
                            }
                        });
                if (!closed.get()) {
                    emitter.complete();
                }
            } catch (Exception ex) {
                if (!closed.get()) {
                    emitter.completeWithError(ex);
                }
            }
        });

        return emitter;
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
