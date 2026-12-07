package ma.enset.common.commands;

import ma.enset.common.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaryCommand(
    @TargetAggregateIdentifier String id,
    String firstName,
    String lastName,
    String rib,
    PersonType type
) {}
