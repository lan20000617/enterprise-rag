package com.enterprise.rag.service.prompt;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * RAG 问答提示词构建器。
 */
@Component
public class PromptBuilder {

    /**
     * 构建系统提示词。
     *
     * @return 系统提示词
     */
    public String buildSystemPrompt() {
        return """
                你是企业知识库助手。
                请优先依据提供的知识库资料回答用户问题。
                不允许编造知识库中不存在的信息。
                如果知识库资料不足以回答问题，请明确告知用户。
                回答应准确、简洁、清晰。
                """;
    }

    /**
     * 构建用户提示词，包含检索到的参考资料和用户问题。
     *
     * @param question 用户问题
     * @param contexts 检索到的知识片段
     * @return 用户提示词
     */
    public String buildUserPrompt(String question, List<String> contexts) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("问题不能为空");
        }

        List<String> validContexts = new ArrayList<>();
        if (contexts != null) {
            for (String context : contexts) {
                if (context != null && !context.isBlank()) {
                    validContexts.add(context.trim());
                }
            }
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append("参考资料：\n");
        if (validContexts.isEmpty()) {
            prompt.append("暂无相关参考资料。\n");
        } else {
            for (int i = 0; i < validContexts.size(); i++) {
                prompt.append("[").append(i + 1).append("] ")
                        .append(validContexts.get(i)).append("\n");
            }
        }

        prompt.append("\n用户问题：\n").append(question.trim());
        return prompt.toString();
    }
}
