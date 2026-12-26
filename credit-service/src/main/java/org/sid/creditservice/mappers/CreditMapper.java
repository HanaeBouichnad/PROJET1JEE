package org.sid.creditservice.mappers;

import org.sid.creditservice.dtos.CreditResponseDTO;
import org.sid.creditservice.entities.Credit;
import org.springframework.stereotype.Component;

@Component
public class CreditMapper {

    public CreditResponseDTO fromCredit(Credit credit) {
        return CreditResponseDTO.builder()
                .reference(credit.getReference())
                .clientId(credit.getClientId())
                .amount(credit.getAmount())
                .durationMonths(credit.getDurationMonths())
                .status(credit.getStatus())
                .channel(credit.getChannel())
                .decisionReason(credit.getDecisionReason())
                .createdAt(credit.getCreatedAt())
                .decidedAt(credit.getDecidedAt())
                .build();
    }
}