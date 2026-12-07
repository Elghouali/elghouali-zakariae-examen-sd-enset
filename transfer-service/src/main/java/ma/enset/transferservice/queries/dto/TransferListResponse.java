package ma.enset.transferservice.queries.dto;

import ma.enset.transferservice.queries.entities.Transfer;
import java.util.List;

public record TransferListResponse(
    List<Transfer> transfers
) {}
