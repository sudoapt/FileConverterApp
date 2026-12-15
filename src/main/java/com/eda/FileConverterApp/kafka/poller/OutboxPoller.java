package com.eda.FileConverterApp.kafka.poller;

import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxPoller {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;


    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxRecord> unpublishedEvents = outboxRepository.findAllByPublishedAtIsNullOrderByCreatedAtAsc();

        for(OutboxRecord event: unpublishedEvents) {
            try {
                kafkaTemplate.send(event.getKafkaTopic(), event.getPayload()).get();

                event.setPublishedAt(Timestamp.valueOf(LocalDateTime.now()));
                outboxRepository.save(event);
            } catch (Exception e) {
                log.error(
                        "Failed to push to the kafka topic or/and mark as published in outbox table." +
                                "Will retry.");
                break;
            }
        }

    }
}
