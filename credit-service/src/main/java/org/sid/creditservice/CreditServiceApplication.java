package org.sid.creditservice;

import org.sid.creditservice.dtos.CreditRequestDTO;
import org.sid.creditservice.dtos.CreditResponseDTO;
import org.sid.creditservice.enums.Channel;
import org.sid.creditservice.services.CreditService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CreditServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(CreditService creditService) {
        return args -> {
            //les clients sont les utilisateurs keycloak
            List<String> clients = List.of("client1", "client2");
            clients.forEach(client -> {
                CreditResponseDTO accepted = creditService.addCredit(CreditRequestDTO.builder()
                        .amount(50000.0)
                        .durationMonths(24)
                        .build(), client, Channel.ANGULAR);
                creditService.acceptCredit(accepted.getReference(), "Revenus suffisants");

                CreditResponseDTO rejected = creditService.addCredit(CreditRequestDTO.builder()
                        .amount(200000.0)
                        .durationMonths(12)
                        .build(), client, Channel.ANGULAR);
                creditService.rejectCredit(rejected.getReference(), "Taux d'endettement trop eleve");

                creditService.addCredit(CreditRequestDTO.builder()
                        .amount(30000.0)
                        .durationMonths(36)
                        .build(), client, Channel.ANGULAR);
            });
        };
    }
}