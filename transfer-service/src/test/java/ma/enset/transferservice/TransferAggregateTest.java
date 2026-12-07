package ma.enset.transferservice;

import ma.enset.transferservice.commands.aggregates.TransferAggregate;
import ma.enset.common.commands.*;
import ma.enset.common.events.*;
import ma.enset.common.enums.*;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.Instant;

class TransferAggregateTest {

    private AggregateTestFixture<TransferAggregate> fixture;

    private final Instant date =
        Instant.parse("2026-12-07T10:00:00Z");

    private final String rib =
        "987654321098765432109876";

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(
            TransferAggregate.class);
    }

    private CreateTransferCommand command(String amount) {

        return new CreateTransferCommand(
            "T1",
            "B1",
            rib,
            new BigDecimal(amount),
            "Test transfer",
            date,
            TransferType.NORMAL
        );
    }

    private TransferCreatedEvent createdEvent(String amount) {

        return new TransferCreatedEvent(
            "T1",
            "B1",
            rib,
            new BigDecimal(amount),
            "Test transfer",
            date,
            TransferType.NORMAL,
            TransferStatus.PENDING
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"1500", "10000"})
    void shouldCreateValidTransfer(String amount) {

        fixture.givenNoPriorActivity()
            .when(command(amount))
            .expectEvents(createdEvent(amount));
    }

    @ParameterizedTest
    @ValueSource(strings = {"50", "100"})
    void shouldRejectInvalidAmount(String amount) {

        fixture.givenNoPriorActivity()
            .when(command(amount))
            .expectException(IllegalArgumentException.class)
            .expectExceptionMessage(
                "Amount must be greater than 100 MAD")
            .expectNoEvents();
    }

    @Test
    void shouldRejectInsufficientBalance() {

        fixture.givenNoPriorActivity()
            .when(command("15000"))
            .expectException(IllegalArgumentException.class)
            .expectExceptionMessage("Insufficient balance")
            .expectNoEvents();
    }

    @ParameterizedTest
    @EnumSource(
        value = TransferStatus.class,
        names = {"EXECUTED", "CANCELED", "REJECTED"}
    )
    void shouldAllowValidTransition(TransferStatus target) {

        fixture.given(createdEvent("1500"))
            .when(new UpdateTransferStatusCommand(
                "T1", target))
            .expectEvents(new TransferStatusUpdatedEvent(
                "T1", target));
    }

    @Test
    void shouldRejectPendingToPending() {

        fixture.given(createdEvent("1500"))
            .when(new UpdateTransferStatusCommand(
                "T1", TransferStatus.PENDING))
            .expectException(IllegalArgumentException.class)
            .expectNoEvents();
    }

    @ParameterizedTest
    @EnumSource(
        value = TransferStatus.class,
        names = {"EXECUTED", "CANCELED", "REJECTED"}
    )
    void shouldRejectTransitionFromTerminalState(
            TransferStatus current) {

        TransferStatus target =
            current == TransferStatus.EXECUTED
                ? TransferStatus.CANCELED
                : TransferStatus.EXECUTED;

        fixture.given(
            createdEvent("1500"),
            new TransferStatusUpdatedEvent("T1", current)
        )
        .when(new UpdateTransferStatusCommand("T1", target))
        .expectException(IllegalArgumentException.class)
        .expectExceptionMessage(
            "Transfer is already in a terminal state")
        .expectNoEvents();
    }
}
