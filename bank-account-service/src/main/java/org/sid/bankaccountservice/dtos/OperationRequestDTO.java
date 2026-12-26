package org.sid.bankaccountservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.bankaccountservice.enums.OperationType;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OperationRequestDTO {
    private String accountId;
    private OperationType type;
    private Double amount;
}