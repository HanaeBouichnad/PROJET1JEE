package org.sid.statementservice.batch;

import org.sid.statementservice.dtos.AccountStatementDataDTO;
import org.sid.statementservice.feign.BankAccountRestClient;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Iterator;

//recupere les comptes ayant au moins une operation sur le mois demande, avec leurs operations du mois
@Component
@StepScope
public class StatementItemReader implements ItemReader<AccountStatementDataDTO> {

    private final BankAccountRestClient bankAccountRestClient;
    private final String month;
    private Iterator<AccountStatementDataDTO> iterator;

    public StatementItemReader(BankAccountRestClient bankAccountRestClient,
                                @Value("#{jobParameters['month']}") String month) {
        this.bankAccountRestClient = bankAccountRestClient;
        this.month = month;
    }

    @Override
    public AccountStatementDataDTO read() {
        if (iterator == null) {
            iterator = bankAccountRestClient.getStatementData(month).iterator();
        }
        return iterator.hasNext() ? iterator.next() : null;
    }
}
