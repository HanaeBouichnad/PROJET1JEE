package org.sid.bankaccountservice;

import org.sid.bankaccountservice.dtos.BankAccountRequestDTO;
import org.sid.bankaccountservice.dtos.BankAccountResponseDTO;
import org.sid.bankaccountservice.entities.BankAccount;
import org.sid.bankaccountservice.entities.Operation;
import org.sid.bankaccountservice.enums.OperationType;
import org.sid.bankaccountservice.repositories.BankAccountRepository;
import org.sid.bankaccountservice.repositories.OperationRepository;
import org.sid.bankaccountservice.services.BankAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.Date;

@SpringBootApplication
@EnableFeignClients
public class BankAccountServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankAccountServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(BankAccountService bankAccountService,
                                         BankAccountRepository bankAccountRepository,
                                         OperationRepository operationRepository) {
        return args -> {
            for (long customerId = 1; customerId <= 3; customerId++) {
                for (int j = 0; j < 5; j++) {
                    BankAccountResponseDTO account = bankAccountService.addBankAccount(BankAccountRequestDTO.builder()
                            .type(j % 2 == 0 ? "CURRENT-ACCOUNT" : "SAVING-ACCOUNT")
                            .balance(5000.0) //solde avant les operations de demonstration, verifiable a la main
                            .customerId(customerId)
                            .build());
                    seedDemoOperations(account.getId(), bankAccountRepository, operationRepository);
                }
            }
        };
    }

    //operations datees et fixes sur les deux mois precedents, pour verifier un releve a la main
    private void seedDemoOperations(String accountId, BankAccountRepository bankAccountRepository, OperationRepository operationRepository) {
        YearMonth twoMonthsAgo = YearMonth.now().minusMonths(2);
        YearMonth oneMonthAgo = YearMonth.now().minusMonths(1);
        BankAccount account = bankAccountRepository.findById(accountId).orElseThrow();
        account = applyOperation(account, operationRepository, twoMonthsAgo.atDay(5), OperationType.CREDIT, 800.0);
        account = applyOperation(account, operationRepository, twoMonthsAgo.atDay(20), OperationType.DEBIT, 300.0);
        account = applyOperation(account, operationRepository, oneMonthAgo.atDay(3), OperationType.CREDIT, 500.0);
        account = applyOperation(account, operationRepository, oneMonthAgo.atDay(18), OperationType.DEBIT, 150.0);
        account = applyOperation(account, operationRepository, oneMonthAgo.atDay(25), OperationType.CREDIT, 200.0);
        bankAccountRepository.save(account);
    }

    private BankAccount applyOperation(BankAccount account, OperationRepository operationRepository,
                                        LocalDate day, OperationType type, double amount) {
        Date operationDate = Date.from(day.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant());
        operationRepository.save(Operation.builder()
                .accountId(account.getId())
                .type(type)
                .amount(amount)
                .operationDate(operationDate)
                .build());
        account.setBalance(account.getBalance() + (type == OperationType.CREDIT ? amount : -amount));
        return account;
    }
}
