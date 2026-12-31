// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaPackage;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Optional;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jmolecules.architecture.onion.classical.ApplicationServiceRing;
import org.jmolecules.architecture.onion.classical.DomainModelRing;
import org.jmolecules.architecture.onion.classical.DomainServiceRing;
import org.jmolecules.architecture.onion.simplified.ApplicationRing;
import org.jmolecules.architecture.onion.simplified.DomainRing;
import org.jmolecules.architecture.onion.simplified.InfrastructureRing;
import org.jmolecules.archunit.JMoleculesArchitectureRules;
import org.jmolecules.archunit.JMoleculesDddRules;
import org.jmolecules.ddd.annotation.Repository;
import org.jmolecules.ddd.annotation.Service;
import org.jmolecules.ddd.annotation.ValueObject;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jmolecules.event.annotation.DomainEventHandler;
import org.jmolecules.event.types.DomainEvent;

/**
 * Architecture rules for Barkous applications. Use them in a test of the application:
 *
 * <pre>{@code
 * @AnalyzeClasses(packages = "com.example", importOptions = ImportOption.DoNotIncludeTests.class)
 * class ArchitectureTest {
 *     @ArchTest static final ArchRule barkous = BarkousArchitectureRules.all();
 * }
 * }</pre>
 *
 * <p>The rings are the jMolecules onion annotations put on the packages ({@code @DomainRing},
 * {@code @ApplicationRing}, {@code @InfrastructureRing}). A rule that finds nothing to check
 * passes, so an application can adopt the rings one package at a time.
 */
public final class BarkousArchitectureRules {

    /** Libraries that belong to the infrastructure, never to the domain or the application. */
    private static final String[] INFRASTRUCTURE_LIBRARIES = {
        "jakarta.persistence..",
        "javax.persistence..",
        "org.hibernate..",
        "org.springframework.data..",
        "org.springframework.web..",
        "org.springframework.jdbc..",
        "com.querydsl..",
        "com.mongodb..",
        "org.bson..",
        "co.elastic..",
        "org.neo4j..",
        "com.datastax..",
        "redis.clients..",
        "io.lettuce..",
        "com.fasterxml.jackson..",
        "tools.jackson..",
        "feign.."
    };

    private static final String SPRING_MODULITH = "org.springframework.modulith..";

    private static final String INTERNAL = ".internal";

    private static final String PLATFORM = ".platform";

    private static final String SPRING_CONTROLLER = "org.springframework.stereotype.Controller";

    private BarkousArchitectureRules() {}

    /** Every rule below. */
    public static ArchRule all() {
        return CompositeArchRule.of(onionRings())
                .and(portsAndAdapters())
                .and(internalPackagesStayInTheirModule())
                .and(dddBuildingBlocks())
                .and(domainIsPlainJava())
                .and(applicationHasNoInfrastructure())
                .and(messagesAreImmutable())
                .and(handlersLiveInTheApplication())
                .and(platformIsIndependent())
                .and(controllersAreNotCalled())
                .and(queryableFieldsDescribeAReadModel())
                .and(namingConventions());
    }

