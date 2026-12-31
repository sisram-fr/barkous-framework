// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.ddd;

import org.jmolecules.ddd.annotation.Service;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

/**
 * Domain services feature. The domain must not know Spring, so a domain service carries the
 * jMolecules {@code @Service} annotation instead of the Spring one. This feature finds these
 * classes in the packages of the application and declares them as beans, with constructor
 * injection.
 *
 * <p>Switch it off with {@code barkous.domain-services.enabled=false}.
 */
@AutoConfiguration
@ConditionalOnClass(Service.class)
@ConditionalOnBooleanProperty(name = "barkous.domain-services.enabled", matchIfMissing = true)
public class BarkousDomainServicesAutoConfiguration {

    /** Static: it registers bean definitions, so it must exist before the other beans. */
    @Bean
    static DomainServiceRegistrar barkousDomainServiceRegistrar() {
        return new DomainServiceRegistrar();
    }
}
