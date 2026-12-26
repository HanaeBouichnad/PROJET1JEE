package org.sid.analyticsservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountStatsDTO {
    private String accountId;
    private long windowStart;
    private long windowEnd;
    private long count;
    private Double totalDebit;
    private Double totalCredit;
}