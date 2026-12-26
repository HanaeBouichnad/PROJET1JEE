package org.sid.statementservice.repositories;

import org.sid.statementservice.entities.Statement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StatementRepository extends JpaRepository<Statement, Long> {
    Optional<Statement> findByAccountIdAndStatementMonth(String accountId, String statementMonth);
    List<Statement> findByUsernameOrderByStatementMonthDesc(String username);
    List<Statement> findAllByOrderByStatementMonthDescAccountIdAsc();
}
