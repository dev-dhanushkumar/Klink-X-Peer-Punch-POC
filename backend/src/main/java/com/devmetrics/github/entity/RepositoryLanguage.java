package com.devmetrics.github.entity;

import com.devmetrics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "repository_languages", indexes = {
    @Index(name = "idx_repo_lang", columnList = "repository_id, language")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepositoryLanguage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(name = "bytes_count", nullable = false)
    private Long bytesCount = 0L;

    @Column(name = "percentage")
    private Double percentage = 0.0;
}
