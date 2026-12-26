package org.sid.bankaccountservice.mappers;

import org.sid.bankaccountservice.dtos.OperationResponseDTO;
import org.sid.bankaccountservice.entities.Operation;
import org.springframework.stereotype.Component;

@Component
public class OperationMapper {

    public OperationResponseDTO fromOperation(Operation operation) {
        return OperationResponseDTO.builder()
                .id(operation.getId())
                .accountId(operation.getAccountId())
                .type(operation.getType())
                .amount(operation.getAmount())
                .operationDate(operation.getOperationDate())
                .build();
    }
}