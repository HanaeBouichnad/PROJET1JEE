package org.sid.creditservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.creditservice.enums.Channel;
import org.sid.creditservice.enums.CreditStatus;

import java.util.Date;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CreditResponseDTO {
    private String reference;
    private String clientId;
    private Double amount;
    private Integer durationMonths;
    private CreditStatus status;
    private Channel channel;
    private String decisionReason;
    private Date createdAt;
    private Date decidedAt;
}