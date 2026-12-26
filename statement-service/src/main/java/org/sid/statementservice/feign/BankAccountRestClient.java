package org.sid.statementservice.feign;

import org.sid.statementservice.dtos.AccountStatementDataDTO;
import org.sid.statementservice.dtos.OperationDataDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "bank-account-service")
public interface BankAccountRestClient {

    @GetMapping("/bankAccounts/statement-data")
    List<AccountStatementDataDTO> getStatementData(@RequestParam String month);

    @GetMapping("/operations/after")
    List<OperationDataDTO> getOperationsAfter(@RequestParam String accountId, @RequestParam String date);
}
