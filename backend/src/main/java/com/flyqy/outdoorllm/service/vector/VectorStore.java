package com.flyqy.outdoorllm.service.vector;

import java.util.List;

/**
 * 向量存储抽象：解耦具体向量库实现。
 * 默认实现 {@link MySqlVectorStore} 把向量存进 MySQL 做进程内余弦检索（无需 GPU / 外部向量库）；
 * milvus profile 下由 {@link MilvusVectorStore} 接管，向量写入 Milvus 服务。
 *
 * 两个实现通过 @Profile 互斥激活，KnowledgeServiceImpl(写) 与
 * KnowledgeSearchServiceImpl/MilvusKnowledgeSearchServiceImpl(读) 注入对应实现。
 */
public interface VectorStore {

    /** 写入/更新一个切片向量，返回外部 ID（MySQL 模式返回 chunkId，Milvus 模式返回 milvusId） */
    String upsert(Long chunkId, float[] vector, String category);

    /** 删除切片向量 */
    void delete(Long chunkId);

    /** 向量语义检索，返回 TopK 命中；category 为 null 表示不分类过滤 */
    List<SearchHit> search(float[] queryVector, int topK, String category);

    /** 当前向量库是否可用（不可用时检索层自动降级为关键词检索） */
    boolean available();
}
