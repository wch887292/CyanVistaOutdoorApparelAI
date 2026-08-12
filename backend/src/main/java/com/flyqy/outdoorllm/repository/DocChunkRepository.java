package com.flyqy.outdoorllm.repository;

import com.flyqy.outdoorllm.entity.DocChunk;
import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocChunkRepository extends JpaRepository<DocChunk, Long> {
    List<DocChunk> findByDocId(Long docId);

    void deleteByDocId(Long docId);

    Optional<DocChunk> findByMilvusId(String milvusId);

    List<DocChunk> findByMilvusIdIn(List<String> milvusIds);

    /** 按所属文档的 category 过滤切片（RAG 分类检索） */
    @Query("select c from DocChunk c join KnowledgeDoc d on c.docId = d.id where d.category = :category")
    List<DocChunk> findByDocCategory(@Param("category") String category);
}
