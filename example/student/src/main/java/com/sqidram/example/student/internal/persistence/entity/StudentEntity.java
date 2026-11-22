package com.sqidram.example.student.internal.persistence.entity;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.Queryable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The table of the students. It is a persistence detail: the domain works with {@code Student}.
 *
 * <p>The {@link Queryable} fields are the ones clients may search and sort on.
 */
@Entity
@Table(name = "student")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class StudentEntity {

    @Id private UUID id;

    @Queryable
    @Column(nullable = false, length = 100)
    private String name;

    /** Exact value or prefix only, and not sortable. */
    @Queryable(
            operators = {ComparisonOperator.EQUALS, ComparisonOperator.STARTS_WITH},
            sortable = false)
    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private LocalDate enrolledOn;
}
