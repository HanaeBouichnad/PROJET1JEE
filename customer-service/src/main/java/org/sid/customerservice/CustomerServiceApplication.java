package org.sid.customerservice;

import org.sid.customerservice.dtos.CustomerRequestDTO;
import org.sid.customerservice.entities.Customer;
import org.sid.customerservice.services.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(CustomerService customerService) {
        return args -> {
            //username = identifiant Keycloak du client, pour relier ses releves (Ibtissam n'est pas liee)
            record SeedCustomer(String name, String username) {}
            List<SeedCustomer> seeds = List.of(
                    new SeedCustomer("Hanae", "client1"),
                    new SeedCustomer("Mehdi", "client2"),
                    new SeedCustomer("Ibtissam", null)
            );
            seeds.forEach(seed -> customerService.addCustomer(CustomerRequestDTO.builder()
                    .name(seed.name())
                    .email(seed.name() + "@gmail.com")
                    .username(seed.username())
                    .build()));
        };
    }
}
