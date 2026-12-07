
package ma.enset.beneficiaryservice.queries.controllers;

import ma.enset.beneficiaryservice.queries.entities.Beneficiary;
import ma.enset.beneficiaryservice.queries.dto.BeneficiaryListResponse;
import ma.enset.common.queries.GetAllBeneficiariesQuery;
import ma.enset.common.queries.GetBeneficiaryByIdQuery;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CompletionException;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(
            QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<Beneficiary> getAll() {

        return queryGateway.query(
                new GetAllBeneficiariesQuery(),
                ResponseTypes.instanceOf(BeneficiaryListResponse.class)
        ).join().beneficiaries();
    }

    @GetMapping("/{id}")
    public Beneficiary getById(@PathVariable("id") String id) {

        try {
            return queryGateway.query(
                    new GetBeneficiaryByIdQuery(id),
                    ResponseTypes.instanceOf(Beneficiary.class)
            ).join();

        } catch (CompletionException e) {
            Throwable cause = e.getCause();

            if (cause != null && cause.getMessage() != null &&
                    cause.getMessage().contains("Beneficiary not found")) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Beneficiary not found");
            }

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Query execution unavailable");
        }
    }
}
