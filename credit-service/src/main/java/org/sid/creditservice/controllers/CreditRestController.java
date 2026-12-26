package org.sid.creditservice.controllers;

import org.sid.creditservice.dtos.CreditRequestDTO;
import org.sid.creditservice.dtos.CreditResponseDTO;
import org.sid.creditservice.dtos.DecisionRequestDTO;
import org.sid.creditservice.enums.Channel;
import org.sid.creditservice.services.CreditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.sid.creditservice.dtos.CreditStatsDTO;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@RestController
@RequestMapping("/credits")
public class CreditRestController {

    private final CreditService creditService;

    public CreditRestController(CreditService creditService) {
        this.creditService = creditService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CLIENT')")
    public CreditResponseDTO addCredit(@RequestBody CreditRequestDTO dto, Authentication authentication) {
        return creditService.addCredit(dto, authentication.getName(), Channel.ANGULAR);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public List<CreditResponseDTO> getAllCredits() {
        return creditService.getAllCredits();
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAuthority('CLIENT')")
    public List<CreditResponseDTO> getMyCredits(Authentication authentication) {
        return creditService.getCreditsByClient(authentication.getName());
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasAnyAuthority('CLIENT', 'CONSEILLER')")
    public CreditResponseDTO getCredit(@PathVariable String reference, Authentication authentication) {
        boolean isConseiller = authentication.getAuthorities().stream()
                .anyMatch(authority -> "CONSEILLER".equals(authority.getAuthority()));
        return creditService.getCredit(reference, authentication.getName(), isConseiller);
    }

    @PutMapping("/{reference}/accept")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public CreditResponseDTO acceptCredit(@PathVariable String reference, @RequestBody DecisionRequestDTO decision) {
        return creditService.acceptCredit(reference, decision.getReason());
    }

    @PutMapping("/{reference}/reject")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public CreditResponseDTO rejectCredit(@PathVariable String reference, @RequestBody DecisionRequestDTO decision) {
        return creditService.rejectCredit(reference, decision.getReason());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public CreditStatsDTO getStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return creditService.getStats(from, to);
    }
}