package ma.enset.common.events;

import ma.enset.common.enums.PersonType;

public record BeneficiaryCreatedEvent(
    String id,
    String firstName,
    String lastName,
    String rib,
    PersonType type
) {}
