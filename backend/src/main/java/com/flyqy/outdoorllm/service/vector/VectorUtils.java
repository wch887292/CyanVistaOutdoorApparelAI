package com.flyqy.outdoorllm.service.vector;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/** 向量与 JSON 互转、余弦相似度计算等通用工具 */
public final class VectorUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private VectorUtils() {}

    public static String toJson(float[] vector) {
        try {
            return MAPPER.writeValueAsString(vector);
        } catch (Exception e) {
            return null;
        }
    }

    public static float[] fromJson(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return MAPPER.readValue(json, float[].class);
        } catch (Exception e) {
            return null;
        }
    }

    public static List<Float> toFloatList(float[] vector) {
        List<Float> list = new ArrayList<>(vector.length);
        for (float v : vector) list.add(v);
        return list;
    }

    /** 余弦相似度，向量为空或维度不一致返回 0 */
    public static float cosine(float[] a, float[] b) {
        if (a == null || b == null || a.length == 0 || a.length != b.length) return 0f;
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na == 0 || nb == 0) return 0f;
        return (float) (dot / (Math.sqrt(na) * Math.sqrt(nb)));
    }
}
