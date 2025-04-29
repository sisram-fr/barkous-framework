package fr.sisram.barkousframework.rest.client.core;

import feign.codec.ErrorDecoder;
import fr.sisram.barkousframework.rest.client.core.exceptions.ClientErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ClientConfiguration {

    @Bean
    public ErrorDecoder clientErrorDecoder() {
        return new ClientErrorDecoder();
    }
}
