// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

class BarkousArchitectureRulesTest {

    private static final JavaClasses GOOD =
            new ClassFileImporter().importPackages("com.sqidram.barkousframework.archunit.good");
    private static final JavaClasses BAD =
            new ClassFileImporter().importPackages("com.sqidram.barkousframework.archunit.bad");

    private static boolean violated(ArchRule rule, JavaClasses classes) {
        return rule.evaluate(classes).hasViolation();
    }

    @Test
    void aWellBuiltApplicationPassesEveryRule() {
        assertThat(BarkousArchitectureRules.all().evaluate(GOOD).getFailureReport().getDetails())
                .isEmpty();
    }

    @Test
    void theDomainMustBePlainJava() {
        assertThat(violated(BarkousArchitectureRules.domainIsPlainJava(), BAD)).isTrue();
    }

    @Test
    void commandsMustBeImmutable() {
        assertThat(violated(BarkousArchitectureRules.messagesAreImmutable(), BAD)).isTrue();
    }

    @Test
    void handlersMustLiveInTheApplicationRing() {
        assertThat(violated(BarkousArchitectureRules.handlersLiveInTheApplication(), BAD)).isTrue();
    }

    @Test
    void primaryAdaptersMustNotCallSecondaryAdapters() {
        assertThat(violated(BarkousArchitectureRules.portsAndAdapters(), BAD)).isTrue();
    }

    @Test
    void anotherModuleMustNotUseInternalClasses() {
        assertThat(
                        BarkousArchitectureRules.internalPackagesStayInTheirModule()
                                .evaluate(BAD)
                                .getFailureReport()
                                .getDetails())
                .isNotEmpty()
                .allSatisfy(detail -> assertThat(detail).contains("Checkout", "SecretPricing"));
    }

    @Test
    void theRingOfAPackageCoversItsSubPackages() {
        assertThat(detailsOf(BarkousArchitectureRules.onionRings()))
                .anySatisfy(detail -> assertThat(detail).contains("bad.domain.aggregate.Order"));
    }

    @Test
    void domainServicesEndWithServiceInDomainService() {
        assertThat(detailsOf(BarkousArchitectureRules.domainServicesAreNamedAndPlaced()))
                .anySatisfy(detail -> assertThat(detail).contains("Pricing"));
    }

    @Test
    void domainEventsEndWithEventInDomainEvent() {
        assertThat(detailsOf(BarkousArchitectureRules.domainEventsAreNamedAndPlaced()))
                .anySatisfy(detail -> assertThat(detail).contains("OrderCreated"));
    }

    @Test
    void secondaryAdaptersEndWithAdapter() {
        assertThat(detailsOf(BarkousArchitectureRules.secondaryAdaptersAreNamed()))
                .anySatisfy(detail -> assertThat(detail).contains("JdbcOrders"));
    }

    @Test
    void jpaEntitiesEndWithEntity() {
        assertThat(detailsOf(BarkousArchitectureRules.jpaEntitiesAreNamed()))
                .anySatisfy(detail -> assertThat(detail).contains("JpaOrder"));
    }

    @Test
    void storageModelsAreNamedAfterTheirStorage() {
        assertThat(detailsOf(BarkousArchitectureRules.storageModelsAreNamed()))
                .anySatisfy(detail -> assertThat(detail).contains("MongoOrders"))
                .anySatisfy(detail -> assertThat(detail).contains("CustomerGraph"))
                .anySatisfy(detail -> assertThat(detail).contains("CartHash"))
                .noneSatisfy(detail -> assertThat(detail).contains("OrderDocument"));
    }

    @Test
    void queryableFieldsLiveOnAReadModel() {
        assertThat(detailsOf(BarkousArchitectureRules.queryableFieldsDescribeAReadModel()))
                .anySatisfy(detail -> assertThat(detail).contains("OrderTable"))
                .noneSatisfy(detail -> assertThat(detail).contains("OrderView"));
    }

    @Test
    void thePlatformMustNotKnowTheBusinessModules() {
        assertThat(detailsOf(BarkousArchitectureRules.platformIsIndependent()))
                .anyMatch(line -> line.contains("OrderSettings") && line.contains("JdbcOrders"));
    }

    @Test
    void onlyTheControllerItselfMayUseIt() {
        assertThat(detailsOf(BarkousArchitectureRules.controllersAreNotCalled()))
                .anyMatch(line -> line.contains("ReportMailer"))
                .noneMatch(line -> line.contains("ReportController$Format"));
    }

    @Test
    void aLibraryStaysInItsAdapter() {
        ArchRule jpa =
                BarkousArchitectureRules.libraryOnlyIn(
                        "jakarta.persistence..", "..infrastructure..");

        assertThat(detailsOf(jpa)).anyMatch(line -> line.contains("JpaOrder"));
        assertThat(jpa.evaluate(GOOD).hasViolation()).isFalse();
    }

    private static java.util.List<String> detailsOf(ArchRule rule) {
        return rule.evaluate(BAD).getFailureReport().getDetails();
    }

    @Test
    void dependenciesMustPointInwards() {
        assertThat(violated(BarkousArchitectureRules.onionRings(), BAD)).isTrue();
    }
}
