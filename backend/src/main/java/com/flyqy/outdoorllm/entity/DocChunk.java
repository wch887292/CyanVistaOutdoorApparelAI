package com.flyqy.outdoorllm.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 文档切片（RAG 检索单元）。
 * 文本内容持久化于 MySQL；
 * 向量默认同样存于 MySQL(embedding_json 列) 做进程内余弦检索；
 * 启用 milvus profile 时向量改存 Milvus，milvus_id 用于删除时同步清理。
 */
@Data
@Entity
@Table(name = "doc_chunk", indexes = {
        @Index(name = "idx_doc_chunk_doc_id", columnList = "doc_id")
})
public class DocChunk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_id", nullable = false)
    private Long docId;

    @Column(name = "chunk_index")
    private Integer chunkIndex;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    /** MySQL 向量检索模式下存储的向量(JSON 浮点数组)，如 [0.1,0.2,...] */
    @Column(name = "embedding_json", columnDefinition = "TEXT")
    private String embeddingJson;

    /** Milvus 模式下的向量 ID（用于删除同步） */
    @Column(name = "milvus_id", length = 100)
    private String milvusId;

    @Column(name = "token_count")
    private Integer tokenCount;
}
