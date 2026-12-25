package com.enterprise.rag.service.rag;

import com.enterprise.rag.dto.KnowledgeChunkSearchResult;
import com.enterprise.rag.service.KnowledgeVectorSearchService;
import com.enterprise.rag.service.chat.ChatService;
import com.enterprise.rag.service.prompt.PromptBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * 单轮 RAG 问答服务。
 */
@Service
@RequiredArgsConstructor
public class RagChatService {

    private static final int TOP_K = 3;

    private final KnowledgeVectorSearchService searchService;

    private final ChatService chatService;

    private final PromptBuilder promptBuilder;

    /**
     * 基于知识库检索结果进行单轮问答。
     *
     * @param knowledgeBaseId 知识库 ID
     * @param question        用户问题
     * @return 大模型生成的回答
     */
    public String chat(Long knowledgeBaseId, String question) {
        validateQuestion(knowledgeBaseId, question);
        Prompts prompts = buildPrompts(knowledgeBaseId, question);
        return chatService.chat(prompts.systemPrompt(), prompts.userPrompt());
    }

    /**
     * 基于知识库检索结果进行单轮流式问答。
     *
     * @param knowledgeBaseId 知识库 ID
     * @param question        用户问题
     * @param onToken         每收到一个文本片段时的回调
     */
    public void chatStream(Long knowledgeBaseId, String question, Consumer<String> onToken) {
        validateQuestion(knowledgeBaseId, question);
        if (onToken == null) {
            throw new IllegalArgumentException("onToken 不能为空");
        }
        Prompts prompts = buildPrompts(knowledgeBaseId, question);
        chatService.chatStream(prompts.systemPrompt(), prompts.userPrompt(), onToken);
    }

    private void validateQuestion(Long knowledgeBaseId, String question) {
        if (knowledgeBaseId == null) {
            throw new IllegalArgumentException("知识库ID不能为空");
        }
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("问题不能为空");
        }
    }

    private Prompts buildPrompts(Long knowledgeBaseId, String question) {
        List<KnowledgeChunkSearchResult> results = searchService.search(knowledgeBaseId, question, TOP_K);
        List<String> contexts = results == null
                ? List.of()
                : results.stream()
                        .filter(Objects::nonNull)
                        .map(KnowledgeChunkSearchResult::getContent)
                        .toList();
        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(question, contexts);
        return new Prompts(systemPrompt, userPrompt);
    }

    private record Prompts(String systemPrompt, String userPrompt) {
    }
}
