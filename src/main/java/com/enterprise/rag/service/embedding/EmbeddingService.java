package com.enterprise.rag.service.embedding;

import java.util.List;

/**
 * 文本向量化服务。
 */
public interface EmbeddingService {

    /**
     * 将输入文本转换为向量。
     *
     * @param text 需要向量化的文本
     * @return 输入文本生成的向量
     */
    List<Double> embed(String text);
}