    /**
     * The Barkous naming convention: the package tells what a domain class is, and the name of a
     * class with a technical role ends with that role.
     *
     * <table>
     *   <caption>Convention</caption>
     *   <tr><th>Kind</th><th>Package</th><th>Name</th></tr>
     *   <tr><td>aggregate root</td><td>{@code ..domain.aggregate}</td><td>business noun</td></tr>
     *   <tr><td>value object</td><td>{@code ..domain.valueobject}</td><td>business noun</td></tr>
     *   <tr><td>domain event</td><td>{@code ..domain.event}</td><td>{@code ...Event}</td></tr>
     *   <tr><td>domain service</td><td>{@code ..domain.service}</td><td>{@code ...Service}</td></tr>
     *   <tr><td>repository (port)</td><td>{@code ..domain.repository}</td>
     *       <td>{@code ...Repository}</td></tr>
     *   <tr><td>command, query, handler</td>
     *       <td>{@code ..application.command}, {@code ..application.query}</td>
     *       <td>{@code ...Command}, {@code ...Query}, {@code ...Handler}</td></tr>
     *   <tr><td>event listener</td><td>{@code ..application.listener}</td>
     *       <td>{@code ...Listener}</td></tr>
     *   <tr><td>secondary adapter</td><td>{@code ..adapter}</td><td>{@code ...Adapter}</td></tr>
     *   <tr><td>JPA entity</td><td>{@code ..persistence.entity}</td><td>{@code ...Entity}</td></tr>
     *   <tr><td>MongoDB or Elasticsearch document</td><td>{@code ..persistence.document}</td>
     *       <td>{@code ...Document}</td></tr>
     *   <tr><td>Neo4j node</td><td>{@code ..persistence.node}</td><td>{@code ...Node}</td></tr>
     *   <tr><td>Cassandra row</td><td>{@code ..persistence.row}</td><td>{@code ...Row}</td></tr>
     *   <tr><td>Redis hash</td><td>{@code ..persistence.hash}</td><td>{@code ...Hash}</td></tr>
     * </table>
     */
    public static ArchRule namingConventions() {
        return CompositeArchRule.of(aggregatesLiveInTheAggregatePackage())
                .and(valueObjectsLiveInTheValueObjectPackage())
                .and(domainEventsAreNamedAndPlaced())
                .and(domainServicesAreNamedAndPlaced())
                .and(repositoriesAreNamedAndPlaced())
                .and(messagesAndHandlersAreNamed())
                .and(eventListenersAreNamed())
                .and(secondaryAdaptersAreNamed())
                .and(storageModelsAreNamed());
    }

    /** Aggregate roots live in a {@code domain.aggregate} package. */
    public static ArchRule aggregatesLiveInTheAggregatePackage() {
        return classes()
                .that()
                .areAssignableTo(AggregateRoot.class)
                .or()
                .areAnnotatedWith(org.jmolecules.ddd.annotation.AggregateRoot.class)
                .should()
                .resideInAPackage("..domain.aggregate..")
                .as("aggregate roots live in a domain.aggregate package")
                .allowEmptyShould(true);
    }

    /** Value objects live in a {@code domain.valueobject} package. */
    public static ArchRule valueObjectsLiveInTheValueObjectPackage() {
        return classes()
                .that()
                .areAnnotatedWith(ValueObject.class)
                .or()
                .areAssignableTo(org.jmolecules.ddd.types.ValueObject.class)
                .should()
                .resideInAPackage("..domain.valueobject..")
                .as("value objects live in a domain.valueobject package")
                .allowEmptyShould(true);
    }

    /** Domain events end with {@code Event} and live in a {@code domain.event} package. */
    public static ArchRule domainEventsAreNamedAndPlaced() {
        return classes()
                .that()
                .implement(DomainEvent.class)
                .or()
                .areAnnotatedWith(org.jmolecules.event.annotation.DomainEvent.class)
                .should()
                .haveSimpleNameEndingWith("Event")
                .andShould()
                .resideInAPackage("..domain.event..")
                .as("domain events end with Event and live in a domain.event package")
                .allowEmptyShould(true);
    }

    /** Domain services end with {@code Service} and live in a {@code domain.service} package. */
    public static ArchRule domainServicesAreNamedAndPlaced() {
        return classes()
                .that()
                .areAnnotatedWith(Service.class)
                .should()
                .haveSimpleNameEndingWith("Service")
                .andShould()
                .resideInAPackage("..domain.service..")
                .as("domain services end with Service and live in a domain.service package")
                .allowEmptyShould(true);
    }

    /** Repositories end with {@code Repository} and live in a {@code domain.repository} package. */
    public static ArchRule repositoriesAreNamedAndPlaced() {
        return classes()
                .that()
                .areAnnotatedWith(Repository.class)
                .should()
                .haveSimpleNameEndingWith("Repository")
                .andShould()
                .resideInAPackage("..domain.repository..")
                .as("repositories end with Repository and live in a domain.repository package")
                .allowEmptyShould(true);
    }

