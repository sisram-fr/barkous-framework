package fr.sisram.barkousframework.core.spi.model.predicate.models;

import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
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
public class UserEntity implements DomainModel<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private Integer age;
    private Boolean active;

    @Enumerated(EnumType.STRING)
    private UserStatus status;
}
