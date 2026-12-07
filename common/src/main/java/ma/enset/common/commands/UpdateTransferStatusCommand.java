package ma.enset.common.commands;

import ma.enset.common.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateTransferStatusCommand(
    @TargetAggregateIdentifier String id,
    TransferStatus status
) {}
