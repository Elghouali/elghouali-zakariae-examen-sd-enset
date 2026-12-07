package ma.enset.common.dto;

import ma.enset.common.enums.TransferType;
import java.math.BigDecimal;

public record CreateTransferRequest(
    String beneficiaryId,
    String sourceRib,
    BigDecimal amount,
    String description,
    TransferType type
) {}
