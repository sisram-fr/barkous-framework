package fr.sisram.barkousframework.core;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@Slf4j
@Configuration
@ComponentScan
public class BarkousCoreConfiguration {

    public BarkousCoreConfiguration() {
        log.debug("Barkous Core loaded");
    }

    public MessageSource messageSource() {
        log.debug("MessageSource loaded");
        ReloadableResourceBundleMessageSource messageSource =
                new ReloadableResourceBundleMessageSource();
        messageSource.setFallbackToSystemLocale(false);
        messageSource.setBasenames("classpath:messages", "classpath:modules-messages");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    @Bean
    public LocalValidatorFactoryBean validator() {
        log.debug("Validator loaded");
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setMessageInterpolator(new ParameterMessageInterpolator());
        bean.setValidationMessageSource(messageSource());
        return bean;
    }
}
