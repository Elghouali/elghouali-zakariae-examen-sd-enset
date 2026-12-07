package ma.enset.transferservice.commands.controllers;

import ma.enset.common.commands.CreateTransferCommand;
import ma.enset.common.commands.UpdateTransferStatusCommand;
import ma.enset.common.dto.CreateTransferRequest;
import ma.enset.common.dto.UpdateTransferStatusRequest;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;

@RestController
@RequestMapping("/api/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(
            CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(
            @RequestBody CreateTransferRequest request) {

        String id = UUID.randomUUID().toString();

        execute(new CreateTransferCommand(
            id,
            request.beneficiaryId(),
            request.sourceRib(),
            request.amount(),
            request.description(),
            Instant.now(),
            request.type()
        ));

        return ResponseEntity
            .created(URI.create("/api/transfers/" + id))
            .body(Map.of("id", id));
    }

    @PatchMapping("/{id}/status")
    public Map<String, String> updateStatus(
            @PathVariable("id") String id,
            @RequestBody UpdateTransferStatusRequest request) {

        execute(new UpdateTransferStatusCommand(
            id,
            request.status()
        ));

        return Map.of(
            "id", id,
            "status", request.status().name()
        );
    }

    private void execute(Object command) {

        try {
            commandGateway.send(command).join();

        } catch (CompletionException e) {

            Throwable cause = e.getCause();

            if (cause instanceof CommandExecutionException ||
                cause instanceof IllegalArgumentException) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    cause.getMessage());
            }

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Command execution unavailable");
        }
    }
}
