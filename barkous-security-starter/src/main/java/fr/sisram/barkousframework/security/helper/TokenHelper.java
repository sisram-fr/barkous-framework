package fr.sisram.barkousframework.security.helper;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.security.model.token.TokenField;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@UtilityClass
public class TokenHelper {

    private static Claim extractClaim(String accessToken, TokenField tokenfield) {
        String token = StringUtils.replaceIgnoreCase(accessToken, "Bearer ", "");
        try {
            DecodedJWT jwt = JWT.decode(token);
            Claim claim = jwt.getClaim(tokenfield.getFieldName());
            return !claim.isNull() ? claim : null;
        } catch (JWTDecodeException decodeException) {
            log.error("Error while decoding JWT Token, reason : {}", decodeException.getMessage());
            throw new InfrastructureException(
                    "Error while decoding JWT Token, reason : " + decodeException.getMessage(),
                    AlertLevel.ERROR);
        }
    }

    public static List<String> extractListValue(String accessToken, TokenField tokenfield) {
        Claim claim = TokenHelper.extractClaim(accessToken, tokenfield);
        return claim == null ? Collections.emptyList() : claim.asList(String.class);
    }

    public static String extractStringValue(String accessToken, TokenField tokenfield) {
        Claim claim = TokenHelper.extractClaim(accessToken, tokenfield);
        return claim == null ? null : claim.asString();
    }

    public static Long extractLongValue(String accessToken, TokenField tokenfield) {
        Claim claim = TokenHelper.extractClaim(accessToken, tokenfield);
        return claim == null ? null : claim.asLong();
    }

    public static Integer extractIntegerValue(String accessToken, TokenField tokenfield) {
        Claim claim = TokenHelper.extractClaim(accessToken, tokenfield);
        return claim == null ? null : claim.asInt();
    }

    public static String retrieveUsernameId(String authorization) throws InfrastructureException {
        log.debug("Getting suitable user filed to perform connection");
        try {
            return TokenHelper.getSuitableUserField(authorization);
        } catch (InfrastructureException ex) {
            throw new InfrastructureException("UNRECOGNIZED_TOKEN_MSG", AlertLevel.ERROR);
        }
    }

    public static String getSuitableUserField(String token) throws InfrastructureException {
        String email = TokenHelper.extractStringValue(token, TokenField.EMAIL);
        String username = TokenHelper.extractStringValue(token, TokenField.USERNAME);
        if (Objects.nonNull(email)) {
            return email;
        }

        if (Objects.nonNull(username)) {
            return username;
        }
        throw new InfrastructureException(
                "Neither the email nor the username can be empty.", AlertLevel.ERROR);
    }
}
