package org.sid.statementservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class StatementResponseDTO {
    private Long id;
    private String accountId;
    private Long customerId;
    private String username;
    private String month;
    private Double openingBalance;
    private Double closingBalance;
    private Double totalDebit;
    private Double totalCredit;
    private Date generatedAt;
    private List<StatementLineResponseDTO> lines;
}
