// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * The business modules of the example, checked by Spring Modulith. Each direct sub-package of
 * {@code com.sqidram.example} is a module ({@code student}, {@code course}, {@code platform}).
 */
class ModularityTest {

    private static final ApplicationModules MODULES =
            ApplicationModules.of(StudentApplication.class);

    /**
     * No cycle between modules, and a module only uses the public part of another one (its root
     * package and its named interfaces, such as {@code student.domain}).
     */
    @Test
    void modulesRespectTheirBoundaries() {
        MODULES.verify();
    }

    /**
     * Writes the module diagrams (C4 and UML) and a canvas per module to
     * build/spring-modulith-docs.
     */
    @Test
    void writeTheModuleDocumentation() {
        new Documenter(MODULES).writeDocumentation();
    }
}
