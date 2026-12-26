package org.sid.bankaccountservice.repositories;

import org.sid.bankaccountservice.entities.Operation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface OperationRepository extends JpaRepository<Operation, Long> {
    List<Operation> findByAccountId(String accountId);
    List<Operation> findByAccountIdAndOperationDateBetween(String accountId, Date start, Date end);
    List<Operation> findByAccountIdAndOperationDateAfter(String accountId, Date date);
}