    /**
     * Commands end with {@code Command}, queries with {@code Query}, handlers with {@code Handler}.
     * A command and its handler live in an {@code application.command} package, a query and its
     * handler in an {@code application.query} package.
     */
    public static ArchRule messagesAndHandlersAreNamed() {
        return CompositeArchRule.of(
                        classes()
                                .that()
                                .implement(Command.class)
                                .or()
                                .implement(CommandHandler.class)
                                .should()
                                .haveSimpleNameEndingWith("Command")
                                .orShould()
                                .haveSimpleNameEndingWith("Handler")
                                .andShould()
                                .resideInAPackage("..application.command..")
                                .allowEmptyShould(true))
                .and(
                        classes()
                                .that()
                                .implement(Query.class)
                                .or()
                                .implement(QueryHandler.class)
                                .should()
                                .haveSimpleNameEndingWith("Query")
                                .orShould()
                                .haveSimpleNameEndingWith("Handler")
                                .andShould()
                                .resideInAPackage("..application.query..")
                                .allowEmptyShould(true))
                .and(
                        classes()
                                .that()
                                .implement(CommandHandler.class)
                                .or()
                                .implement(QueryHandler.class)
                                .should()
                                .haveSimpleNameEndingWith("Handler")
                                .allowEmptyShould(true))
                .as(
                        "commands, queries and handlers end with Command, Query and Handler, in"
                                + " application.command and application.query");
    }

    /** A class with a {@code @DomainEventHandler} method ends with {@code Listener}. */
    public static ArchRule eventListenersAreNamed() {
        return classes()
                .that(haveADomainEventHandler())
                .should()
                .haveSimpleNameEndingWith("Listener")
                .andShould()
                .resideInAPackage("..application.listener..")
                .as("domain event listeners end with Listener and live in application.listener")
                .allowEmptyShould(true);
    }

    /** Secondary adapters (persistence, clients...) end with {@code Adapter}. */
    public static ArchRule secondaryAdaptersAreNamed() {
        return classes()
                .that()
                .areAnnotatedWith(SecondaryAdapter.class)
                .should()
                .haveSimpleNameEndingWith("Adapter")
                .andShould()
                .resideInAPackage("..adapter..")
                .as("secondary adapters end with Adapter and live in an adapter package")
                .allowEmptyShould(true);
    }

    /** JPA entities end with {@code Entity}: they are tables, not domain objects. */
    public static ArchRule jpaEntitiesAreNamed() {
        return storageModel("jakarta.persistence.Entity", "Entity", "entity", "JPA entities");
    }

    /**
     * Each storage model is named after its storage and lives in its own persistence package: JPA
     * entities, MongoDB and Elasticsearch documents, Neo4j nodes, Cassandra rows and Redis hashes.
     * They are storage shapes, never domain objects nor read models.
     */
    public static ArchRule storageModelsAreNamed() {
        return CompositeArchRule.of(jpaEntitiesAreNamed())
                .and(
                        storageModel(
                                "org.springframework.data.mongodb.core.mapping.Document",
                                "Document",
                                "document",
                                "MongoDB documents"))
                .and(
                        storageModel(
                                "org.springframework.data.elasticsearch.annotations.Document",
                                "Document",
                                "document",
                                "Elasticsearch documents"))
                .and(
                        storageModel(
                                "org.springframework.data.neo4j.core.schema.Node",
                                "Node",
                                "node",
                                "Neo4j nodes"))
                .and(
                        storageModel(
                                "org.springframework.data.cassandra.core.mapping.Table",
                                "Row",
                                "row",
                                "Cassandra rows"))
                .and(
                        storageModel(
                                "org.springframework.data.redis.core.RedisHash",
                                "Hash",
                                "hash",
                                "Redis hashes"));
    }

    private static ArchRule storageModel(
            String annotation, String suffix, String packageName, String kind) {
        return classes()
                .that()
                .areAnnotatedWith(annotation)
                .should()
                .haveSimpleNameEndingWith(suffix)
                .andShould()
                .resideInAPackage("..persistence." + packageName + "..")
                .as(kind + " end with " + suffix + " and live in persistence." + packageName)
                .allowEmptyShould(true);
    }

