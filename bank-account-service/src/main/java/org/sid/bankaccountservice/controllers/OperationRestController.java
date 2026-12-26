package org.sid.bankaccountservice.controllers;

import org.sid.bankaccountservice.dtos.OperationRequestDTO;
import org.sid.bankaccountservice.dtos.OperationResponseDTO;
import org.sid.bankaccountservice.events.OperationEventPublisher;
import org.sid.bankaccountservice.services.OperationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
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

    //operations posterieures a une date donnee (pour calculer le solde de cloture d'un releve, statement-service)
    @GetMapping("/after")
    public List<OperationResponseDTO> getOperationsAfter(
            @RequestParam String accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        Date after = Date.from(date.atZone(ZoneId.systemDefault()).toInstant());
        return operationService.getOperationsAfter(accountId, after);
    }
}