
package ma.enset.beneficiaryservice.queries.handlers;

import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import ma.enset.beneficiaryservice.queries.repositories.BeneficiaryRepository;
import ma.enset.beneficiaryservice.queries.dto.BeneficiaryListResponse;

import ma.enset.common.events.BeneficiaryCreatedEvent;
import ma.enset.common.queries.GetAllBeneficiariesQuery;
import ma.enset.common.queries.GetBeneficiaryByIdQuery;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(
            BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {

        Beneficiary beneficiary = new Beneficiary(
                event.id(),
                event.firstName(),
                event.lastName(),
                event.rib(),
                event.type()
        );

        repository.save(beneficiary);
    }

    @QueryHandler
    public BeneficiaryListResponse handle(
            GetAllBeneficiariesQuery query) {

        return new BeneficiaryListResponse(
                repository.findAll()
        );
    }

    @QueryHandler
    public Beneficiary handle(
            GetBeneficiaryByIdQuery query) {

        return repository.findById(query.id())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Beneficiary not found"));
    }
}
