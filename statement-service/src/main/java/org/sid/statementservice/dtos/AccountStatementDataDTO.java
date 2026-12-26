package org.sid.statementservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//contrat Feign : donnees d'un compte renvoyees par bank-account-service pour un mois donne
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountStatementDataDTO {
    private String accountId;
    private Long customerId;
    private Double balance; //solde actuel
    private List<OperationDataDTO> operations; //operations du mois demande
}
