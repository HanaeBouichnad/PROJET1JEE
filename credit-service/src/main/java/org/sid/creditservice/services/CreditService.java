package org.sid.creditservice.services;

import org.sid.creditservice.dtos.CreditRequestDTO;
import org.sid.creditservice.dtos.CreditResponseDTO;
import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.enums.Channel;
import org.sid.creditservice.enums.CreditStatus;
import org.sid.creditservice.mappers.CreditMapper;
import org.sid.creditservice.repositories.CreditRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.sid.creditservice.dtos.CreditStatsDTO;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.OptionalDouble;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class CreditService {

    private final CreditRepository creditRepository;
    private final CreditMapper creditMapper;

    public CreditService(CreditRepository creditRepository, CreditMapper creditMapper) {
        this.creditRepository = creditRepository;
        this.creditMapper = creditMapper;
    }

    public CreditResponseDTO addCredit(CreditRequestDTO dto, String clientId, Channel channel) {
        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant doit etre positif");
        }
        if (dto.getDurationMonths() == null || dto.getDurationMonths() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La duree doit etre positive");
        }
        Credit credit = Credit.builder()
                .reference("CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .clientId(clientId)
                .amount(dto.getAmount())
                .durationMonths(dto.getDurationMonths())
                .status(CreditStatus.PENDING)
                .channel(channel)
                .createdAt(new Date())
                .build();
        return creditMapper.fromCredit(creditRepository.save(credit));
    }

    public List<CreditResponseDTO> getAllCredits() {
        return creditRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(creditMapper::fromCredit)
                .toList();
    }

    public List<CreditResponseDTO> getCreditsByClient(String clientId) {
        return creditRepository.findByClientIdOrderByCreatedAtDesc(clientId).stream()
                .map(creditMapper::fromCredit)
                .toList();
    }

    public CreditResponseDTO getCredit(String reference, String clientId, boolean isConseiller) {
        Credit credit = creditRepository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (!isConseiller && !credit.getClientId().equals(clientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette demande ne vous appartient pas");
        }
        return creditMapper.fromCredit(credit);
    }

    public CreditResponseDTO acceptCredit(String reference, String reason) {
        return decide(reference, reason, CreditStatus.ACCEPTED);
    }

    public CreditResponseDTO rejectCredit(String reference, String reason) {
        return decide(reference, reason, CreditStatus.REJECTED);
    }

    private CreditResponseDTO decide(String reference, String reason, CreditStatus status) {
        Credit credit = creditRepository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (credit.getStatus() != CreditStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande deja traitee");
        }
        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif est obligatoire");
        }
        credit.setStatus(status);
        credit.setDecisionReason(reason);
        credit.setDecidedAt(new Date());
        return creditMapper.fromCredit(creditRepository.save(credit));
    }

    public CreditStatsDTO getStats(LocalDate from, LocalDate to) {
        List<Credit> credits = creditRepository.findAll().stream()
                .filter(credit -> isInPeriod(credit.getCreatedAt(), from, to))
                .toList();
        OptionalDouble averageMillis = credits.stream()
                .filter(credit -> credit.getDecidedAt() != null)
                .mapToLong(credit -> credit.getDecidedAt().getTime() - credit.getCreatedAt().getTime())
                .average();
        return CreditStatsDTO.builder()
                .pending(credits.stream().filter(c -> c.getStatus() == CreditStatus.PENDING).count())
                .accepted(credits.stream().filter(c -> c.getStatus() == CreditStatus.ACCEPTED).count())
                .rejected(credits.stream().filter(c -> c.getStatus() == CreditStatus.REJECTED).count())
                .averageDecisionMinutes(averageMillis.isPresent() ? averageMillis.getAsDouble() / 60000 : null)
                .build();
    }

    private boolean isInPeriod(Date date, LocalDate from, LocalDate to) {
        LocalDate day = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return (from == null || !day.isBefore(from)) && (to == null || !day.isAfter(to));
    }
}