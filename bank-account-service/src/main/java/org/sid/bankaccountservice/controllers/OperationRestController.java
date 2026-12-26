package org.sid.bankaccountservice.controllers;

import org.sid.bankaccountservice.dtos.OperationRequestDTO;
import org.sid.bankaccountservice.dtos.OperationResponseDTO;
import org.sid.bankaccountservice.events.OperationEventPublisher;
import org.sid.bankaccountservice.services.OperationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/operations")
public class OperationRestController {

    private final OperationService operationService;
    private final OperationEventPublisher operationEventPublisher;

    public OperationRestController(OperationService operationService,
                                   OperationEventPublisher operationEventPublisher) {
        this.operationService = operationService;
        this.operationEventPublisher = operationEventPublisher;
    }

    @PostMapping
    public OperationResponseDTO addOperation(@RequestBody OperationRequestDTO dto) {
        OperationResponseDTO operation = operationService.addOperation(dto);
        //publie seulement apres l'enregistrement en base
        operationEventPublisher.publish(operation);
        return operation;
    }

    @GetMapping
    public List<OperationResponseDTO> getOperationsByAccount(@RequestParam String accountId) {
        return operationService.getOperationsByAccount(accountId);
    }
}