    /**
     * Dependencies only point inwards: infrastructure, then application, then domain. A ring put on
     * a package also covers its sub-packages ({@code @DomainRing} on {@code domain} covers {@code
     * domain.aggregate}): the jMolecules rule only reads the annotation of the package itself.
     */
    public static ArchRule onionRings() {
        return CompositeArchRule.of(JMoleculesArchitectureRules.ensureOnionSimple())
                .and(
                        noClasses()
                                .that(resideInTheDomain())
                                .should()
                                .dependOnClassesThat(
                                        resideIn(
                                                ApplicationRing.class,
                                                ApplicationServiceRing.class,
                                                InfrastructureRing.class,
                                                org.jmolecules.architecture.onion.classical
                                                        .InfrastructureRing.class))
                                .as("the domain ring does not depend on the outer rings")
                                .allowEmptyShould(true))
                .and(
                        noClasses()
                                .that(resideIn(ApplicationRing.class, ApplicationServiceRing.class))
                                .should()
                                .dependOnClassesThat(
                                        resideIn(
                                                InfrastructureRing.class,
                                                org.jmolecules.architecture.onion.classical
                                                        .InfrastructureRing.class))
                                .as(
                                        "the application ring does not depend on the infrastructure"
                                                + " ring")
                                .allowEmptyShould(true));
    }

    /**
     * Hexagonal rules on the jMolecules annotations ({@code @PrimaryAdapter},
     * {@code @SecondaryPort}, {@code @SecondaryAdapter}...): an adapter talks to the application
     * through a port, never to another kind of adapter.
     */
    public static ArchRule portsAndAdapters() {
        return JMoleculesArchitectureRules.ensureHexagonal();
    }

    /**
     * A business module is a package with an {@code internal} sub-package, for instance {@code
     * com.example.order} and {@code com.example.order.internal}. Only the module itself may use its
     * {@code internal} classes; other modules use its public part ({@code domain}, root package).
     */
    public static ArchRule internalPackagesStayInTheirModule() {
        return classes()
                .that(resideInAnInternalPackage())
                .should(onlyBeUsedInsideTheirModule())
                .as("internal packages are only used by their own module")
                .allowEmptyShould(true);
    }

    /**
     * The jMolecules DDD rules: aggregates have an identity, and only reference other aggregates by
     * identifier.
     */
    public static ArchRule dddBuildingBlocks() {
        return JMoleculesDddRules.all();
    }

    /**
     * The domain does not know Spring, JPA, JSON or the Barkous starter: only Java, the Barkous
     * kernel and jMolecules. The Spring Modulith annotations are allowed: like jMolecules, they
     * only describe the code.
     */
    public static ArchRule domainIsPlainJava() {
        return noClasses()
                .that(resideInTheDomain())
                .should()
                .dependOnClassesThat(
                        resideInAPackage("org.springframework..")
                                .and(DescribedPredicate.not(resideInAPackage(SPRING_MODULITH)))
                                .or(resideInAnyPackage(INFRASTRUCTURE_LIBRARIES))
                                .or(barkousOutsideTheKernel()))
                .as("the domain is plain Java")
                .allowEmptyShould(true);
    }

    /** The application ring uses ports, not persistence, web or JSON libraries. */
    public static ArchRule applicationHasNoInfrastructure() {
        return noClasses()
                .that(resideIn(ApplicationRing.class, ApplicationServiceRing.class))
                .should()
                .dependOnClassesThat(
                        resideInAnyPackage(INFRASTRUCTURE_LIBRARIES).or(barkousOutsideTheKernel()))
                .as("the application ring has no infrastructure")
                .allowEmptyShould(true);
    }

