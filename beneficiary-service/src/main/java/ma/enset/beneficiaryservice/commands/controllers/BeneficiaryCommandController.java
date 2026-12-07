package ma.enset.beneficiaryservice.commands.controllers;

import ma.enset.common.commands.CreateBeneficiaryCommand;
import ma.enset.common.dto.CreateBeneficiaryRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(
            CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(
            @RequestBody CreateBeneficiaryRequest request) {

        String id = UUID.randomUUID().toString();

        try {
            commandGateway.send(new CreateBeneficiaryCommand(
                id,
                request.firstName(),
                request.lastName(),
                request.rib(),
                request.type()
            )).join();

            return ResponseEntity
                .created(URI.create("/api/beneficiaries/" + id))
                .body(Map.of("id", id));

        } catch (CompletionException e) {
            Throwable cause = e.getCause();

            if (cause instanceof CommandExecutionException ||
                cause instanceof IllegalArgumentException) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, cause.getMessage());
            }

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Command execution unavailable");
        }
    }
}
