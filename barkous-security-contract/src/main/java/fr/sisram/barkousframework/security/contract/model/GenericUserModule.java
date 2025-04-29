package fr.sisram.barkousframework.security.contract.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenericUserModule {
    private String name;
    private List<GenericUserRole> roles;
}
