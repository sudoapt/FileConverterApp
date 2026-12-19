package com.eda.FileConverterApp.kafka.relay;

import com.eda.FileConverterApp.model.OutboxRecord;
import com.eda.FileConverterApp.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxRelay {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.outbox.batch-size}")
    private int batchSize;

    @Value("${app.outbox.max-retries}")
    private int maxRetries;


    @Scheduled(fixedDelayString = "${app.scheduling.delay}")
    public void publishPendingEvents() {
        List<OutboxRecord> unpublishedEvents = outboxRepository.
                findAllByPublishedAtIsNullAndRetryCountLessThanOrderByCreatedAtAsc(maxRetries, PageRequest.of(0, batchSize));

        for (OutboxRecord event : unpublishedEvents) {
            try {
                kafkaTemplate.send(event.getKafkaTopic(), event.getPayload()).get(10, TimeUnit.SECONDS);

                event.setPublishedAt(Timestamp.valueOf(LocalDateTime.now()));
                outboxRepository.save(event);
            } catch (Exception e) {
                int nextAttempt = event.getRetryCount() + 1;
                event.setRetryCount(nextAttempt);
                outboxRepository.save(event);

                if (nextAttempt >= maxRetries) {
                    log.error("Event {} reached max retries ({}) and is quarantined.",
                            event.getEventUUID(), maxRetries, e);
                } else {
                    log.warn("Failed to push event {} (attempt {}/{}). Will retry.",
                            event.getEventUUID(), nextAttempt, maxRetries, e);
                }
            }

        }
    }
}
