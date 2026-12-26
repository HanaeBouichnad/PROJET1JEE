package org.sid.statementservice.batch;

import org.sid.statementservice.entities.Statement;
import org.sid.statementservice.repositories.StatementRepository;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

//idempotent : si le releve (accountId, statementMonth) existe deja, on le met a jour au lieu d'en creer un second.
//un delete puis un save dans la meme transaction violerait la contrainte unique (Hibernate ordonne les INSERT avant les DELETE).
@Component
public class StatementItemWriter implements ItemWriter<Statement> {

    private final StatementRepository statementRepository;

    public StatementItemWriter(StatementRepository statementRepository) {
        this.statementRepository = statementRepository;
    }

    @Override
    @Transactional
    public void write(Chunk<? extends Statement> chunk) {
        for (Statement statement : chunk) {
            Statement toSave = statementRepository.findByAccountIdAndStatementMonth(statement.getAccountId(), statement.getStatementMonth())
                    .map(existing -> mergeInto(existing, statement))
                    .orElse(statement);
            statementRepository.save(toSave);
        }
    }

    private Statement mergeInto(Statement existing, Statement fresh) {
        existing.setCustomerId(fresh.getCustomerId());
        existing.setUsername(fresh.getUsername());
        existing.setOpeningBalance(fresh.getOpeningBalance());
        existing.setClosingBalance(fresh.getClosingBalance());
        existing.setTotalDebit(fresh.getTotalDebit());
        existing.setTotalCredit(fresh.getTotalCredit());
        existing.setGeneratedAt(fresh.getGeneratedAt());
        existing.getLines().clear(); //orphanRemoval = true : les anciennes lignes sont supprimees
        fresh.getLines().forEach(line -> {
            line.setStatement(existing);
            existing.getLines().add(line);
        });
        return existing;
    }
}
