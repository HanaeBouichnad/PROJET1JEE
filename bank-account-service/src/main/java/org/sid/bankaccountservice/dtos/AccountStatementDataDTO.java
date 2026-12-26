package org.sid.bankaccountservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

//donnees d'un compte pour la generation de son releve mensuel (statement-service)
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountStatementDataDTO {
    private String accountId;
    private Long customerId;
    private Double balance; //solde actuel
    private List<OperationResponseDTO> operations; //operations du mois demande
}
