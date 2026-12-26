package org.sid.analyticsservice.streams;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindowedKStream;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.state.WindowStore;
import org.sid.analyticsservice.events.OperationEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.function.Consumer;

@Configuration
public class OperationStreamConfig {

    public static final String COUNT_STORE = "operations-count-store";
    public static final String AMOUNT_STORE = "operations-amount-store";
    public static final Duration WINDOW = Duration.ofMinutes(1);
    public static final Duration RETENTION = Duration.ofDays(1);

    @Bean
    public Consumer<KStream<String, OperationEvent>> operationsStats() {
        return stream -> {
            //cle = compte|type, valeur = montant
            TimeWindowedKStream<String, Double> windowed = stream
                    .map((key, operation) -> KeyValue.pair(
                            operation.getAccountId() + "|" + operation.getType(), operation.getAmount()))
                    .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                    .windowedBy(TimeWindows.ofSizeWithNoGrace(WINDOW));

            //nombre d'operations par compte, par type et par minute
            windowed.count(Materialized.<String, Long, WindowStore<Bytes, byte[]>>as(COUNT_STORE)
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Long())
                    .withRetention(RETENTION));

            //montant cumule par compte, par type et par minute
            windowed.reduce(Double::sum, Materialized.<String, Double, WindowStore<Bytes, byte[]>>as(AMOUNT_STORE)
                    .withKeySerde(Serdes.String())
                    .withValueSerde(Serdes.Double())
                    .withRetention(RETENTION));
        };
    }
}