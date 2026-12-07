package ma.enset.transferservice.queries.controllers;

import ma.enset.transferservice.queries.entities.Transfer;
import ma.enset.transferservice.queries.dto.TransferListResponse;
import ma.enset.common.queries.GetAllTransfersQuery;
import ma.enset.common.queries.GetTransferByIdQuery;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CompletionException;

@RestController
@RequestMapping("/api/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(
            QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<Transfer> getAll() {

        return queryGateway.query(
            new GetAllTransfersQuery(),
            ResponseTypes.instanceOf(
                TransferListResponse.class)
        ).join().transfers();
    }

    @GetMapping("/{id}")
    public Transfer getById(
            @PathVariable("id") String id) {

        try {
            return queryGateway.query(
                new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)
            ).join();

        } catch (CompletionException e) {

            Throwable cause = e.getCause();

            if (cause != null &&
                cause.getMessage() != null &&
                cause.getMessage().contains(
                    "Transfer not found")) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Transfer not found");
            }

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Query execution unavailable");
        }
    }
}
