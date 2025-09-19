package fr.sisram.example.student.api.model.data;

import fr.sisram.barkousframework.core.spi.model.data.spi.DomainPayload;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StudentDomainPayload implements DomainPayload<Long> {
    private Long id;
    private String name;
    private String email;
}
