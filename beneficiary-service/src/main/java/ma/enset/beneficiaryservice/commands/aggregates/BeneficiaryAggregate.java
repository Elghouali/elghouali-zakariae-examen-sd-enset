package ma.enset.beneficiaryservice.commands.aggregates;

import ma.enset.common.commands.CreateBeneficiaryCommand;
import ma.enset.common.events.BeneficiaryCreatedEvent;
import ma.enset.common.enums.PersonType;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;

    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {

        if (command.firstName() == null ||
            command.firstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (command.lastName() == null ||
            command.lastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (command.type() == null) {
            throw new IllegalArgumentException("Person type is required");
        }

        if (!validateRib(command.rib())) {
            throw new IllegalArgumentException("Invalid RIB");
        }

        apply(new BeneficiaryCreatedEvent(
            command.id(),
            command.firstName(),
            command.lastName(),
            command.rib(),
            command.type()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.rib = event.rib();
        this.type = event.type();
    }

    private boolean validateRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}");
    }
}
