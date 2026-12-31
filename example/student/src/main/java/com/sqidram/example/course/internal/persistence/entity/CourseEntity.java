// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.persistence.entity;

import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.search.Queryable;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.jspecify.annotations.Nullable;

/**
 * A course of the catalog. Plain reference data, stored as it is.
 *
 * <p>Its {@link #topics} are a lazy relation: {@code CourseService} loads them before the course
 * leaves the transaction.
 */
@Entity
@Table(name = "course")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseEntity implements PersistentEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    @Queryable
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Queryable
    @Column(nullable = false)
    private String title;

    @Queryable
    @Column(nullable = false)
    private Integer credits;

    /**
     * What the course teaches, in order. Loaded only when asked ({@code LAZY}); {@code @BatchSize}
     * loads the topics of a whole page of courses in one query.
     */
    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "course_topic", joinColumns = @JoinColumn(name = "course_id"))
    @OrderColumn(name = "position")
    @Column(name = "topic", nullable = false, length = 100)
    @BatchSize(size = 100)
    private List<String> topics = new ArrayList<>();
}
