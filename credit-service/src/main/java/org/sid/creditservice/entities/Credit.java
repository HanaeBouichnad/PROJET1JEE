package org.sid.creditservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.sid.creditservice.enums.Channel;
import org.sid.creditservice.enums.CreditStatus;

import java.util.Date;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Credit {
    @Id
    private String reference;
    private String clientId; //identifiant keycloak du client
    private Double amount;
    private Integer durationMonths;
    @Enumerated(EnumType.STRING)
    private CreditStatus status;
    @Enumerated(EnumType.STRING)
    private Channel channel;
    private String decisionReason;
    private Date createdAt;
    private Date decidedAt;
}