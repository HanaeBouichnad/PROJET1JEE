package org.sid.bankaccountservice.events;

import org.sid.bankaccountservice.dtos.OperationResponseDTO;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class OperationEventPublisher {

    public static final String TOPIC = "operations-topic";

    private final StreamBridge streamBridge;

    public OperationEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void publish(OperationResponseDTO operation) {
        OperationEvent event = OperationEvent.builder()
                .operationId(operation.getId())
                .accountId(operation.getAccountId())
                .type(operation.getType())
                .amount(operation.getAmount())
                .timestamp(operation.getOperationDate().getTime())
                .build();
        streamBridge.send(TOPIC, event);
    }
}