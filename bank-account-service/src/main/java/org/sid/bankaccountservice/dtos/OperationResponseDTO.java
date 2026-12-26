package org.sid.bankaccountservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.bankaccountservice.enums.OperationType;

import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OperationResponseDTO {
    private Long id;
    private String accountId;
    private OperationType type;
    private Double amount;
    private Date operationDate;
}