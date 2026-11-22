package com.sqidram.example.course.internal.persistence.entity;

import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.search.Queryable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** A course of the catalog. Plain reference data, stored as it is. */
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
}
