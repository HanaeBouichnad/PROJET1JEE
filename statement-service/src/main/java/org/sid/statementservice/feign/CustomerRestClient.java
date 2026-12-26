package org.sid.statementservice.feign;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.sid.statementservice.dtos.CustomerResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
    CustomerResponseDTO getCustomerById(@PathVariable Long id);

    //customer-service indisponible : le releve sera enregistre sans username (le processor le journalise)
    default CustomerResponseDTO getDefaultCustomer(Long id, Exception e) {
        return CustomerResponseDTO.builder().id(id).username(null).build();
    }
}
