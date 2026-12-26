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
public class TelegramLink {
    @Id
    private Long chatId; //identifiant de la conversation telegram
    private String username; //username keycloak du client
    private Date linkedAt;
}