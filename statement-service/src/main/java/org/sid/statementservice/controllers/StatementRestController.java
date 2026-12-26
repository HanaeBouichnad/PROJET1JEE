package org.sid.statementservice.controllers;

import org.sid.statementservice.dtos.StatementResponseDTO;
import org.sid.statementservice.services.StatementService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/statements")
public class StatementRestController {

    private final StatementService statementService;

    public StatementRestController(StatementService statementService) {
        this.statementService = statementService;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public void generate(@RequestParam String month) {
        statementService.generateMonthlyStatements(month);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAuthority('CLIENT')")
    public List<StatementResponseDTO> getMine(Authentication authentication) {
        return statementService.getMine(authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CONSEILLER')")
    public List<StatementResponseDTO> getAll() {
        return statementService.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CLIENT', 'CONSEILLER')")
    public StatementResponseDTO getById(@PathVariable Long id, Authentication authentication) {
        return statementService.getById(id, authentication.getName(), isConseiller(authentication));
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasAnyAuthority('CLIENT', 'CONSEILLER')")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id, Authentication authentication) {
        byte[] pdf = statementService.generatePdf(id, authentication.getName(), isConseiller(authentication));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=releve-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    private boolean isConseiller(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "CONSEILLER".equals(authority.getAuthority()));
    }
}
