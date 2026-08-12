package com.flyqy.outdoorllm.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "industry_term")
public class IndustryTerm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "term", length = 200, nullable = false, unique = true)
    private String term;

    @Column(name = "definition", columnDefinition = "TEXT")
    private String definition;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "synonyms", length = 500)
    private String synonyms;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
