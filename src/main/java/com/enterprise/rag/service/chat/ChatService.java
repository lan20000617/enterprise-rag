package com.enterprise.rag.service.chat;

import java.util.function.Consumer;

/**
 * 文本生成服务。
 */
public interface ChatService {

    /**
     * 根据系统提示词和用户输入生成文本。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户输入内容
     * @return 模型生成的文本
     */
    String chat(String systemPrompt, String userPrompt);

    /**
     * 根据系统提示词和用户输入以流式方式生成文本。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户输入内容
     * @param onToken      每收到一个文本片段时的回调
     */
    void chatStream(String systemPrompt, String userPrompt, Consumer<String> onToken);
}
