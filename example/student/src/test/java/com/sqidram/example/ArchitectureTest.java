// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example;

import com.sqidram.barkousframework.archunit.BarkousArchitectureRules;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * The architecture of the example is checked on every build by the Barkous rules, plus one rule per
 * library: a library is only used by the adapters that wrap it.
 */
@AnalyzeClasses(
        packages = "com.sqidram.example",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest static final ArchRule barkous = BarkousArchitectureRules.all();

    /** Each library stays in the adapters that wrap it. */
    @ArchTest
    static final ArchRule jpaOnlyInThePersistence =
            BarkousArchitectureRules.libraryOnlyIn(
                    "jakarta.persistence..", "..internal.persistence..");

    @ArchTest
    static final ArchRule springWebOnlyInTheControllers =
            BarkousArchitectureRules.libraryOnlyIn(
                    "org.springframework.web..", "..internal.web.controller..");

    @ArchTest
    static final ArchRule mapStructOnlyInTheMappers =
            BarkousArchitectureRules.libraryOnlyIn("org.mapstruct..", "..internal.web.mapper..");
}
