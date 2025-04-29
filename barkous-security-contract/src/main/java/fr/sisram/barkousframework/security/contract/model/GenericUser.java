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
public class GenericUser {

    protected String id;
    protected String username;
    protected String email;
    protected String familyName;
    protected String firstName;
    protected List<GenericUserRole> technicalRoles;
    protected List<GenericUserModule> modules;
    protected List<GenericUserGroup> groups;
}
