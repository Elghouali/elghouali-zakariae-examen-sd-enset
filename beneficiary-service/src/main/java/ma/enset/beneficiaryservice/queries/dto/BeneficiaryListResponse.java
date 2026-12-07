package ma.enset.beneficiaryservice.queries.dto;

import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import java.util.List;

public record BeneficiaryListResponse(
    List<Beneficiary> beneficiaries
) {}
