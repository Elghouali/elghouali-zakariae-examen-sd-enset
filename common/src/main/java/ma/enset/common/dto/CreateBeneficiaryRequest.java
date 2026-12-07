package ma.enset.common.dto;

import ma.enset.common.enums.PersonType;

public record CreateBeneficiaryRequest(
    String firstName,
    String lastName,
    String rib,
    PersonType type
) {}
