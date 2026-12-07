package ma.enset.common.events;

import ma.enset.common.enums.TransferType;
import ma.enset.common.enums.TransferStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
    String id,
    String beneficiaryId,
    String sourceRib,
    BigDecimal amount,
    String description,
    Instant date,
    TransferType type,
    TransferStatus status
) {}
