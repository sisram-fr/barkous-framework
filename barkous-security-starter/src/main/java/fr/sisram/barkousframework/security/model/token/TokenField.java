package fr.sisram.barkousframework.security.model.token;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TokenField {
    USERNAME("username"),
    EMAIL("email"),
    SUB("sub"),
    CLIENT_ID("client-id"),
    SCOPE("scope"),
    ROLES("roles"),
    MODULES("modules"),
    EXPIRATION_TIME("exp");

    private String fieldName;
}
