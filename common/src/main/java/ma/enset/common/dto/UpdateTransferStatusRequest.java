package ma.enset.common.dto;

import ma.enset.common.enums.TransferStatus;

public record UpdateTransferStatusRequest(
    TransferStatus status
) {}
