package com.flyqy.outdoorllm.service.vector;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AAO - 自动化验收测试 #5：向量余弦相似度计算验证
 */
class VectorUtilsTest {

    @Test
    void cosineSimilaritySameVectorIsOne() {
        float[] v = {1.0f, 2.0f, 3.0f};
        double sim = VectorUtils.cosineSimilarity(v, v);
        assertEquals(1.0, sim, 0.0001);
    }

    @Test
    void cosineSimilarityOrthogonalVectorsIsZero() {
        float[] a = {1.0f, 0.0f, 0.0f};
        float[] b = {0.0f, 1.0f, 0.0f};
        double sim = VectorUtils.cosineSimilarity(a, b);
        assertEquals(0.0, sim, 0.0001);
    }

    @Test
    void cosineSimilarityOppositeVectorsIsNegativeOne() {
        float[] a = {1.0f, 0.0f};
        float[] b = {-1.0f, 0.0f};
        double sim = VectorUtils.cosineSimilarity(a, b);
        assertEquals(-1.0, sim, 0.0001);
    }

    @Test
    void normalizeVector() {
        float[] v = {3.0f, 4.0f};
        float[] normalized = VectorUtils.normalize(v);
        double magnitude = Math.sqrt(normalized[0] * normalized[0] + normalized[1] * normalized[1]);
        assertEquals(1.0, magnitude, 0.0001);
    }
}
