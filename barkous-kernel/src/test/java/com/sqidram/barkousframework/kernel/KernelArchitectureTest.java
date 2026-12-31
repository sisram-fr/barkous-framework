// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** The kernel is what the domain of an application may depend on: it must stay framework-free. */
@AnalyzeClasses(
        packages = "com.sqidram.barkousframework.kernel",
        importOptions = ImportOption.DoNotIncludeTests.class)
class KernelArchitectureTest {

    @ArchTest
    static final ArchRule kernelDependsOnNoFramework =
            noClasses()
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "org.springframework..",
                            "jakarta..",
                            "javax.persistence..",
                            "org.hibernate..",
                            "com.querydsl..",
                            "com.fasterxml..",
                            "tools.jackson..",
                            "io.swagger..",
                            "org.mapstruct..",
                            "org.apache.commons..")
                    .because("barkous-kernel must stay usable from a framework-free domain");

    @ArchTest
    static final ArchRule kernelDoesNotKnowTheStarter =
            noClasses()
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.sqidram.barkousframework.web..",
                            "com.sqidram.barkousframework.data..",
                            "com.sqidram.barkousframework.security..",
                            "com.sqidram.barkousframework.restclient..",
                            "com.sqidram.barkousframework.batch..",
                            "com.sqidram.barkousframework.mapping..");
}
