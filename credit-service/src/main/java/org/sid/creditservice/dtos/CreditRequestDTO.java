package org.sid.creditservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditRequestDTO {
    private Double amount;
    private Integer durationMonths;
}