package org.sid.statementservice.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//un releve par compte et par mois (statementMonth, pas "month" : mot reserve par H2)
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"accountId", "statementMonth"}))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Statement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String accountId;
    private Long customerId;
    private String username; //proprietaire Keycloak du compte, s'il est connu
    private String statementMonth; //yyyy-MM
    private Double openingBalance;
    private Double closingBalance;
    private Double totalDebit;
    private Double totalCredit;
    private Date generatedAt;

    @OneToMany(mappedBy = "statement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StatementLine> lines = new ArrayList<>();
}
