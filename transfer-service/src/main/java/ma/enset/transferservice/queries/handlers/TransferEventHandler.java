package ma.enset.transferservice.queries.handlers;

import ma.enset.transferservice.queries.entities.Transfer;
import ma.enset.transferservice.queries.repositories.TransferRepository;
import ma.enset.transferservice.queries.dto.TransferListResponse;

import ma.enset.common.events.TransferCreatedEvent;
import ma.enset.common.events.TransferStatusUpdatedEvent;
import ma.enset.common.queries.GetAllTransfersQuery;
import ma.enset.common.queries.GetTransferByIdQuery;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class TransferEventHandler {

    private final TransferRepository repository;

    public TransferEventHandler(
            TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {

        Transfer transfer = new Transfer(
            event.id(),
            event.beneficiaryId(),
            event.sourceRib(),
            event.amount(),
            event.description(),
            event.date(),
            event.type(),
            event.status()
        );

        repository.save(transfer);
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {

        Transfer transfer = repository.findById(event.id())
            .orElseThrow(() ->
                new IllegalStateException(
                    "Transfer not found in projection"));

        transfer.setStatus(event.status());

        repository.save(transfer);
    }

    @QueryHandler
    public TransferListResponse handle(
            GetAllTransfersQuery query) {

        return new TransferListResponse(
            repository.findAll()
        );
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {

        return repository.findById(query.id())
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Transfer not found"));
    }
}
