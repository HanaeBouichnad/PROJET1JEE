package org.sid.chatbotservice.telegram;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PendingCreditStore {

    private static final Duration VALIDITY = Duration.ofMinutes(10);

    public record PendingCredit(Double amount, Integer durationMonths, Instant createdAt) {}

    //demandes preparees, en attente de confirmation : rien n'est encore envoye a credit-service
    private final Map<Long, PendingCredit> pending = new ConcurrentHashMap<>();

    public void save(Long chatId, Double amount, Integer durationMonths) {
        pending.put(chatId, new PendingCredit(amount, durationMonths, Instant.now()));
    }

    public Optional<PendingCredit> get(Long chatId) {
        PendingCredit credit = pending.get(chatId);
        if (credit == null) {
            return Optional.empty();
        }
        if (credit.createdAt().plus(VALIDITY).isBefore(Instant.now())) {
            pending.remove(chatId); //echange interrompu : la demande preparee expire
            return Optional.empty();
        }
        return Optional.of(credit);
    }

    public void remove(Long chatId) {
        pending.remove(chatId);
    }
}