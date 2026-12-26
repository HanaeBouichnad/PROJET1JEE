package org.sid.bankaccountservice.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.bankaccountservice.enums.OperationType;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OperationEvent {
    private Long operationId;
    private String accountId;
    private OperationType type;
    private Double amount;
    private long timestamp; //date de l'operation en millisecondes
}