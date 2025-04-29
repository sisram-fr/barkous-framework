package fr.sisram.barkousframework.security.helper;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.security.model.token.TokenField;
import java.util.List;
import org.junit.jupiter.api.Test;

class TokenHelperTest {

    private static final String VALID_JWT =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9."
                + "eyJlbWFpbCI6InRlc3RAdGVzdC5jb20iLCJ1c2VybmFtZSI6InRlc3RVc2VyIiwicm9sZXMiOlsiQURNSU4iLCJVU0VSIl19."
                + "Ic7W-4hgkLGcW8ICBXVwnEVwdf2XofG57-aWHfgsuqw";

    @Test
    void shoulRetrieveUsernameId_whenTokenIsValid() {
        String userId = TokenHelper.retrieveUsernameId(VALID_JWT);
        assertEquals("test@test.com", userId);
    }

    @Test
    void shouldThrowTechnicalError_whenTokenInvalid() {
        String invalid = "Bearer somethingwrong";
        assertThrows(InfrastructureException.class, () -> TokenHelper.retrieveUsernameId(invalid));
    }

    @Test
    void shouldExtractListValue_whenTokenIsValid() {
        List<String> roles = TokenHelper.extractListValue(VALID_JWT, TokenField.ROLES);
        assertNotNull(roles);
        assertTrue(roles.contains("ADMIN"));
    }

    @Test
    void shouldReturnNull_whenClaimNotPresent() {
        List<String> data = TokenHelper.extractListValue(VALID_JWT, TokenField.MODULES);
        assertTrue(data == null || data.isEmpty());
    }

    @Test
    void shouldThrowException_whenTokenInvalid() {
        String invalidToken = "Bearer invalid.token.structure";
        assertThrows(
                Exception.class,
                () -> {
                    TokenHelper.extractListValue(invalidToken, TokenField.ROLES);
                });
    }
}
