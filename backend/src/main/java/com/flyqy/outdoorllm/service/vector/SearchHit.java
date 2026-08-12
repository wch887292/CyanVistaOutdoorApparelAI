package com.flyqy.outdoorllm.service.vector;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 向量检索命中的一个切片 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchHit {
    /** 对应 doc_chunk.id */
    private Long chunkId;
    /** 相似度得分（余弦相似度，范围约 -1~1，越大越相似） */
    private float score;
}
