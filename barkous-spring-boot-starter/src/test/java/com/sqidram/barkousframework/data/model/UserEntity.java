package com.sqidram.barkousframework.data.model;

import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.search.Queryable;
import jakarta.persistence.*;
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
}
