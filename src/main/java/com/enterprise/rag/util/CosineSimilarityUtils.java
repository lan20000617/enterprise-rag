package com.enterprise.rag.util;

import java.util.List;

/**
 * 余弦相似度计算工具类。
 */
public final class CosineSimilarityUtils {

    private CosineSimilarityUtils() {
    }

    /**
     * 计算两个向量之间的余弦相似度。
     *
     * @param vectorA 第一个向量，不能为 null 或空
     * @param vectorB 第二个向量，不能为 null 或空，且维度必须与 vectorA 一致
     * @return 两个向量的余弦相似度，取值范围为 [-1, 1]
     * @throws IllegalArgumentException 如果任一向量为 null、为空、维度不一致或为零向量
     */
    public static double cosineSimilarity(List<Double> vectorA, List<Double> vectorB) {
        if (vectorA == null || vectorB == null) {
            throw new IllegalArgumentException("向量不能为 null");
        }
        if (vectorA.isEmpty() || vectorB.isEmpty()) {
            throw new IllegalArgumentException("向量不能为空");
        }
        if (vectorA.size() != vectorB.size()) {
            throw new IllegalArgumentException("向量维度必须一致");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.size(); i++) {
            double a = vectorA.get(i);
            double b = vectorB.get(i);
            dotProduct += a * b;
            normA += a * a;
            normB += b * b;
        }

        if (normA == 0.0 || normB == 0.0) {
            throw new IllegalArgumentException("向量不能为零向量");
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
