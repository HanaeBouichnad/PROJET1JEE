package org.sid.creditservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditStatsDTO {
    private long pending;
    private long accepted;
    private long rejected;
    private Double averageDecisionMinutes; //null si aucune demande traitee
}