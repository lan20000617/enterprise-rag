package com.enterprise.rag.service.prompt;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderTest {

    private final PromptBuilder promptBuilder = new PromptBuilder();

    @Test
    void buildSystemPromptShouldContainRequiredRules() {
        String systemPrompt = promptBuilder.buildSystemPrompt();

        assertTrue(systemPrompt.contains("企业知识库助手"));
        assertTrue(systemPrompt.contains("优先依据"));
        assertTrue(systemPrompt.contains("不允许编造"));
        assertTrue(systemPrompt.contains("明确告知用户"));
        assertTrue(systemPrompt.contains("简洁"));
    }

    @Test
    void buildUserPromptShouldContainNumberedContextsAndQuestion() {
        String prompt = promptBuilder.buildUserPrompt(
                "工作满5年有几天年假？",
                List.of("员工工作满5年可享受10天年假。", "年假需提前申请。"));

        assertTrue(prompt.contains("[1] 员工工作满5年可享受10天年假。"));
        assertTrue(prompt.contains("[2] 年假需提前申请。"));
        assertTrue(prompt.contains("用户问题：\n工作满5年有几天年假？"));
        assertFalse(prompt.contains("暂无相关参考资料"));
    }

    @Test
    void buildUserPromptShouldHandleEmptyContexts() {
        String prompt = promptBuilder.buildUserPrompt("公司地址在哪里？", List.of());

        assertTrue(prompt.contains("暂无相关参考资料"));
        assertTrue(prompt.contains("用户问题：\n公司地址在哪里？"));
    }

    @Test
    void buildUserPromptShouldHandleNullContexts() {
        String prompt = promptBuilder.buildUserPrompt("公司地址在哪里？", null);

        assertTrue(prompt.contains("暂无相关参考资料"));
        assertTrue(prompt.contains("用户问题：\n公司地址在哪里？"));
    }

    @Test
    void buildUserPromptShouldRejectBlankQuestion() {
        assertThrows(IllegalArgumentException.class,
                () -> promptBuilder.buildUserPrompt(null, List.of("参考资料")));
        assertThrows(IllegalArgumentException.class,
                () -> promptBuilder.buildUserPrompt("   ", List.of("参考资料")));
    }

    @Test
    void buildUserPromptShouldIgnoreBlankContexts() {
        String prompt = promptBuilder.buildUserPrompt(
                "年假如何申请？",
                Arrays.asList(null, "   ", "年假需在系统中提前申请。", ""));

        assertTrue(prompt.contains("[1] 年假需在系统中提前申请。"));
        assertFalse(prompt.contains("[2]"));
        assertFalse(prompt.contains("暂无相关参考资料"));
    }

    @Test
    void buildUserPromptShouldShowNoContextWhenAllContextsAreBlank() {
        String prompt = promptBuilder.buildUserPrompt(
                "年假如何申请？",
                Arrays.asList(null, "   ", ""));

        assertTrue(prompt.contains("暂无相关参考资料"));
        assertTrue(prompt.contains("用户问题：\n年假如何申请？"));
    }
}
