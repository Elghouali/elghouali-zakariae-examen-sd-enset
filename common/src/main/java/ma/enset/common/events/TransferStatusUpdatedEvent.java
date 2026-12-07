package ma.enset.common.events;

import ma.enset.common.enums.TransferStatus;

public record TransferStatusUpdatedEvent(
    String id,
    TransferStatus status
) {}
