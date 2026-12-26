package org.sid.statementservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.statementservice.enums.OperationType;

import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class StatementLineResponseDTO {
    private Long operationId;
    private OperationType type;
    private Double amount;
    private Date operationDate;
}
