package org.sid.statementservice.batch;

import org.sid.statementservice.services.StatementService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
public class StatementScheduler {

    private final StatementService statementService;

    public StatementScheduler(StatementService statementService) {
        this.statementService = statementService;
    }

    //le 1er de chaque mois a 1h : releve du mois precedent
    @Scheduled(cron = "0 0 1 1 * *")
    public void generatePreviousMonthStatements() {
        String month = YearMonth.now().minusMonths(1).toString();
        statementService.generateMonthlyStatements(month);
    }
}
