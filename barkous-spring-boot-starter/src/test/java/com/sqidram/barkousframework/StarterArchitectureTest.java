// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * The features of the starter are independent: each one only builds on the kernel (and on the
 * mapping helpers), so that any of them can be left out of the classpath.
 */
@AnalyzeClasses(
        packages = "com.sqidram.barkousframework",
        importOptions = ImportOption.DoNotIncludeTests.class)
class StarterArchitectureTest {

    private static final String WEB = "com.sqidram.barkousframework.web..";
    private static final String DATA = "com.sqidram.barkousframework.data..";
    private static final String SECURITY = "com.sqidram.barkousframework.security..";
    private static final String REST_CLIENT = "com.sqidram.barkousframework.restclient..";
    private static final String BATCH = "com.sqidram.barkousframework.batch..";
    private static final String MAPPING = "com.sqidram.barkousframework.mapping..";
    private static final String CQRS = "com.sqidram.barkousframework.cqrs..";
    private static final String DDD = "com.sqidram.barkousframework.ddd..";

    @ArchTest
    static final ArchRule webIsIndependent =
            isolated(WEB, DATA, SECURITY, REST_CLIENT, BATCH, CQRS);

    @ArchTest
    static final ArchRule dataIsIndependent =
            isolated(DATA, WEB, SECURITY, REST_CLIENT, BATCH, MAPPING, CQRS);

    @ArchTest
    static final ArchRule securityIsIndependent =
            isolated(SECURITY, WEB, DATA, REST_CLIENT, BATCH, MAPPING, CQRS);

    @ArchTest
    static final ArchRule restClientIsIndependent =
            isolated(REST_CLIENT, WEB, DATA, SECURITY, BATCH, MAPPING, CQRS);

    @ArchTest
    static final ArchRule batchIsIndependent =
            isolated(BATCH, WEB, DATA, SECURITY, REST_CLIENT, CQRS);

    @ArchTest
    static final ArchRule mappingOnlyNeedsTheKernel =
            isolated(MAPPING, WEB, DATA, SECURITY, REST_CLIENT, BATCH, CQRS);

    @ArchTest
    static final ArchRule cqrsIsIndependent =
            isolated(CQRS, WEB, DATA, SECURITY, REST_CLIENT, BATCH, MAPPING);

    @ArchTest
    static final ArchRule dddIsIndependent =
            isolated(DDD, WEB, DATA, SECURITY, REST_CLIENT, BATCH, MAPPING, CQRS);

    /**
     * Spring Data types stay inside the data feature: ports and controllers use the kernel paging.
     */
    @ArchTest
    static final ArchRule springDataStaysInTheDataFeature =
            noClasses()
                    .that()
                    .resideOutsideOfPackage(DATA)
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("org.springframework.data..");

    /**
     * Commons Lang can be on the compile classpath through a transitive dependency but missing at
     * runtime in an application: the JDK is enough.
     */
    @ArchTest
    static final ArchRule noCommonsLang =
            noClasses()
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("org.apache.commons.lang3..");

    /** Features are wired by auto-configurations, never by scanning the starter. */
    @ArchTest
    static final ArchRule noComponentScan =
            noClasses()
                    .should()
                    .beAnnotatedWith("org.springframework.context.annotation.ComponentScan");

    private static ArchRule isolated(String feature, String... others) {
        return noClasses()
                .that()
                .resideInAPackage(feature)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(others);
    }
}
