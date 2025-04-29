package fr.sisram.barkousframework.rest.client.core.interceptors;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeignClientInterceptor implements RequestInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String LOCAL_AUTHORIZATION_HEADER = "LocalAuthorization";
    private final HttpServletRequest request;

    @Value("${barkous.application.type:api}")
    private String applicationType;

    @Value("${barkous.batch.auth.token:}")
    private String authorizationToken;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        if (StringUtils.startsWithIgnoreCase(requestTemplate.url(), "/users")) {
            log.info("Contacting {}", requestTemplate.url());
        } else if (StringUtils.equalsIgnoreCase(applicationType, "api")) {
            try {
                requestTemplate.header(
                        AUTHORIZATION_HEADER, request.getHeader(AUTHORIZATION_HEADER));
                requestTemplate.header(
                        LOCAL_AUTHORIZATION_HEADER, request.getHeader(LOCAL_AUTHORIZATION_HEADER));
            } catch (Exception e) {
                String errorMessage =
                        "Failed to set authorization header, make sure you set the property"
                                + " barkous.application.type = batch if the application is a batch";
                log.error(errorMessage, e);
                throw new InfrastructureException(errorMessage, AlertLevel.ERROR);
            }
        } else {
            requestTemplate.header(AUTHORIZATION_HEADER, authorizationToken);
        }
    }
}