    /**
     * {@code @Queryable} fields are the search contract that clients see. They live on a read model
     * ({@code @QueryModel}), or on a ready-made CRUD entity ({@code PersistentEntity}), which is
     * its own read model. A storage model (a JPA entity, a document...) does not carry them:
     * renaming a column must not change the API, and the same contract must work on any storage.
     */
    public static ArchRule queryableFieldsDescribeAReadModel() {
        return fields().that()
                .areAnnotatedWith(Queryable.class)
                .should()
                .beDeclaredInClassesThat(
                        DescribedPredicate.describe(
                                "are a @QueryModel or a PersistentEntity",
                                (JavaClass owner) ->
                                        owner.isAnnotatedWith(QueryModel.class)
                                                || owner.isAssignableTo(PersistentEntity.class)))
                .as("@Queryable fields live on a @QueryModel or on a ready-made CRUD entity")
                .allowEmptyShould(true);
    }

    /** Commands, queries and domain events only have final fields. Records are the easy way. */
    public static ArchRule messagesAreImmutable() {
        return classes()
                .that()
                .implement(Command.class)
                .or()
                .implement(Query.class)
                .or()
                .implement(DomainEvent.class)
                .should()
                .haveOnlyFinalFields()
                .as("commands, queries and domain events are immutable")
                .allowEmptyShould(true);
    }

    /** Command and query handlers are use cases: they live in the application ring. */
    public static ArchRule handlersLiveInTheApplication() {
        return classes()
                .that()
                .implement(CommandHandler.class)
                .or()
                .implement(QueryHandler.class)
                .should(be(resideIn(ApplicationRing.class, ApplicationServiceRing.class)))
                .as("command and query handlers live in the application ring")
                .allowEmptyShould(true);
    }

    /**
     * The {@code platform} module holds shared technical code (configuration, clock, storage...).
     * It does not know the business modules: they use it, never the other way round. When the
     * platform needs something from a module, it declares an interface that the module implements.
     */
    public static ArchRule platformIsIndependent() {
        return classes()
                .that()
                .resideInAPackage("..platform..")
                .should(notDependOnTheBusinessModules())
                .as("the platform does not depend on the business modules")
                .allowEmptyShould(true);
    }

    /**
     * A controller is an entry point for HTTP only: no other class calls it. Shared web code goes
     * in a class of its own.
     */
    public static ArchRule controllersAreNotCalled() {
        DescribedPredicate<JavaClass> controller =
                DescribedPredicate.describe(
                        "are controllers",
                        javaClass -> javaClass.isMetaAnnotatedWith(SPRING_CONTROLLER));
        DescribedPredicate<JavaClass> partOfAController =
                DescribedPredicate.describe(
                        "are part of a controller",
                        javaClass ->
                                controller.test(javaClass)
                                        || javaClass
                                                .getEnclosingClass()
                                                .map(controller::test)
                                                .orElse(false));
        return noClasses()
                .that(DescribedPredicate.not(partOfAController))
                .should()
                .dependOnClassesThat(controller)
                .as("no class calls a controller")
                .allowEmptyShould(true);
    }

    /**
     * Keeps a library in the adapter that wraps it. For instance, only the Keycloak adapter may use
     * the Keycloak client:
     *
     * <pre>{@code
     * @ArchTest static final ArchRule keycloak =
     *         BarkousArchitectureRules.libraryOnlyIn("org.keycloak..", "..internal.keycloak..");
     * }</pre>
     *
     * @param library the packages of the library, in the ArchUnit syntax ({@code org.keycloak..})
     * @param allowedPackages the only packages that may use it
     */
    public static ArchRule libraryOnlyIn(String library, String... allowedPackages) {
        return noClasses()
                .that()
                .resideOutsideOfPackages(allowedPackages)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(library)
                .as(library + " is only used in " + String.join(", ", allowedPackages))
                .allowEmptyShould(true);
    }

    /** {@code com.example} for {@code com.example.platform.time}, empty otherwise. */
    private static Optional<String> applicationOf(String platformPackage) {
        String name = platformPackage + ".";
        int index = name.indexOf(PLATFORM + ".");
        return index < 0 ? Optional.empty() : Optional.of(platformPackage.substring(0, index));
    }

