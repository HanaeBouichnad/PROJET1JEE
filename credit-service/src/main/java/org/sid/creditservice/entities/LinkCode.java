package org.sid.creditservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LinkCode {
    @Id
    private String code; //code a 6 chiffres, a usage unique
    private String username;
    private Date expiresAt;
}