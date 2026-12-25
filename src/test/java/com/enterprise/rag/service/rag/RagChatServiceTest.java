package com.enterprise.rag.service.rag;

import com.enterprise.rag.dto.KnowledgeChunkSearchResult;
import com.enterprise.rag.service.KnowledgeVectorSearchService;
import com.enterprise.rag.service.chat.ChatService;
import com.enterprise.rag.service.prompt.PromptBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RagChatServiceTest {

    @Mock
    private KnowledgeVectorSearchService searchService;

    @Mock
    private ChatService chatService;

    @Mock
    private PromptBuilder promptBuilder;

    @InjectMocks
    private RagChatService ragChatService;

    private KnowledgeChunkSearchResult result(String content) {
        KnowledgeChunkSearchResult result = new KnowledgeChunkSearchResult();
        result.setContent(content);
        return result;
    }

    @Test
    void chatShouldReturnAnswer() {
        when(searchService.search(1L, "年假有几天？", 3))
                .thenReturn(List.of(result("工作满5年有10天年假。")));
        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。")))
                .thenReturn("user");
        when(chatService.chat("system", "user")).thenReturn("工作满5年有10天年假。");

        String answer = ragChatService.chat(1L, "年假有几天？");

        assertEquals("工作满5年有10天年假。", answer);
        verify(searchService).search(1L, "年假有几天？", 3);
        verify(promptBuilder).buildSystemPrompt();
        verify(promptBuilder).buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。"));
        verify(chatService).chat("system", "user");
    }

    @Test
    void chatShouldFilterNullSearchResults() {
        when(searchService.search(1L, "年假有几天？", 3))
                .thenReturn(Arrays.asList(null, result("工作满5年有10天年假。")));
        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。")))
                .thenReturn("user");
        when(chatService.chat("system", "user")).thenReturn("answer");

        String answer = ragChatService.chat(1L, "年假有几天？");

        assertEquals("answer", answer);
        verify(promptBuilder).buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。"));
    }

    @Test
    void chatShouldHandleEmptySearchResults() {
        when(searchService.search(1L, "年假有几天？", 3)).thenReturn(List.of());
        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildUserPrompt("年假有几天？", List.of())).thenReturn("user");
        when(chatService.chat("system", "user")).thenReturn("暂无相关信息");

        String answer = ragChatService.chat(1L, "年假有几天？");

        assertEquals("暂无相关信息", answer);
        verify(promptBuilder).buildUserPrompt("年假有几天？", List.of());
    }

    @Test
    void chatShouldRejectInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> ragChatService.chat(null, "问题"));
        assertThrows(IllegalArgumentException.class, () -> ragChatService.chat(1L, null));
        assertThrows(IllegalArgumentException.class, () -> ragChatService.chat(1L, "   "));
        verifyNoInteractions(searchService, promptBuilder, chatService);
    }

    @Test
    void chatStreamShouldCallChatStream() {
        when(searchService.search(1L, "年假有几天？", 3))
                .thenReturn(List.of(result("工作满5年有10天年假。")));
        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。")))
                .thenReturn("user");
        Consumer<String> onToken = token -> {
        };

        ragChatService.chatStream(1L, "年假有几天？", onToken);

        verify(chatService).chatStream("system", "user", onToken);
    }

    @Test
    void chatStreamShouldPassTokensToCallback() {
        when(searchService.search(1L, "年假有几天？", 3))
                .thenReturn(List.of(result("工作满5年有10天年假。")));
        when(promptBuilder.buildSystemPrompt()).thenReturn("system");
        when(promptBuilder.buildUserPrompt("年假有几天？", List.of("工作满5年有10天年假。")))
                .thenReturn("user");
        doAnswer(invocation -> {
            Consumer<String> callback = invocation.getArgument(2);
            callback.accept("工作满5年");
            callback.accept("有10天年假。");
            return null;
        }).when(chatService).chatStream(eq("system"), eq("user"), any());

        List<String> tokens = new ArrayList<>();
        ragChatService.chatStream(1L, "年假有几天？", tokens::add);

        assertEquals(List.of("工作满5年", "有10天年假。"), tokens);
        verify(chatService).chatStream(eq("system"), eq("user"), any());
    }

    @Test
    void chatStreamShouldRejectNullCallback() {
        assertThrows(IllegalArgumentException.class,
                () -> ragChatService.chatStream(1L, "年假有几天？", null));
        verifyNoInteractions(searchService, promptBuilder, chatService);
    }

    @Test
    void chatStreamShouldRejectInvalidParameters() {
        Consumer<String> onToken = token -> {
        };
        assertThrows(IllegalArgumentException.class,
                () -> ragChatService.chatStream(null, "问题", onToken));
        assertThrows(IllegalArgumentException.class,
                () -> ragChatService.chatStream(1L, "   ", onToken));
        verifyNoInteractions(searchService, promptBuilder, chatService);
    }
}
