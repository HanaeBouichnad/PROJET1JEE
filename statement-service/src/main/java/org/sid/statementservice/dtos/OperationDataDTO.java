package org.sid.statementservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.statementservice.enums.OperationType;

import java.util.Date;

//contrat Feign : une operation telle que renvoyee par bank-account-service
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OperationDataDTO {
    private Long id;
    private String accountId;
    private OperationType type;
    private Double amount;
    private Date operationDate;
}
