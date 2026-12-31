// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.model;

import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.search.Queryable;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class UserEntity implements PersistentEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Queryable private String username;
    @Queryable private Integer age;

    @Queryable(sortable = false)
    private Boolean active;

    @Queryable
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    /** A lazy relation, loaded by the CRUD service only when it is asked to. */
    @Builder.Default
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "user_nickname", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "nickname")
    private List<String> nicknames = new ArrayList<>();
}
