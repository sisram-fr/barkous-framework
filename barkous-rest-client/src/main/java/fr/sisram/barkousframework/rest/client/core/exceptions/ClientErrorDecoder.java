package fr.sisram.barkousframework.rest.client.core.exceptions;

import feign.Response;
import feign.codec.ErrorDecoder;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

public class ClientErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {

        return switch (response.status()) {
            case 400 -> new BarkousRestClientException("Bad Request", AlertLevel.ERROR, 400);
            case 404 -> new BarkousRestClientException("Not Found", AlertLevel.ERROR, 404);
            default -> new BarkousRestClientException("Internal Error", AlertLevel.ERROR, 500);
        };
    }
}
