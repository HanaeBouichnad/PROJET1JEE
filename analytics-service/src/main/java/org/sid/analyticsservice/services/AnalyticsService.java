package org.sid.analyticsservice.services;

import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.sid.analyticsservice.dtos.AccountStatsDTO;
import org.sid.analyticsservice.streams.OperationStreamConfig;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final InteractiveQueryService interactiveQueryService;

    public AnalyticsService(InteractiveQueryService interactiveQueryService) {
        this.interactiveQueryService = interactiveQueryService;
    }

    public List<AccountStatsDTO> getStats(int minutes) {
        Instant to = Instant.now();
        Instant from = to.minus(Duration.ofMinutes(minutes));
        Map<String, AccountStatsDTO> stats = new HashMap<>();

        ReadOnlyWindowStore<String, Long> countStore = interactiveQueryService.getQueryableStore(
                OperationStreamConfig.COUNT_STORE, QueryableStoreTypes.<String, Long>windowStore());
        try (KeyValueIterator<Windowed<String>, Long> iterator = countStore.fetchAll(from, to)) {
            while (iterator.hasNext()) {
                KeyValue<Windowed<String>, Long> entry = iterator.next();
                AccountStatsDTO dto = getOrCreate(stats, entry.key);
                dto.setCount(dto.getCount() + entry.value);
            }
        }

        ReadOnlyWindowStore<String, Double> amountStore = interactiveQueryService.getQueryableStore(
                OperationStreamConfig.AMOUNT_STORE, QueryableStoreTypes.<String, Double>windowStore());
        try (KeyValueIterator<Windowed<String>, Double> iterator = amountStore.fetchAll(from, to)) {
            while (iterator.hasNext()) {
                KeyValue<Windowed<String>, Double> entry = iterator.next();
                AccountStatsDTO dto = getOrCreate(stats, entry.key);
                if (entry.key.key().endsWith("|DEBIT")) {
                    dto.setTotalDebit(dto.getTotalDebit() + entry.value);
                } else {
                    dto.setTotalCredit(dto.getTotalCredit() + entry.value);
                }
            }
        }

        return stats.values().stream()
                .sorted(Comparator.comparingLong(AccountStatsDTO::getWindowStart).reversed()
                        .thenComparing(AccountStatsDTO::getAccountId))
                .toList();
    }

    //une ligne par compte et par fenetre de temps
    private AccountStatsDTO getOrCreate(Map<String, AccountStatsDTO> stats, Windowed<String> windowedKey) {
        String accountId = windowedKey.key().split("\\|")[0];
        long start = windowedKey.window().start();
        return stats.computeIfAbsent(accountId + "@" + start, k -> AccountStatsDTO.builder()
                .accountId(accountId)
                .windowStart(start)
                .windowEnd(windowedKey.window().end())
                .count(0)
                .totalDebit(0.0)
                .totalCredit(0.0)
                .build());
    }
}