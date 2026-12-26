package org.sid.statementservice.mappers;

import org.sid.statementservice.dtos.StatementLineResponseDTO;
import org.sid.statementservice.dtos.StatementResponseDTO;
import org.sid.statementservice.entities.Statement;
import org.sid.statementservice.entities.StatementLine;
import org.springframework.stereotype.Component;

@Component
public class StatementMapper {

    public StatementResponseDTO toStatementResponseDTO(Statement statement) {
        return StatementResponseDTO.builder()
                .id(statement.getId())
                .accountId(statement.getAccountId())
                .customerId(statement.getCustomerId())
                .username(statement.getUsername())
                .month(statement.getStatementMonth())
                .openingBalance(statement.getOpeningBalance())
                .closingBalance(statement.getClosingBalance())
                .totalDebit(statement.getTotalDebit())
                .totalCredit(statement.getTotalCredit())
                .generatedAt(statement.getGeneratedAt())
                .lines(statement.getLines().stream().map(this::toStatementLineResponseDTO).toList())
                .build();
    }

    private StatementLineResponseDTO toStatementLineResponseDTO(StatementLine line) {
        return StatementLineResponseDTO.builder()
                .operationId(line.getOperationId())
                .type(line.getType())
                .amount(line.getAmount())
                .operationDate(line.getOperationDate())
                .build();
    }
}
