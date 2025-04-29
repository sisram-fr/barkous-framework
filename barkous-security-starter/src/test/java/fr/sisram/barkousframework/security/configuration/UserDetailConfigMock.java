package fr.sisram.barkousframework.security.configuration;

import fr.sisram.barkousframework.security.contract.spi.UamUserService;
import fr.sisram.barkousframework.security.service.BarkousUserService;
import fr.sisram.barkousframework.security.service.UserDetailServiceMock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;

@Configuration
public class UserDetailConfigMock {

    @Bean
    @Primary
    public UserDetailsService userDetailsService(UamUserService uamUserService) {
        return new BarkousUserService(uamUserService);
    }

    @Bean
    public UamUserService uamUserService() {
        return new UserDetailServiceMock();
    }
}
