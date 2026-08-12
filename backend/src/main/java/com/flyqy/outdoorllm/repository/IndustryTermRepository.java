package com.flyqy.outdoorllm.repository;

import com.flyqy.outdoorllm.entity.IndustryTerm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface IndustryTermRepository extends JpaRepository<IndustryTerm, Long> {
    Optional<IndustryTerm> findByTerm(String term);

    @Query("SELECT t FROM IndustryTerm t WHERE t.category = :category")
    java.util.List<IndustryTerm> findByCategory(String category);

    @Query("SELECT t FROM IndustryTerm t WHERE t.term LIKE %:keyword% OR t.synonyms LIKE %:keyword%")
    java.util.List<IndustryTerm> searchByKeyword(String keyword);
}
