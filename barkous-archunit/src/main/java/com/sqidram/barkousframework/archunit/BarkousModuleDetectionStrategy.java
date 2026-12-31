// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit;

import java.util.Set;
import java.util.stream.Stream;
import org.springframework.modulith.core.ApplicationModuleDetectionStrategy;
import org.springframework.modulith.core.ApplicationModuleInformation;
import org.springframework.modulith.core.JavaPackage;
import org.springframework.modulith.core.NamedInterfaces;

/**
 * How Spring Modulith finds the modules of a Barkous application, and what each module shows to the
 * others. Turn it on in {@code application.yaml}:
 *
 * <pre>{@code
 * spring.modulith.detection-strategy: com.sqidram.barkousframework.archunit.BarkousModuleDetectionStrategy
 * }</pre>
 *
 * <ul>
 *   <li>Each direct sub-package of the application package is a module.
 *   <li>Other modules may use the root package of a module (its public API) and three packages of
 *       its domain: {@code domain.aggregate} (for the typed identifiers), {@code
 *       domain.valueobject} and {@code domain.event}. Everything else is hidden: the domain
 *       services and repositories, and the whole {@code internal} package.
 *   <li>The {@code platform} module holds shared technical code: other modules may use all of it.
 *   <li>{@code @NamedInterface} still works, to open one more package.
 * </ul>
 *
 * <p>With it, an application does not need any {@code @NamedInterface}: every Barkous application
 * gets the same boundaries.
 */
public class BarkousModuleDetectionStrategy implements ApplicationModuleDetectionStrategy {

    /** The module of shared technical code, open to every other module. */
    public static final String PLATFORM = "platform";

    /** The packages of the domain that other modules may use. */
    public static final Set<String> PUBLIC_DOMAIN_PACKAGES =
            Set.of("domain.aggregate", "domain.valueobject", "domain.event");

    @Override
    public Stream<JavaPackage> getModuleBasePackages(JavaPackage rootPackage) {
        return rootPackage.getDirectSubPackages().stream();
    }

    @Override
    public NamedInterfaces detectNamedInterfaces(
            JavaPackage basePackage, ApplicationModuleInformation information) {
        NamedInterfaces declared = NamedInterfaces.of(basePackage, information);
        if (PLATFORM.equals(basePackage.getLocalName())) {
            return declared.and(
                    NamedInterfaces.builder(basePackage)
                            .recursive()
                            .including(pkg -> true)
                            .build());
        }
        return declared.and(
                NamedInterfaces.builder(basePackage)
                        .recursive()
                        .including(pkg -> isPublicDomainPackage(basePackage, pkg))
                        .build());
    }

    private static boolean isPublicDomainPackage(JavaPackage module, JavaPackage candidate) {
        String prefix = module.getName() + ".";
        String name = candidate.getName();
        return name.startsWith(prefix)
                && PUBLIC_DOMAIN_PACKAGES.contains(name.substring(prefix.length()));
    }
}
