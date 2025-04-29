package fr.sisram.barkousframework.exceptions.contract.errorpayload;

import fr.sisram.barkousframework.exceptions.contract.BarkousException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Data
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorPayload {

    private UUID correlationId;

    private Instant timestamp;

    private String message;

    private List<ErrorMessage> errors = new ArrayList<>();

    public static ErrorPayload fromException(String message, BarkousException ex) {
        return ErrorPayload.builder()
                .correlationId(UUID.randomUUID())
                .timestamp(Instant.now())
                .message(message)
                .errors(List.copyOf(ex.getErrorMessages()))
                .build();
    }

    public static ErrorPayload singleError(String message, ErrorMessage errorMessage) {
        return ErrorPayload.builder()
                .correlationId(UUID.randomUUID())
                .timestamp(Instant.now())
                .message(message)
                .errors(List.of(errorMessage))
                .build();
    }
}
