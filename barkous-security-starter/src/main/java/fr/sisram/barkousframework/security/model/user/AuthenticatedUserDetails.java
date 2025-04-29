package fr.sisram.barkousframework.security.model.user;

import fr.sisram.barkousframework.security.contract.model.GenericUser;
import fr.sisram.barkousframework.security.contract.model.GenericUserGroup;
import fr.sisram.barkousframework.security.contract.model.GenericUserModule;
import fr.sisram.barkousframework.security.contract.model.GenericUserRole;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@Setter
public class AuthenticatedUserDetails extends GenericUser implements UserDetails {

    public AuthenticatedUserDetails(GenericUser genericUser) {
        super(
                genericUser.getId(),
                genericUser.getUsername(),
                genericUser.getEmail(),
                genericUser.getFamilyName(),
                genericUser.getFirstName(),
                genericUser.getTechnicalRoles(),
                genericUser.getModules(),
                genericUser.getGroups());
    }

    public AuthenticatedUserDetails(
            String id,
            String username,
            String email,
            String familyName,
            String firstName,
            List<GenericUserRole> technicalRoles,
            List<GenericUserModule> modules,
            List<GenericUserGroup> groups) {
        super(id, username, email, familyName, firstName, technicalRoles, modules, groups);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        this.getModules()
                .forEach(
                        module ->
                                module.getRoles()
                                        .forEach(
                                                role ->
                                                        authorities.add(
                                                                new SimpleGrantedAuthority(
                                                                        String.join(
                                                                                        "_",
                                                                                        module
                                                                                                .getName(),
                                                                                        role
                                                                                                .getName())
                                                                                .replace(" ", "_")
                                                                                .toUpperCase()))));
        return authorities;
    }

    @Override
    public String getPassword() {
        return "nopassword";
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
