package ma.enset.transferservice.commands.aggregates;

import ma.enset.common.commands.CreateTransferCommand;
import ma.enset.common.commands.UpdateTransferStatusCommand;
import ma.enset.common.events.TransferCreatedEvent;
import ma.enset.common.events.TransferStatusUpdatedEvent;
import ma.enset.common.enums.TransferType;
import ma.enset.common.enums.TransferStatus;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class TransferAggregate {

    @AggregateIdentifier
    private String id;

    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Instant date;
    private TransferType type;
    private TransferStatus status;

    public TransferAggregate() {}

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {

        if (command.amount() == null ||
            command.amount().compareTo(
                new BigDecimal("100")) <= 0) {

            throw new IllegalArgumentException(
                "Amount must be greater than 100 MAD");
        }

        if (command.beneficiaryId() == null ||
            command.beneficiaryId().isBlank()) {

            throw new IllegalArgumentException(
                "Beneficiary ID is required");
        }

        if (command.sourceRib() == null ||
            !command.sourceRib().matches("[0-9]{24}")) {

            throw new IllegalArgumentException(
                "Invalid source RIB");
        }

        if (command.type() == null) {
            throw new IllegalArgumentException(
                "Transfer type is required");
        }

        if (command.date() == null) {
            throw new IllegalArgumentException(
                "Transfer date is required");
        }

        if (!checkBalance(
                command.sourceRib(), command.amount())) {

            throw new IllegalArgumentException(
                "Insufficient balance");
        }

        apply(new TransferCreatedEvent(
            command.id(),
            command.beneficiaryId(),
            command.sourceRib(),
            command.amount(),
            command.description(),
            command.date(),
            command.type(),
            TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {

        if (status != TransferStatus.PENDING) {
            throw new IllegalArgumentException(
                "Transfer is already in a terminal state");
        }

        if (command.status() == null ||
            command.status() == TransferStatus.PENDING) {

            throw new IllegalArgumentException(
                "Invalid status transition");
        }

        apply(new TransferStatusUpdatedEvent(
            id,
            command.status()
        ));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {

        this.id = event.id();
        this.beneficiaryId = event.beneficiaryId();
        this.sourceRib = event.sourceRib();
        this.amount = event.amount();
        this.description = event.description();
        this.date = event.date();
        this.type = event.type();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.status();
    }

    private boolean checkBalance(
            String sourceRib, BigDecimal amount) {

        BigDecimal simulatedBalance =
            new BigDecimal("10000");

        return simulatedBalance.compareTo(amount) >= 0;
    }
}
