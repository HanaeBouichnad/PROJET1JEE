package org.sid.statementservice.batch;

import org.sid.statementservice.dtos.AccountStatementDataDTO;
import org.sid.statementservice.dtos.CustomerResponseDTO;
import org.sid.statementservice.dtos.OperationDataDTO;
import org.sid.statementservice.entities.Statement;
import org.sid.statementservice.entities.StatementLine;
import org.sid.statementservice.enums.OperationType;
import org.sid.statementservice.feign.BankAccountRestClient;
import org.sid.statementservice.feign.CustomerRestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

//calcule les totaux et les soldes d'ouverture/cloture, et prepare le releve d'un compte
@Component
@StepScope
public class StatementItemProcessor implements ItemProcessor<AccountStatementDataDTO, Statement> {

    private static final Logger log = LoggerFactory.getLogger(StatementItemProcessor.class);

    private final BankAccountRestClient bankAccountRestClient;
    private final CustomerRestClient customerRestClient;
    private final String month;

    public StatementItemProcessor(BankAccountRestClient bankAccountRestClient,
                                   CustomerRestClient customerRestClient,
                                   @Value("#{jobParameters['month']}") String month) {
        this.bankAccountRestClient = bankAccountRestClient;
        this.customerRestClient = customerRestClient;
        this.month = month;
    }

    @Override
    public Statement process(AccountStatementDataDTO item) {
        YearMonth yearMonth = YearMonth.parse(month);
        String monthEnd = yearMonth.atEndOfMonth().atTime(23, 59, 59, 999_000_000)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        List<OperationDataDTO> operationsAfter = bankAccountRestClient.getOperationsAfter(item.getAccountId(), monthEnd);

        double closingBalance = item.getBalance() - netEffect(operationsAfter);
        double totalDebit = sum(item.getOperations(), OperationType.DEBIT);
        double totalCredit = sum(item.getOperations(), OperationType.CREDIT);
        double openingBalance = closingBalance - (totalCredit - totalDebit);

        String username = resolveUsername(item.getCustomerId());

        Statement statement = Statement.builder()
                .accountId(item.getAccountId())
                .customerId(item.getCustomerId())
                .username(username)
                .statementMonth(month)
                .openingBalance(openingBalance)
                .closingBalance(closingBalance)
                .totalDebit(totalDebit)
                .totalCredit(totalCredit)
                .generatedAt(new Date())
                .build();

        List<StatementLine> lines = item.getOperations().stream()
                .map(operation -> StatementLine.builder()
                        .operationId(operation.getId())
                        .type(operation.getType())
                        .amount(operation.getAmount())
                        .operationDate(operation.getOperationDate())
                        .statement(statement)
                        .build())
                .toList();
        statement.getLines().addAll(lines);

        return statement;
    }

    private String resolveUsername(Long customerId) {
        CustomerResponseDTO customer = customerRestClient.getCustomerById(customerId);
        if (customer == null || customer.getUsername() == null) {
            log.warn("Releve du compte client {} enregistre sans username (customer-service indisponible ou client non lie)", customerId);
            return null;
        }
        return customer.getUsername();
    }

    private double netEffect(List<OperationDataDTO> operations) {
        return sum(operations, OperationType.CREDIT) - sum(operations, OperationType.DEBIT);
    }

    private double sum(List<OperationDataDTO> operations, OperationType type) {
        return operations.stream()
                .filter(operation -> operation.getType() == type)
                .mapToDouble(OperationDataDTO::getAmount)
                .sum();
    }
}
