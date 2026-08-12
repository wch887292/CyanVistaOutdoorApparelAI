package com.flyqy.outdoorllm.repository;

import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeDocRepository extends JpaRepository<KnowledgeDoc, Long> {
    List<KnowledgeDoc> findByCategory(String category);
    List<KnowledgeDoc> findByStatus(String status);
    List<KnowledgeDoc> findByCollectionName(String collectionName);
}
