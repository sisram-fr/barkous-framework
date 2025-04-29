package fr.sisram.barkousframework.security.model.token;

import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
@AllArgsConstructor
public enum TokenType {
    STS("sts", "on behalf of a user/machine token"),
    U2M("u2m", "user-2-machine token"),
    M2M("m2m", "machine-2-machine token"),
    ACCESS("access", "access token");

    private String type;

    private String description;

    public static TokenType getEnumFromType(String type) throws DomainException {
        return Arrays.stream(TokenType.values())
                .filter(entry -> StringUtils.equalsIgnoreCase(entry.type, type))
                .findFirst()
                .orElseThrow(() -> new DomainException("Unknown Seat Abreast", AlertLevel.ERROR));
    }
}
