// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import com.sqidram.barkousframework.kernel.cqrs.CommandBus;
import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.cqrs.MissingHandlerException;
import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import java.util.ArrayList;
import java.util.List;
import org.jmolecules.event.types.DomainEvent;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

class CqrsAutoConfigurationTest {

    record Greet(String name) implements Command<String> {}

    record Fail() implements Command<Void> {}

    record CountGreetings() implements Query<Integer> {}

    record Greeted(String name) implements DomainEvent {}

    static class GreetHandler implements CommandHandler<Greet, String> {
        @Override
        public String handle(Greet command) {
            return "Hello " + command.name();
        }
    }

    static class OtherGreetHandler implements CommandHandler<Greet, String> {
        @Override
        public String handle(Greet command) {
            return "Hi";
        }
    }

    static class FailHandler implements CommandHandler<Fail, Void> {
        @Override
        public Void handle(Fail command) throws DomainException {
            throw new DomainException("refused", AlertLevel.ERROR);
        }
    }

    static class CountGreetingsHandler implements QueryHandler<CountGreetings, Integer> {
        @Override
        public Integer handle(CountGreetings query) {
            return 3;
        }
    }

    static class GreetedListener {
        final List<Greeted> received = new ArrayList<>();

        @EventListener
        void on(Greeted event) {
            received.add(event);
        }
    }

    /** Records how each transaction ends. */
    static class RecordingTransactionManager implements PlatformTransactionManager {
        final List<String> log = new ArrayList<>();

        @Override
        public TransactionStatus getTransaction(TransactionDefinition definition) {
            log.add(definition.isReadOnly() ? "begin read-only" : "begin");
            return new SimpleTransactionStatus();
        }

        @Override
        public void commit(TransactionStatus status) {
            log.add(status.isRollbackOnly() ? "rollback" : "commit");
        }

        @Override
        public void rollback(TransactionStatus status) {
            log.add("rollback");
        }
    }

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(BarkousCqrsAutoConfiguration.class))
                    .withBean(GreetHandler.class)
                    .withBean(FailHandler.class)
                    .withBean(CountGreetingsHandler.class);

    @Test
    void dispatchesEachMessageToItsHandler() {
        runner.run(context -> {
            assertThat(context.getBean(CommandBus.class).dispatch(new Greet("Ada")))
                    .isEqualTo("Hello Ada");
            assertThat(context.getBean(QueryBus.class).ask(new CountGreetings())).isEqualTo(3);
        });
    }

    @Test
    void runsCommandsInATransactionAndQueriesReadOnly() {
        RecordingTransactionManager transactions = new RecordingTransactionManager();
        runner.withBean(PlatformTransactionManager.class, () -> transactions)
                .run(context -> {
                    context.getBean(CommandBus.class).dispatch(new Greet("Ada"));
                    context.getBean(QueryBus.class).ask(new CountGreetings());

                    assertThat(transactions.log)
                            .containsExactly("begin", "commit", "begin read-only", "commit");
                });
    }

    @Test
    void aRefusedCommandRollsBackAndKeepsItsDomainException() {
        RecordingTransactionManager transactions = new RecordingTransactionManager();
        runner.withBean(PlatformTransactionManager.class, () -> transactions)
                .run(context -> {
                    assertThatThrownBy(() -> context.getBean(CommandBus.class).dispatch(new Fail()))
                            .isInstanceOf(DomainException.class);
                    assertThat(transactions.log).containsExactly("begin", "rollback");
                });
    }

    @Test
    void worksWithoutSpringTransactions() {
        runner.withClassLoader(new FilteredClassLoader(TransactionTemplate.class))
                .run(context ->
                        assertThat(context.getBean(CommandBus.class).dispatch(new Greet("Ada")))
                                .isEqualTo("Hello Ada"));
    }

    @Test
    void aMessageWithoutHandlerIsAProgrammingError() {
        record Unknown() implements Command<Void> {}

        runner.run(context ->
                assertThatThrownBy(() -> context.getBean(CommandBus.class).dispatch(new Unknown()))
                        .isInstanceOf(MissingHandlerException.class));
    }

    @Test
    void twoHandlersForTheSameCommandFailTheStartup() {
        runner.withBean(OtherGreetHandler.class)
                .run(context ->
                        assertThat(context)
                                .hasFailed()
                                .getFailure()
                                .hasMessageContaining("Two handlers for"));
    }

    @Test
    void domainEventsBecomeSpringEvents() {
        runner.withBean(GreetedListener.class)
                .run(context -> {
                    context.getBean(DomainEventPublisher.class).publish(new Greeted("Ada"));

                    assertThat(context.getBean(GreetedListener.class).received)
                            .containsExactly(new Greeted("Ada"));
                });
    }
}