    private static ArchCondition<JavaClass> notDependOnTheBusinessModules() {
        return new ArchCondition<>("not depend on the business modules") {
            @Override
            public void check(JavaClass platformClass, ConditionEvents events) {
                String application = applicationOf(platformClass.getPackageName()).orElseThrow();
                String platform = application + PLATFORM;
                for (Dependency dependency : platformClass.getDirectDependenciesFromSelf()) {
                    String target = dependency.getTargetClass().getPackageName();
                    boolean inTheApplication =
                            target.equals(application) || target.startsWith(application + ".");
                    boolean inThePlatform =
                            target.equals(platform) || target.startsWith(platform + ".");
                    if (inTheApplication && !inThePlatform) {
                        events.add(
                                SimpleConditionEvent.violated(
                                        dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }

    private static DescribedPredicate<JavaClass> haveADomainEventHandler() {
        return DescribedPredicate.describe(
                "have a @DomainEventHandler method",
                javaClass ->
                        javaClass.getMethods().stream()
                                .anyMatch(method ->
                                        method.isAnnotatedWith(DomainEventHandler.class)));
    }

    private static DescribedPredicate<JavaClass> resideInAnInternalPackage() {
        return DescribedPredicate.describe(
                "reside in an internal package",
                javaClass -> moduleOf(javaClass.getPackageName()).isPresent());
    }

    /** {@code com.example.order} for {@code com.example.order.internal.web}, empty otherwise. */
    private static Optional<String> moduleOf(String packageName) {
        String name = packageName + ".";
        int index = name.indexOf(INTERNAL + ".");
        return index < 0 ? Optional.empty() : Optional.of(packageName.substring(0, index));
    }

    private static ArchCondition<JavaClass> onlyBeUsedInsideTheirModule() {
        return new ArchCondition<>("only be used inside their module") {
            @Override
            public void check(JavaClass internalClass, ConditionEvents events) {
                String module = moduleOf(internalClass.getPackageName()).orElseThrow();
                for (Dependency dependency : internalClass.getDirectDependenciesToSelf()) {
                    String user = dependency.getOriginClass().getPackageName();
                    if (!user.equals(module) && !user.startsWith(module + ".")) {
                        events.add(
                                SimpleConditionEvent.violated(
                                        dependency, dependency.getDescription()));
                    }
                }
            }
        };
    }

    private static DescribedPredicate<JavaClass> resideInTheDomain() {
        return resideIn(DomainRing.class, DomainModelRing.class, DomainServiceRing.class);
    }

    /** The packages of the Spring Boot starter: adapters, not domain or application code. */
    private static DescribedPredicate<JavaClass> barkousOutsideTheKernel() {
        return resideInAnyPackage(
                "com.sqidram.barkousframework.web..",
                "com.sqidram.barkousframework.data..",
                "com.sqidram.barkousframework.security..",
                "com.sqidram.barkousframework.restclient..",
                "com.sqidram.barkousframework.batch..",
                "com.sqidram.barkousframework.mapping..",
                "com.sqidram.barkousframework.cqrs..",
                "com.sqidram.barkousframework.ddd..");
    }

    /** The class, its package or a parent package is annotated with one of the rings. */
    @SafeVarargs
    private static DescribedPredicate<JavaClass> resideIn(Class<? extends Annotation>... rings) {
        List<Class<? extends Annotation>> ringList = List.of(rings);
        String names =
                String.join(
                        " or ", ringList.stream().map(ring -> "@" + ring.getSimpleName()).toList());
        return DescribedPredicate.describe(
                "reside in " + names,
                javaClass -> {
                    if (ringList.stream().anyMatch(javaClass::isAnnotatedWith)) {
                        return true;
                    }
                    Optional<JavaPackage> current = Optional.of(javaClass.getPackage());
                    while (current.isPresent()) {
                        JavaPackage javaPackage = current.get();
                        if (ringList.stream().anyMatch(javaPackage::isAnnotatedWith)) {
                            return true;
                        }
                        current = javaPackage.getParent();
                    }
                    return false;
                });
    }
}
