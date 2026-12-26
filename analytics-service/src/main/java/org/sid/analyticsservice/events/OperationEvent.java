package org.sid.analyticsservice.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class OperationEvent {
    private Long operationId;
    private String accountId;
    private String type; //CREDIT ou DEBIT
    private Double amount;
    private long timestamp;
}